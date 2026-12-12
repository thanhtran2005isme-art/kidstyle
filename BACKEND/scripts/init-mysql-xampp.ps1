# Bootstrap a fresh LOCAL KidStyle database. Never overwrites an existing database.
[CmdletBinding()]
param(
    [string]$MySqlExe = 'C:\xampp\mysql\bin\mysql.exe',
    [ValidateRange(1,65535)][int]$Port = 3306,
    [string]$User = 'root'
)
$ErrorActionPreference = 'Stop'
if (!(Test-Path -LiteralPath $MySqlExe -PathType Leaf)) {
    throw "mysql.exe was not found: $MySqlExe. Set -MySqlExe to the XAMPP client path."
}
$schema = (Resolve-Path (Join-Path $PSScriptRoot '..\Database\kidstyle-mysql.sql')).Path
if ($User -notmatch '^[a-zA-Z0-9_.-]+$') { throw 'Invalid local database username.' }
$argsCommon = @('--protocol=TCP','--host=127.0.0.1',"--port=$Port","--user=$User",'--default-character-set=utf8mb4')
function Invoke-MySqlQuery([string]$Query) {
    $result = & $MySqlExe @argsCommon --batch --skip-column-names "--execute=$Query"
    if ($LASTEXITCODE -ne 0) { throw "MySQL query failed (exit $LASTEXITCODE)." }
    return $result
}
$version = Invoke-MySqlQuery 'SELECT VERSION();'
Write-Host "Local database server: $version"
$exists = Invoke-MySqlQuery "SELECT COUNT(*) FROM information_schema.SCHEMATA WHERE SCHEMA_NAME='kidstyle';"
if ([int]$exists -ne 0) {
    throw "Database kidstyle already exists. Import was skipped; inspect it separately. No existing database was changed."
}
Write-Host 'Creating new kidstyle schema and reference data...'
$p = Start-Process -FilePath $MySqlExe -ArgumentList $argsCommon -RedirectStandardInput $schema -NoNewWindow -Wait -PassThru
if ($p.ExitCode -ne 0) {
    throw "Schema import failed (exit $($p.ExitCode)). A partial new database may exist. Inspect it manually; no automatic drop or retry is performed."
}
$count = Invoke-MySqlQuery "SELECT COUNT(*) FROM information_schema.TABLES WHERE TABLE_SCHEMA='kidstyle' AND TABLE_TYPE='BASE TABLE';"
if ([int]$count -ne 51) { throw "Expected 51 base tables, got $count." }
$counts = Invoke-MySqlQuery 'SELECT COUNT(*) FROM kidstyle.DanhMuc; SELECT COUNT(*) FROM kidstyle.QuyenHan; SELECT COUNT(*) FROM kidstyle.VaiTro;'
Write-Host "PASS: $count tables created. Category / permission / role row counts:"
$counts | ForEach-Object { Write-Host $_ }
Write-Host 'No account or legacy order/product data was imported. Set service connection strings separately if local credentials differ.'
