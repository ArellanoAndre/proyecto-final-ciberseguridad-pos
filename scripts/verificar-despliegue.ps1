param(
    [string]$ArchivoEntorno = '.env',
    [int]$Puerto = 5173,
    [switch]$OmitirCsp,
    [string]$Salida
)

$ErrorActionPreference = 'Stop'
$origen = [uri]"http://127.0.0.1:$Puerto"
$variables = @{}
foreach ($linea in Get-Content -LiteralPath $ArchivoEntorno) {
    if ($linea -match '^(POS_ADMIN_USERNAME|POS_ADMIN_PASSWORD)=(.*)$') {
        $variables[$Matches[1]] = $Matches[2].Trim('"').Trim("'")
    }
}
if (-not $variables.POS_ADMIN_PASSWORD) {
    throw 'El entorno de prueba requiere POS_ADMIN_PASSWORD.'
}
if (-not $variables.POS_ADMIN_USERNAME) {
    $variables.POS_ADMIN_USERNAME = 'admin'
}

$resultados = [Collections.Generic.List[object]]::new()

function Comprobar($nombre, $actual, $esperado) {
    if ($actual -ne $esperado) {
        throw "$nombre devolvió $actual. Se esperaba $esperado."
    }
    $resultados.Add([pscustomobject]@{ prueba = $nombre; resultado = $actual })
}

function ConsultarApi($ruta) {
    Invoke-WebRequest -Uri ([uri]::new($origen, "/api/$ruta")) -WebSession $sesion -SkipHttpErrorCheck
}

$sesion = [Microsoft.PowerShell.Commands.WebRequestSession]::new()
$pagina = Invoke-WebRequest -Uri $origen -SkipHttpErrorCheck
Comprobar 'Frontend' $pagina.StatusCode 200
if (-not $OmitirCsp) {
    Comprobar 'CSP en frontend' ([bool]$pagina.Headers['Content-Security-Policy']) $true
}
$salud = ConsultarApi 'salud'
Comprobar 'Salud del backend' ($salud.Content | ConvertFrom-Json).estado 'ok'
Comprobar 'Productos sin sesión' (ConsultarApi 'productos').StatusCode 401

$csrf = (ConsultarApi 'auth/csrf').Content | ConvertFrom-Json
$cookieAntes = $sesion.Cookies.GetCookies($origen)['PVSESSION']
$cuerpo = @{
    username = $variables.POS_ADMIN_USERNAME
    password = $variables.POS_ADMIN_PASSWORD
} | ConvertTo-Json -Compress
$parametrosLogin = @{
    Uri = [uri]::new($origen, '/api/auth/login')
    Method = 'Post'
    Body = $cuerpo
    ContentType = 'application/json; charset=utf-8'
    Headers = @{ $csrf.headerName = $csrf.token }
    WebSession = $sesion
    SkipHttpErrorCheck = $true
}
$login = Invoke-WebRequest @parametrosLogin
Comprobar 'Inicio de sesión' $login.StatusCode 200
$cookieDespues = $sesion.Cookies.GetCookies($origen)['PVSESSION']
$rotacion = $null -ne $cookieAntes -and $null -ne $cookieDespues -and $cookieAntes.Value -ne $cookieDespues.Value
Comprobar 'Rotación de sesión al ingresar' $rotacion $true
Comprobar 'Cookie HttpOnly' $cookieDespues.HttpOnly $true
$campos = ($login.Content | ConvertFrom-Json).PSObject.Properties.Name | Sort-Object
Comprobar 'Campos públicos de sesión' ($campos -join ',') 'autoridades,username'
Comprobar 'Productos con administrador' (ConsultarApi 'productos').StatusCode 200

$rango = ConsultarApi 'productos/rango?minimo=0&maximo=10000'
Comprobar 'Consulta de precios parametrizada' $rango.StatusCode 200
$productos = $rango.Content | ConvertFrom-Json
Comprobar 'Catálogo precargado' ((@($productos).Count -ge 1) -and $rango.Content.StartsWith('[')) $true

$usuarios = ConsultarApi 'usuarios'
Comprobar 'Perfil administrativo' $usuarios.StatusCode 200
Comprobar 'API de usuarios omite contraseñas' ($usuarios.Content -notmatch '(?i)"password"\s*:') $true

$pagos = ConsultarApi 'pagos'
Comprobar 'Historial de pagos simulados' $pagos.StatusCode 200
Comprobar 'API de pagos omite datos de tarjetas' ($pagos.Content -notmatch '(?i)"(?:numeroTarjeta|cvv|fechaVencimiento|apiKey)"\s*:') $true
if (-not $OmitirCsp) {
    Comprobar 'Ruta de integración retirada' (ConsultarApi 'integraciones').StatusCode 403
}

$csrfNuevo = (ConsultarApi 'auth/csrf').Content | ConvertFrom-Json
$parametrosCierre = @{
    Uri = [uri]::new($origen, '/api/auth/logout')
    Method = 'Post'
    Headers = @{ $csrfNuevo.headerName = $csrfNuevo.token }
    WebSession = $sesion
    SkipHttpErrorCheck = $true
}
$cierre = Invoke-WebRequest @parametrosCierre
Comprobar 'Cierre de sesión' $cierre.StatusCode 204
Comprobar 'Sesión invalidada' (ConsultarApi 'auth/yo').StatusCode 401

if ($Salida) {
    $resultados | ConvertTo-Json -Depth 3 | Set-Content -LiteralPath $Salida -Encoding utf8
}
$resultados | Format-Table -AutoSize
