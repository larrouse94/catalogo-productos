// Pipeline de despliegue de catalogo-productos, común a los tres entornos.
// El entorno se deduce del nombre del job:
//   catalogo-productos-dsa → DSA (despliega el último tag dsa-X.Y.Z-N)
//   catalogo-productos-pre → PRE (despliega el último tag pre-X.Y.Z-N)
//   catalogo-productos-pro → PRO (despliega el último tag vX.Y.Z)
// Se lanza a mano ("Construir ahora"). Despliega la última release de su entorno:
// compila, levanta la API en Docker, comprueba que responde, sube el código a la
// carpeta SVN del entorno, comenta en Jira (y en PRO pasa los tickets a Finalizada)
// y envía un email.

pipeline {
    agent any

    environment {
        AVISAR_A = 'alejandro.larrosa.pinar@gmail.com'
        JIRA_URL = 'https://larrouse94.atlassian.net'
    }

    stages {
        stage('Entorno y release') {
            steps {
                script {
                    // ---- Configuración de cada entorno ----
                    def entornos = [
                        dsa: [ENTORNO: 'DSA', PROYECTO: 'catalogo-dsa',       CONTENEDOR: 'catalogo-dsa', IMAGEN_TAG: 'dsa',
                              API_PORT: '8083', DB_PORT: '5433', ADMINER_PORT: '8093', SVN_CARPETA_ENTORNO: 'dsa'],
                        pre: [ENTORNO: 'PRE', PROYECTO: 'catalogo-pre',       CONTENEDOR: 'catalogo-pre', IMAGEN_TAG: 'pre',
                              API_PORT: '8084', DB_PORT: '5434', ADMINER_PORT: '8094', SVN_CARPETA_ENTORNO: 'pre'],
                        pro: [ENTORNO: 'PRO', PROYECTO: 'catalogo-productos', CONTENEDOR: 'catalogo',     IMAGEN_TAG: 'pro',
                              API_PORT: '8082', DB_PORT: '5432', ADMINER_PORT: '8081', SVN_CARPETA_ENTORNO: 'pro'],
                    ]
                    def sufijo = env.JOB_NAME.tokenize('-').last().toLowerCase()
                    def config = entornos[sufijo]
                    if (config == null) {
                        error("El nombre del job debe terminar en -dsa, -pre o -pro (ahora es '${env.JOB_NAME}')")
                    }
                    for (String clave : config.keySet()) {
                        env."${clave}" = config[clave]
                    }
                    env.SVN_URL     = "svn://svn/catalogo/${env.SVN_CARPETA_ENTORNO}"
                    env.SVN_CARPETA = "/svn-trabajo/catalogo-${env.SVN_CARPETA_ENTORNO}"   // en tu Mac: ~/svn-trabajo/catalogo-<entorno>
                }

                git branch: 'master', url: 'https://github.com/larrouse94/catalogo-productos.git'
                sh 'git fetch --tags --force -q'

                script {
                    // Tags del entorno, ordenados de más antiguo a más nuevo.
                    // PRO: solo vX.Y.Z exactos, para no coger nunca una release de DSA o PRE.
                    def listar = '''(
                        case "$ENTORNO" in
                          PRO) git tag -l 'v*' | grep -E '^v[0-9]+\\.[0-9]+\\.[0-9]+$' ;;
                          DSA) git tag -l 'dsa-*' ;;
                          PRE) git tag -l 'pre-*' ;;
                        esac
                    ) | sort -V'''
                    env.TAG_NUEVO    = sh(script: listar + ' | tail -n1', returnStdout: true).trim()
                    env.TAG_ANTERIOR = sh(script: listar + ' | tail -n2 | head -n1', returnStdout: true).trim()
                    if (env.TAG_ANTERIOR == env.TAG_NUEVO) { env.TAG_ANTERIOR = '' }

                    if (!env.TAG_NUEVO) {
                        error("No hay ninguna release de ${env.ENTORNO}. Créala en GitHub: Actions → Crear release → ${env.ENTORNO}.")
                    }
                    currentBuild.displayName = "#${env.BUILD_NUMBER} ${env.TAG_NUEVO}"
                    currentBuild.description = "${env.ENTORNO}: despliegue de ${env.TAG_NUEVO}"
                    echo "Entorno ${env.ENTORNO}: se despliega ${env.TAG_NUEVO} (anterior: ${env.TAG_ANTERIOR ?: 'ninguna'})"
                    sh "git checkout -q ${env.TAG_NUEVO}"
                }
            }
        }

        stage('Compilar y tests') {
            steps {
                dir('api') {
                    sh 'mvn -B clean install'
                }
            }
        }

        stage('Desplegar') {
            environment {
                DB_NAME     = 'tienda'
                DB_USER     = 'tienda_user'
                DB_PASSWORD = credentials('catalogo-db-password')
            }
            steps {
                // Cada entorno es un proyecto de Docker distinto, con sus contenedores,
                // su base de datos y sus puertos (ver docker-compose.yml)
                sh 'docker compose -p "$PROYECTO" up -d --build'
            }
        }

        stage('Comprobar') {
            steps {
                sh '''
                    for i in $(seq 1 12); do
                      curl -fsS "http://host.docker.internal:$API_PORT/actuator/health" && exit 0
                      sleep 5
                    done
                    echo "La API de $ENTORNO no responde en el puerto $API_PORT"; exit 1
                '''
            }
        }

        stage('Tickets incluidos') {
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
            steps {
                withCredentials([usernamePassword(credentialsId: 'svn-cliente',
                                                  usernameVariable: 'SVN_USER',
                                                  passwordVariable: 'SVN_PASS')]) {
                    sh '''
                        SVN="svn --non-interactive --no-auth-cache --username $SVN_USER --password $SVN_PASS"

                        # 0. La carpeta del entorno en el servidor SVN (se crea la primera vez)
                        $SVN info "$SVN_URL" >/dev/null 2>&1 || \
                          $SVN mkdir --parents -m "Crear la carpeta del entorno $ENTORNO" "$SVN_URL"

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
                          $SVN commit -m "Release $TAG_NUEVO ($ENTORNO): ${TICKETS:-sin tickets}"
                        else
                          echo "El SVN de $ENTORNO ya tenía el código de $TAG_NUEVO: no hay nada que subir"
                        fi
                    '''
                }
            }
        }

        stage('Jira') {
            when { expression { env.TICKETS } }
            steps {
                withCredentials([usernamePassword(credentialsId: 'jira-api',
                                                  usernameVariable: 'JIRA_USER',
                                                  passwordVariable: 'JIRA_TOKEN')]) {
                    script {
                        // Por cada ticket: lee su título y comenta en qué entorno se ha desplegado.
                        // Solo en PRO, además, lo pasa a Finalizada.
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
                                COMENTARIO=$(jq -n --arg texto "✅ Desplegado en $ENTORNO con la release $TAG_NUEVO ($BUILD_URL)" '{body: $texto}')
                                CODIGO_COMENTARIO=$(curl -s -o /dev/null -w '%{http_code}' -u "$JIRA_USER:$JIRA_TOKEN" \
                                  -X POST -H 'Content-Type: application/json' --data "$COMENTARIO" \
                                  "$JIRA_URL/rest/api/2/issue/$T/comment")
                                echo "$T: comentario en Jira -> HTTP $CODIGO_COMENTARIO" >&2

                                if [ "$ENTORNO" = "PRO" ]; then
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
                def tickets = env.TICKETS_DETALLE ?: (env.TICKETS ? env.TICKETS.split(' ').collect { "- ${it}" }.join('\n') : '- Ninguno')
                emailext(
                    to: env.AVISAR_A,
                    subject: "🚀 [${env.ENTORNO}] Desplegada ${env.TAG_NUEVO} de catalogo-productos",
                    mimeType: 'text/plain',
                    body: """Se ha desplegado ${env.TAG_NUEVO} en ${env.ENTORNO} (cambios desde ${env.TAG_ANTERIOR ?: 'el inicio'}).

API: http://localhost:${env.API_PORT}/api/productos

Tickets incluidos:
${tickets}

Cambios:
${env.COMMITS}

Detalle del despliegue: ${env.BUILD_URL}
"""
                )
            }
        }
        failure {
            emailext(
                to: env.AVISAR_A,
                subject: "❌ [${env.ENTORNO ?: '?'}] Falló el despliegue de ${env.TAG_NUEVO ?: 'catalogo-productos'}",
                mimeType: 'text/plain',
                body: "El despliegue ha fallado. Revisa el log: ${env.BUILD_URL}console"
            )
        }
    }
}
