# Punto de venta endurecido

POS de laboratorio con Spring Boot, React, MySQL y Nginx. Nginx publica el frontend y la API en el mismo origen. El backend y MySQL quedan en la red privada de Compose.

## Arranque local

Requiere Docker Desktop con Compose. Copia `.env.example` a `.env` y define contraseñas distintas para MySQL root, MySQL de aplicación y el administrador inicial del POS. La contraseña del POS debe tener al menos 12 caracteres y ocupar como máximo 72 bytes UTF-8. Usa datos ficticios.

```powershell
Copy-Item .env.example .env
# Completa .env y registra la aprobación de la versión a desplegar.
$env:POS_RELEASE = git rev-parse --short HEAD
docker compose config --quiet
docker compose up -d --build
docker compose ps
```

Abre `http://127.0.0.1:5173`. En el primer arranque el backend activa `POS_ADMIN_USERNAME` con la contraseña de `POS_ADMIN_PASSWORD`. Las cuentas heredadas sin hash requieren restablecer su contraseña desde la administración. Los datos de catálogo, clientes, facturas y ventas de laboratorio se conservan.

Usa una sesión con rol ADMIN para registrar usuarios, administrar el catálogo y consultar reportes. Un vendedor puede consultar el catálogo, operar ventas y ver sus propias facturas y pagos. La pantalla de pagos registra operaciones simuladas.

## Verificación y rollback

Después de que otra persona revise el commit aprobado, registra el SHA, la fecha y el resultado de salud de la app. Puedes comprobar la versión local con el script siguiente. El archivo de entorno se lee localmente y la salida omite contraseñas y tokens.

```powershell
pwsh -File scripts/verificar-despliegue.ps1 -ArchivoEntorno .env
```

Conserva las imágenes de la última versión aprobada y sus etiquetas. Para volver a una versión compatible con el esquema actual, selecciona su etiqueta y sustituye los contenedores de aplicación.

```powershell
$env:POS_RELEASE = 'SHA_PREVIO_APROBADO'
docker compose up -d --no-build --no-deps backend frontend
docker compose ps
pwsh -File scripts/verificar-despliegue.ps1 -ArchivoEntorno .env -OmitirCsp
```

MySQL conserva sus volúmenes durante el rollback de aplicación. Las versiones que cambien el esquema requieren un respaldo y un plan de restauración. Evita ejecutar una versión anterior a las correcciones en el entorno de entrega.

## CI y reglas de GitHub

CI ejecuta Maven, compilación de React y auditoría de npm. El análisis CodeQL requiere que Code Security esté habilitado, seguido de la variable de repositorio `CODEQL_ENABLED=true`. El administrador puede exigir **Backend / Maven** y **Frontend / npm** como checks en el ruleset de `main` cuando el plan de GitHub admita reglas para el repositorio privado.

Los secretos del entorno local quedan fuera de Git y de Actions. Cualquier credencial real que hubiera estado presente en el historial debe revocarse o rotarse en su sistema de origen.
