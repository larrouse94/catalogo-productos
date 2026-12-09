// Pipeline de despliegue de catalogo-productos.
// Cada 5 minutos busca una release nueva (tag vX.Y.Z) en GitHub; si la hay:
// compila, despliega con docker compose, comprueba la API y envía un email
// con los tickets incluidos desde la release anterior.

pipeline {
    agent any

    // Revisa cada 5 minutos si hay una release nueva
    triggers { cron('H/5 * * * *') }

    environment {
        ULTIMO_DESPLEGADO = '/var/jenkins_home/catalogo-ultimo-desplegado.txt'
        AVISAR_A          = 'alejandro.larrosa.pinar@gmail.com'
    }

    stages {
        stage('Buscar release nueva') {
            steps {
                git branch: 'main', url: 'https://github.com/larrouse94/catalogo-productos.git'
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
    }

    post {
        success {
            script {
                if (env.HAY_RELEASE == 'true') {
                    sh "echo ${env.TAG_NUEVO} > ${env.ULTIMO_DESPLEGADO}"

                    def tickets = env.TICKETS ? env.TICKETS.split(' ').collect { "- ${it}" }.join('\n') : '- Ninguno'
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
