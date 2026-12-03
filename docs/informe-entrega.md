# Hardening de un punto de venta

**Proyecto final · Ciberseguridad Aplicada**

Instituto Tecnológico de Sonora · Ingeniería en Software\
Equipo registrado en el informe de trabajo · Isaac Andre Arellano y Ángel Beltrán.\
Grupo, docente, nombres oficiales y matrículas pendientes de confirmar.\
Corte de evidencia el 2 de diciembre de 2026 · Presentación prevista el 7 de diciembre de 2026.

[Repositorio del equipo](https://github.com/ArellanoAndre/proyecto-final-ciberseguridad-pos) · [PR de entrega #8](https://github.com/ArellanoAndre/proyecto-final-ciberseguridad-pos/pull/8)

## Estado de la entrega

| Indicador | Resultado observado |
| --- | --- |
| Alcance técnico | Seis hallazgos con cambios en seis PRs. El PR #8 reúne los cambios de aplicación, CI y despliegue. |
| Línea base | Commit `34ddaf1` en `main`. |
| Candidata en ejecución | Commit `5aa2140`, accesible en `127.0.0.1:5173`. |
| Verificación | Seis pruebas Maven, compilación del frontend, auditoría npm sin avisos y pruebas locales de sesión, catálogo y rollback. |
| Entrega académica | Pendientes la revisión del equipo, los datos de portada, el reporte original de UC2 y la evidencia de los controles administrados en GitHub. |

<!-- page -->

## 1. Introducción

Supermercado El Vendedor es un punto de venta de laboratorio para productos, clientes, ventas, facturas, pagos simulados y reportes. Utiliza Java 21 con Spring Boot, React con Vite, MySQL y Nginx en Docker Compose. Nginx sirve la interfaz y la API bajo el mismo origen de loopback. MySQL y Spring se mantienen dentro de la red de Compose.

La superficie revisada incluye formularios, endpoints, sesión y roles, consultas a la base, salidas HTML, configuración y workflows. El objetivo es limitar la lectura de datos y credenciales (**confidencialidad**), las escrituras y cambios de código (**integridad**) y la interrupción del servicio (**disponibilidad**). El código y el pipeline son activos críticos porque controlan qué cambios llegan a la aplicación y qué versión puede recuperarse.

### Inventario de rutas de la candidata

Cada ruta se cotejó con las anotaciones de los controladores. Los sufijos de la misma celda pertenecen al prefijo indicado. Las escrituras de la API requieren CSRF.

| Método y ruta | Módulo | Rol y autenticación |
| --- | --- | --- |
| GET `/api/salud`, `/api/auth/csrf` y `/actuator/health` | Salud y sesión | Público. Actuator queda en el backend interno. |
| POST `/api/auth/login` | Sesión | Público con token CSRF. |
| GET `/api/auth/yo`, POST `/api/auth/logout` | Sesión | Cualquier sesión autenticada. |
| POST `/api/auth/registro` | Alta | ADMIN. |
| GET `/api/productos`, `/buscar`, `/rango`, `/stock-bajo`, `/{id}` | Catálogo | ADMIN o VENDEDOR. |
| POST `/api/productos`, PUT y DELETE `/api/productos/{id}` | Catálogo | ADMIN. |
| GET `/api/categorias`, `/buscar`, `/{id}` · POST al prefijo y DELETE `/{id}` | Categorías | Lectura ADMIN o VENDEDOR. Escritura ADMIN. |
| GET `/api/clientes`, `/buscar`, `/{id}` · POST al prefijo, PUT y DELETE `/{id}` | Clientes | ADMIN o VENDEDOR. DELETE solo ADMIN. |
| GET, POST y DELETE `/api/ventas/carrito` · PUT y DELETE `/carrito/{indice}` · POST `/checkout` | Ventas | ADMIN o VENDEDOR. La venta se atribuye a la sesión. |
| GET `/api/ventas`, `/buscar`, `/cliente/{clienteId}`, `/{id}`, `/{id}/items` | Facturas | ADMIN o VENDEDOR. El vendedor solo consulta las propias. |
| POST `/api/ventas/{id}/anular` · GET `/inventario/producto/{productoId}` y `/inventario/movimientos` | Ventas e inventario | ADMIN. |
| GET `/api/pagos`, `/venta/{ventaId}` · POST `/procesar` | Pagos simulados | ADMIN o VENDEDOR. El vendedor opera sobre sus ventas. |
| GET `/api/reportes/resumen`, `/ventas`, `/exportar/html`, `/exportar/csv`, `/base-datos`, `/vendedor/{usuarioId}` | Reportes | ADMIN. |
| GET `/api/usuarios`, `/buscar`, `/{id}` · POST al prefijo y `/{id}/password` · PUT y DELETE `/{id}` | Usuarios | ADMIN. |

<!-- page -->

## 2. Análisis de vulnerabilidades

### 2.1 Metodología

Se comparó el árbol base de Git con la candidata, se revisaron Spring Security, SQL, salidas React y configuración, y se ejecutaron Maven, auditoría de npm y pruebas defensivas sobre el entorno corregido. Para la situación inicial se usaron el código base y las capturas previas del informe de trabajo. Las estimaciones CVSS 3.1 describen escenarios plausibles de la línea base y deben validarse con el equipo.

Las categorías que el equipo recuerda de UC2 son Broken Access Control, XSS y SSRF, trabajadas posiblemente en OWASP Juice Shop. El documento original de UC2 queda pendiente de cotejo. Los seis hallazgos de esta matriz se sustentan en el código del POS.

### 2.2 Matriz de identificación

| ID y hallazgo | Evidencia inicial y detección | Clasificación | CVSS 3.1 |
| --- | --- | --- | --- |
| V-01 · Inyección SQL | `ProductoConsultasInseguras.java:21,29`. Revisión manual de filtros combinados con SQL base. | CWE-89 · A03 | 8.2 · AV:N/AC:L/PR:N/UI:N/S:U/C:H/I:L/A:N |
| V-02 · Control de acceso roto | `SecurityConfig.java:41`. La p. 7 del informe previo muestra HTTP 200 en Productos sin sesión. | CWE-862 · A01 | 9.1 · AV:N/AC:L/PR:N/UI:N/S:U/C:H/I:H/A:N |
| V-03 · Salida HTML insegura | `Categorias.jsx:67`. Las pp. 8–10 del informe previo muestran interpretación de HTML en Productos y la corrección local inicial. | CWE-79 · A03 | 6.1 · AV:N/AC:L/PR:N/UI:R/S:C/C:L/I:L/A:N |
| V-04 · Contraseñas en claro | `CodificadorEnClaro.java:17,22`. Revisión manual del codificador. CVSS estima el escenario de lectura local de datos. | CWE-256 · A02 | 5.5 · AV:L/AC:L/PR:L/UI:N/S:U/C:H/I:N/A:N |
| V-05 · Credenciales incrustadas | `application.yml:51,55`. Revisión manual de configuración y clases del backend, con valores redactados. | CWE-798 · A07 | 7.5 · AV:N/AC:L/PR:N/UI:N/S:U/C:H/I:N/A:N |
| V-06 · Solicitudes salientes arbitrarias | `IntegracionServicio.java:26,33`. Revisión estática del origen del destino de la solicitud. | CWE-918 · A10 | 7.5 · AV:N/AC:L/PR:N/UI:N/S:U/C:H/I:N/A:N |

CWE identifica la debilidad técnica. OWASP Top 10 de 2021 se usa para la trazabilidad exigida por la consigna.

### 2.3 Matriz de riesgo

P = probabilidad e I = impacto, de 1 a 3. El nivel es P × I. De 1 a 2 es bajo, de 3 a 4 es medio y de 6 a 9 es alto.

| ID | Activo | Escenario | C/I/D | P | I | Nivel |
| --- | --- | --- | --- | --- | --- | --- |
| V-01 | MySQL | Lecturas indebidas y cambios potenciales según los permisos de conexión. | C, I | 3 | 3 | 9 · Alto |
| V-02 | API del POS | Lectura anónima y operaciones sin control de rol. | C, I | 3 | 3 | 9 · Alto |
| V-03 | Sesión e interfaz | Interpretación de contenido de registros en el navegador. | C, I | 2 | 3 | 6 · Alto |
| V-04 | Cuentas | Lectura de credenciales almacenadas sin hash. | C | 2 | 3 | 6 · Alto |
| V-05 | Configuración | Exposición de credenciales históricas o reutilizadas. | C, I | 3 | 3 | 9 · Alto |
| V-06 | Servicios internos | Acceso indirecto a información expuesta al backend. | C | 2 | 3 | 6 · Alto |

<!-- page -->

### 2.4 Matriz de mitigación y verificación

| ID | Código antes y después | Principio | Estado observado y PR |
| --- | --- | --- | --- |
| V-01 | SQL con filtros concatenados → parámetros en `ConsultasInseguras.java:17,19` y reportes. | Separación de código y datos. | Prueba unitaria de enlace y consulta de rango HTTP 200 en Docker. Commit `33a226a`. [PR #4](https://github.com/ArellanoAndre/proyecto-final-ciberseguridad-pos/pull/4) |
| V-02 | API abierta → roles, estado de sesión en servidor, rotación, CSRF y propiedad de ventas y pagos. | Denegación por defecto y mínimo privilegio. | Anónimo 401, vendedor 403 en Usuarios, ADMIN 200 y cierre confirmado. Commit `71cf063`. [PR #5](https://github.com/ArellanoAndre/proyecto-final-ciberseguridad-pos/pull/5) |
| V-03 | Inserción de HTML → React como texto y escape en exportación HTML. | Codificación de salida. | Catálogo verificado en Edge con el marcado benigno mostrado como texto. Commit `9cb6d50`. [PR #1](https://github.com/ArellanoAndre/proyecto-final-ciberseguridad-pos/pull/1) |
| V-04 | Codificador en claro → BCrypt, reactivación del administrador y campos de contraseña excluidos de la respuesta. | Protección de credenciales. | Dos pruebas BCrypt. MySQL confirmó 4 de 4 registros con formato BCrypt y el administrador inició sesión. Commit `a946f2f`. [PR #6](https://github.com/ArellanoAndre/proyecto-final-ciberseguridad-pos/pull/6) |
| V-05 | Secretos en YAML y código → variables de entorno, cuenta MySQL de aplicación, diagnóstico limitado y pagos sin tarjetas. | Gestión de secretos y minimización. | Arranque con env local, `.env` ignorado y respuesta de pagos sin PAN, CVV ni llaves. Commit `40d9083`. [PR #7](https://github.com/ArellanoAndre/proyecto-final-ciberseguridad-pos/pull/7) |
| V-06 | Formulario y controlador con destinos arbitrarios → retiro de las rutas y del proxy. | Reducción de superficie. | Revisión de rutas y recurso retirado rechazado con HTTP 403 en la candidata. Commit `14735e6`. [PR #2](https://github.com/ArellanoAndre/proyecto-final-ciberseguridad-pos/pull/2) |

### 2.5 Matriz de trazabilidad OWASP 2021

| Categoría | Hallazgos y control |
| --- | --- |
| A01 · Broken Access Control | V-02 · autorización en servidor y propiedad de la venta. |
| A02 · Cryptographic Failures | V-04 · BCrypt con sal y retiro de credenciales de las respuestas. |
| A03 · Injection | V-01 y V-03 · parámetros de consulta y codificación de salida. |
| A04 · Insecure Design | N/A dentro de los seis hallazgos seleccionados. |
| A05 · Security Misconfiguration | N/A dentro de los seis hallazgos seleccionados. |
| A06 · Vulnerable and Outdated Components | N/A en la matriz principal. La actualización de dependencias se registra en CI. |
| A07 · Identification and Authentication Failures | V-05 · credenciales administradas fuera del código. |
| A08 · Software and Data Integrity Failures | N/A dentro de los seis hallazgos seleccionados. |
| A09 · Security Logging and Monitoring Failures | N/A dentro de los seis hallazgos seleccionados. |
| A10 · Server-Side Request Forgery | V-06 · retiro del servicio proxy de laboratorio. |

<!-- page -->

## 3. Control de versiones seguro

El repositorio es privado. Se publicaron commits por cambio funcional y seis PRs de mitigación. V-01, V-02, V-04 y V-05 usan como base el PR anterior para facilitar su revisión cuando comparten archivos o dependencias. El PR #8 reúne el conjunto para revisión final. `main` seguía en `34ddaf1` al corte.

### Estado de la protección de main

| Regla requerida | Estado o valor | Evidencia y motivo |
| --- | --- | --- |
| PR requerido | Sin aplicación efectiva verificada. | El informe previo registra el ruleset `Proteccion-main`. La API responde HTTP 403 por el plan del repositorio privado. |
| Una aprobación | Valor de 1 en el borrador previo. Aplicación pendiente. | El equipo debe confirmar el estado desde la cuenta administradora. |
| Invalidar aprobaciones obsoletas | Pendiente de verificar. | Depende de tener un ruleset efectivo. |
| Checks requeridos | `Backend / Maven` y `Frontend / npm` existen. | Ambos checks pasaron en Actions. Falta poder exigirlos en `main`. |
| Ramas actualizadas | Pendiente de verificar. | Depende de la configuración administrada. |
| Bloquear force push y borrado | Constan en el borrador previo. Aplicación pendiente. | El plan devuelve HTTP 403 para rulesets. |
| Sin bypass de administración | Pendiente de verificar. | Hace falta evidenciar la lista de excepciones cuando el ruleset esté activo. |
| CODEOWNERS y commits firmados | Opcionales, no verificados. | El flujo actual usa ramas y pull requests. |

El rechazo de un push directo y el bloqueo de un merge con CI fallido quedan pendientes de demostrar. El PAT fine-grained requiere evidencia separada del propietario con permisos, expiración y almacenamiento, con el valor oculto. Se verificó que Git excluye `.env` y las variantes locales. La plantilla `.env.example` contiene campos en blanco para las contraseñas.

[Documentación de rulesets](https://docs.github.com/en/repositories/configuring-branches-and-merges-in-your-repository/managing-rulesets/about-rulesets)

## 4. Automatización y despliegue seguro

| Control | Resultado |
| --- | --- |
| CI | Se configuraron checkout, Maven verify, npm ci, compilación y npm audit. Permisos de lectura y acciones fijadas a SHA. Los dos jobs pasaron. |
| CodeQL | Workflow preparado para Java y JavaScript. La API devuelve HTTP 403 porque Code Scanning está deshabilitado y el job quedó omitido. Falta la comparación antes y después. |
| Dependabot | Configuración semanal para Maven, npm y Actions. La API devuelve HTTP 403 e indica que las alertas están desactivadas. |
| Dependency graph, 2FA, escaneo de secretos y push protection | Estado pendiente de verificar con el administrador. |
| Variables de entorno | Se gestionaron localmente para la práctica. CI prescinde de credenciales de despliegue. |
| Entorno y aprobación | Docker Compose en la computadora del equipo, con publicación en loopback. El equipo autorizó el plan y el arranque de laboratorio. Revisión formal del PR de entrega pendiente. |

[CI de la candidata](https://github.com/ArellanoAndre/proyecto-final-ciberseguridad-pos/actions/runs/46999608906) · [CodeQL omitido](https://github.com/ArellanoAndre/proyecto-final-ciberseguridad-pos/actions/runs/46999608958) · [Workflow CI](https://github.com/ArellanoAndre/proyecto-final-ciberseguridad-pos/blob/entrega/pos-hardening/.github/workflows/ci.yml) · [Workflow CodeQL](https://github.com/ArellanoAndre/proyecto-final-ciberseguridad-pos/blob/entrega/pos-hardening/.github/workflows/codeql.yml)

<!-- page -->

## 5. Resultados de verificación

La prueba de humo se ejecutó sobre las imágenes de la candidata. Registra estados y propiedades seguras, con cookies, tokens, contraseñas y hashes excluidos de la salida.

| Prueba | Resultado |
| --- | --- |
| Nginx y backend | Portada HTTP 200, cabecera CSP y salud `ok`. |
| Catálogo | Sin sesión HTTP 401; con ADMIN HTTP 200; rango de precios HTTP 200. |
| Inicio y cierre de sesión | Cookie HttpOnly, ID renovado al ingresar; cierre HTTP 204 y consulta de sesión posterior HTTP 401. |
| Cuentas | API sin campo de contraseña. Cuatro registros almacenados con formato BCrypt. |
| Pagos | Historial HTTP 200, sin PAN, CVV, fecha de vencimiento ni llaves. |
| SSRF | La ruta retirada respondió HTTP 403 a la comprobación de acceso. |
| Pruebas y dependencias | Seis pruebas Maven pasaron, React compiló y npm audit terminó con cero avisos. |

### Evidencia del catálogo en ejecución

![Catálogo del POS en Edge](evidencias/catalogo.png)

La fila BEB-001 presenta las etiquetas del formato anterior como parte del texto. La captura corresponde al inicio de sesión y navegación verificados en el entorno local.

### Validación del rollback

| Paso | Etiqueta | Resultado |
| --- | --- | --- |
| Desplegar candidata | `5aa2140` | Frontend y backend en ejecución. Salud HTTP 200. |
| Volver a la versión anterior compatible | `2b6628c` | Imágenes previas activas. Salud HTTP 200 y pruebas de sesión y catálogo correctas. |
| Restaurar la candidata | `5aa2140` | Salud HTTP 200 y prueba de humo correcta. MySQL conservó el mismo contenedor en los tres pasos. |

[Script y procedimiento de verificación](https://github.com/ArellanoAndre/proyecto-final-ciberseguridad-pos/tree/entrega/pos-hardening/scripts)

<!-- page -->

## 6. Conclusiones y trabajo pendiente

La revisión convirtió seis debilidades del POS en cambios trazables por ID, commit y PR. Las pruebas permitieron comprobar la diferencia entre tener un control escrito y observar su comportamiento. El producto rechazó el acceso anónimo al catálogo, mantuvo el acceso administrativo, ocultó las credenciales y volvió a una imagen anterior sin sustituir el contenedor de datos.

Para cerrar la rúbrica queda revisar y aprobar el PR de entrega, verificar la protección real de `main` y sus dos pruebas de bloqueo, habilitar o acordar evidencia alternativa de CodeQL con el docente y completar el estado de Dependabot y otros controles de GitHub. El informe original de UC2 y el reparto personal definitivo siguen pendientes de cotejo.

### Riesgos residuales

- Los commits históricos conservan configuraciones del laboratorio anterior. Una credencial real reutilizada requiere revocación o rotación en su sistema de origen.
- Conviene revisar validación del lado servidor de precios, descuentos e inventario en el carrito antes de un despliegue fuera del laboratorio.
- El rollback demostrado usa dos versiones compatibles con el mismo esquema. Un cambio de esquema requiere respaldo y una restauración comprobada.
- Falta evidencia histórica de ejecución para todos los hallazgos del estado inicial. El análisis usa capturas del informe previo y revisión estática de la línea base.

### Reparto y anexos

- El informe del 1 de diciembre atribuye a Isaac Andre la configuración inicial, la recopilación de evidencia y la primera corrección local en Productos.
- Ángel confirmó el entorno de entrega y coordinó el plan. Los commits de esta fase se publicaron con la cuenta de GitHub `angelgbd`. La validación del reparto y las conclusiones individuales queda a cargo del equipo.
- Los PRs por ID constan en la matriz de mitigación. La carpeta `docs/evidencias` contiene la captura del catálogo y las salidas sanitizadas de la prueba y el rollback.

### Bibliografía

- ITSON. Consigna del proyecto final de Ciberseguridad Aplicada, pp. 1–5, e informe de trabajo del POS al 1 de diciembre de 2026.
- [OWASP Top 10 de 2021](https://owasp.org/Top10/2021/) · [OWASP Top 10 de seguridad CI/CD](https://owasp.org/www-project-top-10-ci-cd-security-risks/)
- [FIRST, especificación CVSS 3.1](https://www.first.org/cvss/v3.1/specification-document) · [MITRE CWE](https://cwe.mitre.org/)
- [GitHub, requisitos de CodeQL en privados](https://docs.github.com/en/code-security/reference/code-scanning/troubleshoot-analysis-errors/private-repository-enablement) · [GitHub Actions, uso seguro](https://docs.github.com/en/actions/reference/security/secure-use)
