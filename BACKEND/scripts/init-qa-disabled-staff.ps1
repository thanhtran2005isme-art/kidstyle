# Local KidStyle QA fixture; creates only one disabled non-admin employee.
[CmdletBinding()]
param([string]$MySqlExe='C:\xampp\mysql\bin\mysql.exe',[string]$PhpExe='C:\xampp\php\php.exe')
$ErrorActionPreference='Stop'
foreach($exe in @($MySqlExe,$PhpExe)){if(!(Test-Path -LiteralPath $exe -PathType Leaf)){throw "Missing XAMPP executable: $exe"}}
$common=@('--protocol=TCP','--host=127.0.0.1','--port=3306','--user=root','--default-character-set=utf8mb4','--batch','--skip-column-names','kidstyle')
function Query([string]$sql){
    $r=& $MySqlExe @common "--execute=$sql"
    if($LASTEXITCODE -ne 0){throw 'Local MySQL query failed.'}
    return $r
}
if([int](Query "SELECT COUNT(*) FROM information_schema.TABLES WHERE TABLE_SCHEMA='kidstyle' AND TABLE_TYPE='BASE TABLE';") -ne 35){throw 'Expected local 35-table schema.'}
$role=Query "SELECT Id FROM VaiTro WHERE MaVaiTro='sales_staff' AND TrangThai=1;"
if(@($role).Count -ne 1 -or "$role" -notmatch '^[1-9][0-9]*$'){throw 'Expected one active sales_staff role.'}
$existing=[int](Query "SELECT COUNT(*) FROM NhanVien WHERE Email='disabled-staff@kidstyle.test';")
if($existing -gt 0){
    if([int](Query "SELECT COUNT(*) FROM NhanVien WHERE Email='disabled-staff@kidstyle.test' AND TrangThai=0 AND LaSuperAdmin=0 AND BiKhoa=0 AND VaiTroId=$role AND GhiChu='QA TS01 disabled fixture';") -eq 1){Write-Host 'PASS: existing disabled QA staff fixture unchanged.';exit 0}
    throw 'Existing email does not match the expected QA fixture. No account changed.'
}
# A random, discarded password means the fixture cannot be used as a known login.
# TC-01-08 exercises the disabled-status check, which occurs before password validation.
$rng=[Security.Cryptography.RandomNumberGenerator]::Create()
try{$bytes=New-Object byte[] 32;$rng.GetBytes($bytes);$random=[Convert]::ToBase64String($bytes)}finally{$rng.Dispose()}
$hash=$random | & $PhpExe -r 'echo password_hash(trim(stream_get_contents(STDIN)), PASSWORD_BCRYPT, array(''cost'' => 12));'
if($LASTEXITCODE -ne 0 -or "$hash" -notmatch '^\$2[aby]\$12\$[./A-Za-z0-9]{53}$'){throw 'BCrypt hash generation failed.'}
$sql="INSERT INTO NhanVien (Email,MatKhauHash,HoTen,VaiTroId,LaSuperAdmin,TrangThai,BiKhoa,GhiChu) SELECT 'disabled-staff@kidstyle.test','$hash','QA Disabled Staff',$role,0,0,0,'QA TS01 disabled fixture' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM NhanVien WHERE Email='disabled-staff@kidstyle.test'); SELECT ROW_COUNT();"
if([int](Query $sql) -ne 1){throw 'No fixture inserted.'}
$random=$null;$hash=$null;$sql=$null
Write-Host 'PASS: created disabled-staff@kidstyle.test (sales_staff, inactive, not locked, not SuperAdmin). Existing accounts unchanged.'
