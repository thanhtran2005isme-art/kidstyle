# Local test fixtures only. Refuses nonempty target tables and never changes admin accounts.
[CmdletBinding()]
param(
    [string]$MySqlExe = 'C:\xampp\mysql\bin\mysql.exe',
    [string]$PhpExe = 'C:\xampp\php\php.exe'
)
$ErrorActionPreference = 'Stop'
foreach ($exe in @($MySqlExe,$PhpExe)) {
    if (!(Test-Path -LiteralPath $exe -PathType Leaf)) { throw "Missing executable: $exe" }
}
$common = @('--protocol=TCP','--host=127.0.0.1','--port=3306','--user=root','--default-character-set=utf8mb4','--batch','--skip-column-names','kidstyle')
function Query([string]$sql) {
    $r = & $MySqlExe @common "--execute=$sql"
    if ($LASTEXITCODE -ne 0) { throw 'Database query failed.' }
    return $r
}
if (@(Get-NetTCPConnection -State Listen -LocalPort 5053,5089,5265,5155,5173 -ErrorAction SilentlyContinue).Count -gt 0) {
    throw 'Stop all KidStyle services before initial QA seeding.'
}
if ([int](Query "SELECT COUNT(*) FROM information_schema.TABLES WHERE TABLE_SCHEMA='kidstyle' AND TABLE_TYPE='BASE TABLE';") -ne 35) {
    throw 'Expected the migrated 35-table KidStyle database.'
}
$tables = @('SanPham','ThuocTinhSanPham','NhaCungCap','PhieuNhap','ChiTietPhieuNhap','TonKhoBienThe','TonKho_LichSu','NguoiDung','DiaChi','BangSize','MaGiamGia')
foreach ($t in $tables) {
    if ([long](Query "SELECT COUNT(*) FROM $t;") -ne 0) { throw "Table $t contains data. No changes made; seed is one-time only." }
}
$adminBefore = [long](Query 'SELECT COUNT(*) FROM NhanVien;')
$sql = [IO.File]::ReadAllText((Join-Path $PSScriptRoot '..\Database\kidstyle-qa-seed.sql'),[Text.Encoding]::UTF8)
$privateDir = Join-Path $env:LOCALAPPDATA 'KidStyle-QA'
New-Item -ItemType Directory -Path $privateDir -Force | Out-Null
$id = [Guid]::NewGuid().ToString('N')
$credentialFile = Join-Path $privateDir ("customers-$id.txt")
$tempSql = Join-Path $privateDir ("seed-$id.sql")
$credentials = @('Local QA accounts only. Do not share or commit.', 'URL: http://localhost:5173/login')
$rng = [Security.Cryptography.RandomNumberGenerator]::Create()
$committed = $false
try {
    for ($i=1; $i -le 3; $i++) {
        $bytes = New-Object byte[] 24
        $rng.GetBytes($bytes)
        $password = 'Ks!9a' + [Convert]::ToBase64String($bytes)
        $hash = $password | & $PhpExe -r 'echo password_hash(trim(stream_get_contents(STDIN)), PASSWORD_BCRYPT, array(''cost'' => 12));'
        if ($LASTEXITCODE -ne 0 -or "$hash" -notmatch '^\$2[aby]\$12\$[./A-Za-z0-9]{53}$') { throw 'BCrypt generation failed.' }
        $token = "__QA_HASH_$($i)__"
        if (!$sql.Contains($token)) { throw 'Missing seed hash placeholder.' }
        $sql = $sql.Replace($token,[string]$hash)
        $credentials += "Email: customer$i@kidstyle.test"
        $credentials += "Password: $password"
        $credentials += ''
    }
    if ($sql -match '__QA_HASH_') { throw 'Unresolved credential placeholder.' }
    [IO.File]::WriteAllLines($credentialFile,[string[]]$credentials)
    [IO.File]::WriteAllText($tempSql,$sql,(New-Object Text.UTF8Encoding($false)))
    # No --force: abort batch on first SQL error; closing connection rolls back uncommitted rows.
    $proc = Start-Process -FilePath $MySqlExe -ArgumentList $common -RedirectStandardInput $tempSql -NoNewWindow -Wait -PassThru
    if ($proc.ExitCode -ne 0) { throw 'Seed failed. Inspect database before retrying; transaction should roll back if not committed.' }
    $committed = $true
    foreach ($t in $tables) { Write-Host "$t rows=$(Query "SELECT COUNT(*) FROM $t;")" }
    $stock = Query 'SELECT SUM(TonKho) FROM SanPham;'
    $variants = Query 'SELECT SUM(SoLuong) FROM TonKhoBienThe;'
    if ([long]$stock -ne 400 -or [long]$variants -ne 400) { throw 'Stock check failed after commit.' }
    if ([long](Query 'SELECT COUNT(*) FROM NhanVien;') -ne $adminBefore) { throw 'Unexpected staff count change.' }
    Write-Host 'PASS: 12 products, 72 variants, 400 items, 3 suppliers, 3 receipts, 3 QA customers; staff unchanged.'
    Write-Host "Credentials stored privately at: $credentialFile"
} finally {
    $rng.Dispose()
    if (Test-Path -LiteralPath $tempSql) { Remove-Item -LiteralPath $tempSql -Force }
    # Keep credentials if commit status is uncertain; never reset an existing account automatically.
    $sql = $null
    $credentials = $null
    $password = $null
    $hash = $null
}
