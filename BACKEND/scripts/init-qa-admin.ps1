# One-time bootstrap for the fresh LOCAL KidStyle QA database.
# Does not overwrite accounts, reset passwords, or modify role permissions.
[CmdletBinding()]
param(
    [string]$MySqlExe = 'C:\xampp\mysql\bin\mysql.exe',
    [string]$PhpExe = 'C:\xampp\php\php.exe'
)
$ErrorActionPreference = 'Stop'
foreach ($exe in @($MySqlExe, $PhpExe)) {
    if (!(Test-Path -LiteralPath $exe -PathType Leaf)) { throw "Required XAMPP executable not found: $exe" }
}
$common = @('--protocol=TCP','--host=127.0.0.1','--port=3306','--user=root','--default-character-set=utf8mb4','--batch','--skip-column-names','kidstyle')
function Query([string]$Sql) {
    $output = $Sql | & $MySqlExe @common
    if ($LASTEXITCODE -ne 0) { throw "Local KidStyle database query failed (exit $LASTEXITCODE)." }
    return $output
}
$roleId = Query "SELECT Id FROM VaiTro WHERE MaVaiTro='admin' AND TrangThai=1;"
if (@($roleId).Count -ne 1 -or "$roleId" -notmatch '^[1-9][0-9]*$') { throw 'Expected one active admin role. No account created.' }
$existing = Query "SELECT COUNT(*) FROM NhanVien n JOIN VaiTro v ON v.Id=n.VaiTroId WHERE n.LaSuperAdmin=1 OR v.MaVaiTro='admin' OR n.Email='admin@kidstyle.test';"
if ([int]$existing -ne 0) { throw 'An admin account already exists. No account or password was changed.' }
$permissionCount = Query "SELECT COUNT(*) FROM VaiTro_QuyenHan WHERE VaiTroId=$roleId;"
$totalPermissions = Query 'SELECT COUNT(*) FROM QuyenHan;'
if ([int]$permissionCount -eq 0 -or [int]$permissionCount -ne [int]$totalPermissions) { throw 'Admin role does not contain the complete permission set.' }

# Generate a unique high-entropy local password. Never write it to the console or Git.
$rng = [System.Security.Cryptography.RandomNumberGenerator]::Create()
try {
    $bytes = New-Object byte[] 24
    $rng.GetBytes($bytes)
    $password = 'Ks!9a' + [Convert]::ToBase64String($bytes)
} finally { $rng.Dispose() }
$hash = $password | & $PhpExe -r 'echo password_hash(trim(stream_get_contents(STDIN)), PASSWORD_BCRYPT, array(''cost'' => 12));'
if ($LASTEXITCODE -ne 0 -or "$hash" -notmatch '^\$2[aby]\$12\$[./A-Za-z0-9]{53}$') { throw 'BCrypt hashing failed; no account created.' }

# Credential file lives outside the repository in the current Windows user profile.
$privateDir = Join-Path $env:LOCALAPPDATA 'KidStyle-QA'
New-Item -ItemType Directory -Path $privateDir -Force | Out-Null
$credentialFile = Join-Path $privateDir ('admin-' + [Guid]::NewGuid().ToString('N') + '.txt')
$lines = @('Local QA only - keep private', 'URL: http://localhost:5173/admin/login', 'Email: admin@kidstyle.test', "Password: $password")
[System.IO.File]::WriteAllLines($credentialFile, [string[]]$lines)
try {
    # Guard again at insertion; do not update or delete existing records.
    $sql = "INSERT INTO NhanVien (Email,MatKhauHash,HoTen,VaiTroId,LaSuperAdmin,TrangThai,GhiChu) SELECT 'admin@kidstyle.test','$hash','KidStyle QA Admin',$roleId,1,1,'Local QA bootstrap' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM NhanVien n JOIN VaiTro v ON v.Id=n.VaiTroId WHERE n.LaSuperAdmin=1 OR v.MaVaiTro='admin' OR n.Email='admin@kidstyle.test'); SELECT ROW_COUNT();"
    $inserted = Query $sql
    if ([int]$inserted -ne 1) { throw 'No new account inserted; existing admin preserved.' }
    $result = Query "SELECT n.Id,n.Email,v.MaVaiTro,n.LaSuperAdmin,n.TrangThai FROM NhanVien n JOIN VaiTro v ON v.Id=n.VaiTroId WHERE n.Email='admin@kidstyle.test';"
    Write-Host "Created local QA admin: $result"
    Write-Host "Permissions: $permissionCount / $totalPermissions"
    Write-Host "Credentials saved privately at: $credentialFile"
    Write-Host 'Open the credential file locally. Do not paste its password into chat or commit it.'
} finally {
    $password = $null
    $hash = $null
    $lines = $null
}
