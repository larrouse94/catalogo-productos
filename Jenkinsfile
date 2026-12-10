// Pipeline de despliegue de catalogo-productos.
// Cada 5 minutos busca una release nueva (tag vX.Y.Z) en GitHub; si la hay:
// compila, despliega con docker compose, comprueba la API, sube el código de la
// release al SVN, comenta y finaliza cada ticket en Jira y envía un email.

pipeline {
    agent any

    // Revisa cada 5 minutos si hay una release nueva
    triggers { cron('H/5 * * * *') }

    environment {
        ULTIMO_DESPLEGADO = '/var/jenkins_home/catalogo-ultimo-desplegado.txt'
        AVISAR_A          = 'alejandro.larrosa.pinar@gmail.com'
        JIRA_URL          = 'https://larrouse94.atlassian.net'
        SVN_URL           = 'svn://svn/catalogo'
        SVN_CARPETA       = '/svn-trabajo/catalogo'   // en tu Mac: ~/svn-trabajo/catalogo
    }

    stages {
        stage('Buscar release nueva') {
            steps {
                git branch: 'develop', url: 'https://github.com/larrouse94/catalogo-productos.git'
                sh 'git fetch --tags --force -q'
                script {
                    env.TAG_NUEVO    = sh(script: "git tag -l 'v*' --sort=-v:refname | head -n1", returnStdout: true).trim()
                    env.TAG_ANTERIOR = sh(script: "git tag -l 'v*' --sort=-v:refname | sed -n 2p", returnStdout: true).trim()
                    def desplegado   = sh(script: "cat ${env.ULTIMO_DESPLEGADO} 2>/dev/null || true", returnStdout: true).trim()

                    if (!env.TAG_NUEVO || env.TAG_NUEVO == desplegado) {
                        env.HAY_RELEASE = 'false'
                        currentBuild.description = "Sin release nueva (desplegada: ${desplegado ?: 'ninguna'})"
                        currentBuild.result = 'NOT_BUILT'
                    } else {
                        env.HAY_RELEASE = 'true'
                        currentBuild.description = "Despliegue de ${env.TAG_NUEVO}"
                        sh "git checkout -q ${env.TAG_NUEVO}"
                    }
                }
            }
        }

        stage('Compilar y tests') {
            when { environment name: 'HAY_RELEASE', value: 'true' }
            steps {
                dir('api') {
                    sh 'mvn -B clean install'
                }
            }
        }

        stage('Desplegar') {
            when { environment name: 'HAY_RELEASE', value: 'true' }
            environment {
                DB_NAME     = 'tienda'
                DB_USER     = 'tienda_user'
                DB_PASSWORD = credentials('catalogo-db-password')
            }
            steps {
                sh 'docker compose -p catalogo-productos up -d --build'
            }
        }

        stage('Comprobar') {
            when { environment name: 'HAY_RELEASE', value: 'true' }
            steps {
                sh '''
                    for i in $(seq 1 12); do
                      curl -fsS http://host.docker.internal:8082/actuator/health && exit 0
                      sleep 5
                    done
                    echo "La API no responde"; exit 1
                '''
            }
        }

        stage('Tickets incluidos') {
            when { environment name: 'HAY_RELEASE', value: 'true' }
            steps {
                script {
                    def rango = env.TAG_ANTERIOR ? "${env.TAG_ANTERIOR}..${env.TAG_NUEVO}" : env.TAG_NUEVO
                    env.TICKETS = sh(
                        script: "git log --format='%s %b' ${rango} | grep -oE '[A-Z][A-Z0-9]+-[0-9]+' | sort -u | tr '\\n' ' '",
                        returnStdout: true
                    ).trim()
                    env.COMMITS = sh(
                        script: "git log --no-merges --format='- %s' ${rango}",
                        returnStdout: true
                    ).trim()
                    echo "Release ${env.TAG_NUEVO} (desde ${env.TAG_ANTERIOR ?: 'el inicio'})"
                    echo "Tickets: ${env.TICKETS ?: 'ninguno'}"
                    echo "Commits:\n${env.COMMITS}"
                }
            }
        }

        stage('Subir a SVN') {
            when { environment name: 'HAY_RELEASE', value: 'true' }
            steps {
                withCredentials([usernamePassword(credentialsId: 'svn-cliente',
                                                  usernameVariable: 'SVN_USER',
                                                  passwordVariable: 'SVN_PASS')]) {
                    sh '''
                        SVN="svn --non-interactive --no-auth-cache --username $SVN_USER --password $SVN_PASS"

                        # 1. Copia de trabajo: la primera vez checkout, después update
                        if [ -d "$SVN_CARPETA/.svn" ]; then
                          $SVN update -q "$SVN_CARPETA"
                        else
                          $SVN checkout -q "$SVN_URL" "$SVN_CARPETA"
                        fi

                        # 2. Código exacto de la release (solo ficheros de Git, sin .git ni target/)
                        rm -rf /tmp/release && mkdir /tmp/release
                        git archive "$TAG_NUEVO" | tar -x -C /tmp/release

                        # 3. Volcado: copia lo nuevo y borra lo que ya no existe (sin tocar .svn)
                        rsync -a --delete --exclude .svn /tmp/release/ "$SVN_CARPETA"/

                        # 4. Avisar a SVN de los ficheros nuevos y borrados
                        cd "$SVN_CARPETA"
                        svn add --force -q .
                        svn status | awk '/^!/ {print $2}' | xargs -r svn delete -q

                        # 5. Commit (solo si hay cambios)
                        if [ -n "$(svn status)" ]; then
                          $SVN commit -m "Release $TAG_NUEVO: ${TICKETS:-sin tickets}"
                        else
                          echo "El SVN ya tenía el código de $TAG_NUEVO: no hay nada que subir"
                        fi
                    '''
                }
            }
        }

        stage('Jira') {
            when {
                allOf {
                    environment name: 'HAY_RELEASE', value: 'true'
                    expression { env.TICKETS }
                }
            }
            steps {
                withCredentials([usernamePassword(credentialsId: 'jira-api',
                                                  usernameVariable: 'JIRA_USER',
                                                  passwordVariable: 'JIRA_TOKEN')]) {
                    script {
                        // Por cada ticket: lee su título, deja un comentario de despliegue
                        // y lo mueve a Finalizada (el estado de la categoría "done").
                        // Si un ticket no existe en Jira, se lista sin título y no se comenta.
                        // Un fallo de Jira no hace fallar el despliegue.
                        env.TICKETS_DETALLE = sh(returnStdout: true, script: '''
                            # Jenkins para el script al primer error; aquí no queremos eso:
                            # si Jira falla, el despliegue ya está hecho y debe seguir siendo correcto.
                            set +e
                            RESPUESTA=$(mktemp)
                            for T in $TICKETS; do
                              CODIGO=$(curl -s -o "$RESPUESTA" -w '%{http_code}' -u "$JIRA_USER:$JIRA_TOKEN" \
                                "$JIRA_URL/rest/api/2/issue/$T?fields=summary")
                              if [ "$CODIGO" = "200" ]; then
                                echo "- $T $(jq -r '.fields.summary' "$RESPUESTA")"
                                COMENTARIO=$(jq -n --arg texto "✅ Desplegado en la versión $TAG_NUEVO ($BUILD_URL)" '{body: $texto}')
                                CODIGO_COMENTARIO=$(curl -s -o /dev/null -w '%{http_code}' -u "$JIRA_USER:$JIRA_TOKEN" \
                                  -X POST -H 'Content-Type: application/json' --data "$COMENTARIO" \
                                  "$JIRA_URL/rest/api/2/issue/$T/comment")
                                echo "$T: comentario en Jira -> HTTP $CODIGO_COMENTARIO" >&2

                                # Busca la transición que lleva a un estado finalizado y la aplica
                                ID_FINALIZAR=$(curl -s -u "$JIRA_USER:$JIRA_TOKEN" \
                                  "$JIRA_URL/rest/api/2/issue/$T/transitions" \
                                  | jq -r '[.transitions[] | select(.to.statusCategory.key == "done")][0].id // empty')
                                if [ -n "$ID_FINALIZAR" ]; then
                                  TRANSICION=$(jq -n --arg id "$ID_FINALIZAR" '{transition: {id: $id}}')
                                  CODIGO_TRANSICION=$(curl -s -o /dev/null -w '%{http_code}' -u "$JIRA_USER:$JIRA_TOKEN" \
                                    -X POST -H 'Content-Type: application/json' --data "$TRANSICION" \
                                    "$JIRA_URL/rest/api/2/issue/$T/transitions")
                                  echo "$T: movido a Finalizada -> HTTP $CODIGO_TRANSICION" >&2
                                else
                                  echo "$T: ya estaba finalizado o no hay transición disponible" >&2
                                fi
                              else
                                echo "- $T"
                                echo "$T: no encontrado en Jira (HTTP $CODIGO)" >&2
                              fi
                            done
                            rm -f "$RESPUESTA"
                        ''').trim()
                        echo "Tickets con su título:\n${env.TICKETS_DETALLE}"
                    }
                }
            }
        }
    }

    post {
        success {
            script {
                if (env.HAY_RELEASE == 'true') {
                    sh "echo ${env.TAG_NUEVO} > ${env.ULTIMO_DESPLEGADO}"

                    def tickets = env.TICKETS_DETALLE ?: (env.TICKETS ? env.TICKETS.split(' ').collect { "- ${it}" }.join('\n') : '- Ninguno')
                    emailext(
                        to: env.AVISAR_A,
                        subject: "🚀 Desplegada la versión ${env.TAG_NUEVO} de catalogo-productos",
                        mimeType: 'text/plain',
                        body: """Se ha desplegado la versión ${env.TAG_NUEVO} (cambios desde ${env.TAG_ANTERIOR ?: 'el inicio'}).

Tickets incluidos:
${tickets}

Cambios:
${env.COMMITS}

Detalle del despliegue: ${env.BUILD_URL}
"""
                    )
                }
            }
        }
        failure {
            emailext(
                to: env.AVISAR_A,
                subject: "❌ Falló el despliegue de ${env.TAG_NUEVO ?: 'catalogo-productos'}",
                mimeType: 'text/plain',
                body: "El despliegue ha fallado. Revisa el log: ${env.BUILD_URL}console"
            )
        }
    }
}
