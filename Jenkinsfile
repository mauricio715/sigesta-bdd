// Pipeline de pruebas E2E de SI-GESTA (Cucumber + Serenity BDD + Selenium).
// Job de tipo "Pipeline script from SCM": Jenkins lee este archivo desde la rama main.
pipeline {
    agent any

    tools {
        maven 'Maven 3.8.6'
    }

    options {
        timestamps()
        timeout(time: 30, unit: 'MINUTES')
        buildDiscarder(logRotator(numToKeepStr: '15'))
    }

    parameters {
        booleanParam(name: 'HEADLESS', defaultValue: true,
                description: 'Chrome sin ventana. Necesario cuando Jenkins corre como servicio de Windows (sin escritorio).')
        string(name: 'TAGS', defaultValue: '',
                description: 'Filtro de Cucumber opcional, p. ej. @cajanegra o @trazabilidad. Vacío = los 16 escenarios.')
    }

    stages {
        stage('Clonar Repositorio') {
            steps {
                // El job ya está configurado con el repositorio y la rama main: se reutiliza esa configuración
                checkout scm
            }
        }

        stage('Verificar servicios de SI-GESTA') {
            steps {
                // Las pruebas no levantan SI-GESTA: si un servicio no responde, se detiene aquí con un mensaje claro
                powershell '''
                    $ErrorActionPreference = 'Stop'
                    function Probar-Puerto([int]$puerto) {
                        # Un TcpClient por defecto solo usa IPv4; se crea con la familia de cada dirección para llegar a ::1 (Vite)
                        foreach ($h in @('127.0.0.1', '::1')) {
                            $ip = [Net.IPAddress]::Parse($h)
                            $c = New-Object Net.Sockets.TcpClient($ip.AddressFamily)
                            try { $c.Connect($ip, $puerto); return $true } catch { } finally { $c.Close() }
                        }
                        return $false
                    }
                    function Probar-Http([string]$url) {
                        # El servidor PHP atiende una petición a la vez: se reintenta hasta 3 veces con 30 s de espera cada una
                        for ($i = 1; $i -le 3; $i++) {
                            try { Invoke-WebRequest -Uri $url -UseBasicParsing -TimeoutSec 30 | Out-Null; return $true }
                            catch { Write-Output ("  intento {0}/3 sin respuesta de {1}: {2}" -f $i, $url, $_.Exception.Message) }
                        }
                        return $false
                    }
                    $servicios = @(
                        @{ Puerto = 3306; Nombre = 'MySQL (base de datos sigesta_db)';     Url = $null },
                        @{ Puerto = 8000; Nombre = 'Backend Laravel (API /api/v1)';        Url = 'http://127.0.0.1:8000/up' },
                        @{ Puerto = 8001; Nombre = 'Microservicio de IA (FastAPI)';        Url = 'http://127.0.0.1:8001/docs' },
                        @{ Puerto = 5173; Nombre = 'Frontend React (Vite)';                Url = 'http://localhost:5173/' }
                    )
                    $caidos = @()
                    foreach ($s in $servicios) {
                        $ok = Probar-Puerto $s.Puerto
                        if ($ok -and $s.Url) {
                            $ok = Probar-Http $s.Url
                        }
                        if ($ok) { Write-Output ("OK     :{0}  {1}" -f $s.Puerto, $s.Nombre) }
                        else     { Write-Output ("NO RESPONDE :{0}  {1}" -f $s.Puerto, $s.Nombre); $caidos += ":$($s.Puerto) $($s.Nombre)" }
                    }
                    if ($caidos.Count -gt 0) {
                        throw ("SI-GESTA no está listo para las pruebas. Servicios sin responder: " + ($caidos -join '; ') +
                               ". Levántelos con ejecutar_todo.bat -SinGit -SinPruebas (en la carpeta sigesta-bdd) y vuelva a lanzar el build.")
                    }
                '''
            }
        }

        stage('Ejecutar Pruebas E2E (Serenity BDD)') {
            steps {
                script {
                    def filtro = params.TAGS?.trim() ? "\"-Dcucumber.filter.tags=${params.TAGS.trim()}\"" : ''
                    // maven.test.failure.ignore: si una prueba falla el build queda UNSTABLE (amarillo) y se
                    // publican igual los reportes; un error de compilación o de entorno lo deja en FAILURE (rojo).
                    bat "mvn -B clean verify -Dheadless.mode=${params.HEADLESS} -Dmaven.test.failure.ignore=true ${filtro}"
                }
            }
        }
    }

    post {
        always {
            // Conteo de pruebas y tendencia por build (pestaña "Test Result")
            junit testResults: 'target/failsafe-reports/*.xml', allowEmptyResults: true
            publishHTML(target: [
                allowMissing: true,
                alwaysLinkToLastBuild: true,
                keepAll: true,
                reportDir: 'target/site/serenity',
                reportFiles: 'index.html',
                reportName: 'Serenity Report SI-GESTA'
            ])
        }
    }
}
