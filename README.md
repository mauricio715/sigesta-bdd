# sigesta-bdd

Pruebas funcionales End-to-End (E2E) de **SI-GESTA** con BDD:
Java + Maven + Cucumber + Gherkin en español + Serenity BDD + Selenium (Chrome).

Proyecto independiente del código fuente de SI-GESTA. Ningún escenario crea, modifica ni borra
datos de la base de demostración: solo inicia sesión y consulta.

## Requisitos
- Java 17+ y Maven 3.8+
- Google Chrome
- SI-GESTA corriendo: frontend `http://localhost:5173`, backend Laravel `:8000`, ai-service `:8001`, MySQL `:3306`
- Base de datos con `DemoSeeder`:
  - `admin@sigesta.com` / `password` (Administrador)
  - `operador@sigesta.com` / `password` (Operador)
  - lote `LEC-LV-2609` (proveedor Lácteos del Valle S.A.)

Para levantar SI-GESTA sin ejecutar pruebas: `ejecutar_todo.bat -SinGit -SinPruebas`.

## Ejecutar
```
mvn clean verify
```
Reporte: `target/site/serenity/index.html`

| Necesidad | Comando |
|---|---|
| Por etiqueta | `mvn clean verify -Dcucumber.filter.tags="@trazabilidad"` |
| Solo caja negra | `mvn clean verify -Dcucumber.filter.tags="@cajanegra"` |
| Un caso | `mvn clean verify -Dcucumber.filter.tags="@CN06"` |
| Sin ventana de Chrome | `mvn clean verify -Dheadless.mode=true` |
| Otro servidor | `mvn clean verify -Dwebdriver.base.url=http://servidor:5173` |

La URL base se lee de `webdriver.base.url` en `serenity.conf` (ya no está fija en el código).

## Escenarios E2E (`src/test/resources/features/sigesta_bdd.feature`)
1. Inicio de sesión exitoso como administrador → Panel de control (`@login`)
2. Trazabilidad bidireccional del lote `LEC-LV-2609` (proveedor Lácteos del Valle S.A.) (`@trazabilidad`)
3. Predicción de demanda (Machine Learning) sin errores (`@prediccion`)

## Pruebas de caja negra (`src/test/resources/features/caja_negra.feature`, `@cajanegra`)
Casos diseñados solo a partir de las entradas y salidas visibles del sistema.

| Técnica | Etiqueta | Casos | Qué se verifica |
|---|---|---|---|
| Partición de equivalencia | `@particion` | CN01–CN04 | Login: clase válida → "Panel de control"; contraseña incorrecta y correo no registrado → "Credenciales incorrectas."; campos vacíos → "Revise los datos ingresados." y sigue en `/login` |
| Adivinanza de errores | `@adivinanza` | CN05–CN07 | Trazabilidad: `LEC-LV-2609` → "Hacia adelante"; `ZZZ-0000` → "No se encontraron lotes con ese código." (texto informativo, no `role="alert"`); `LEC` → lista de lotes para elegir |
| Valores límite | `@limites` | CN08–CN10 | Predicción: el selector `#horizonte` ofrece exactamente 1, 2, 3, 6, 12 (por defecto 3); 1 y 12 meses calculan sin error y la proyección muestra 1 y 12 meses |
| Tabla de decisión | `@decision` | CN11–CN13 | Rol admin → ve "Administración" con 6 módulos; rol operador → no la ve y `/admin/usuarios` muestra "Acceso restringido" |

Se usan `Esquema del escenario` + `Ejemplos` para las particiones inválidas, los límites y la tabla de
decisión. Cada caso tiene su propia etiqueta (`@CN01` … `@CN13`).

> El backend limita el login a 10 intentos por minuto (`throttle:10,1`). Si la suite recibe un 429,
> `LoginPage` espera 62 s y reintenta una vez.

## Estructura
```
src/test/java/com/sigesta/bdd/
  pages/            BasePage, LoginPage, PanelControlPage, TrazabilidadPage, PrediccionPage, AdministracionPage
  stepdefinitions/  SigestaStepDefinitions (pasos en español)
  runners/          CucumberTestSuite (JUnit Platform Suite)
src/test/resources/
  features/         sigesta_bdd.feature, caja_negra.feature
  serenity.conf     Chrome, capturas AFTER_EACH_STEP, URL base, headless
```

## Jenkins (pipeline declarativo: `Jenkinsfile`)
Job de tipo **Pipeline** → *Pipeline script from SCM* → Git `https://github.com/mauricio715/sigesta-bdd.git`,
rama `*/main`, Script Path `Jenkinsfile`. Herramienta Maven configurada como `Maven 3.8.6`.

| Etapa | Qué hace |
|---|---|
| Clonar Repositorio | `checkout scm` con la configuración del job |
| Verificar servicios de SI-GESTA | Comprueba MySQL :3306, backend :8000 (`/up`), IA :8001 (`/docs`) y frontend :5173; si alguno no responde, falla con un mensaje que dice cuál |
| Ejecutar Pruebas E2E (Serenity BDD) | `mvn -B clean verify -Dheadless.mode=true -Dmaven.test.failure.ignore=true` |
| post / always | Publica los resultados JUnit de failsafe (`target/failsafe-reports/*.xml`) y el reporte HTML de Serenity (`allowMissing: true`) |

Parámetros del build: `HEADLESS` (por defecto `true`) y `TAGS` (filtro de Cucumber opcional).
Una prueba fallida deja el build en **UNSTABLE** (amarillo); un error de entorno o de compilación, en **FAILURE** (rojo).

Para que el reporte de Serenity se vea con estilos dentro de Jenkins hay que relajar la política CSP del
HTML Publisher, por ejemplo agregando `-Dhudson.model.DirectoryBrowserSupport.CSP=` a los argumentos de
`jenkins.xml` y reiniciando el servicio.
