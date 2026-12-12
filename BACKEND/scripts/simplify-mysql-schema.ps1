# Local-only migration from the 51-table KidStyle schema to 35 tables.
# Default is read-only. -Apply requires all services stopped, a complete backup,
# no rows in retired tables, and no populated product collection references.
# No database reset, FK-check bypass, or automatic rollback/drop of unknown data.
[CmdletBinding()]
param(
    [switch]$Apply,
    [string]$MySqlExe = 'C:\xampp\mysql\bin\mysql.exe',
    [string]$DumpExe = 'C:\xampp\mysql\bin\mysqldump.exe'
)
$ErrorActionPreference = 'Stop'
if (!(Test-Path -LiteralPath $MySqlExe -PathType Leaf)) { throw "Missing mysql.exe: $MySqlExe" }
$common = @('--protocol=TCP','--host=127.0.0.1','--port=3306','--user=root','--default-character-set=utf8mb4','--batch','--skip-column-names','kidstyle')
$keep = @(
    'NguoiDung','DanhMuc','SanPham','ThuocTinhSanPham','GioHang','DonHang','ChiTietDonHang',
    'DanhSachYeuThich','DanhGia','DiaChi','MaGiamGia','Banner','TonKho_LichSu','CanhBaoTonKho',
    'CauHinhCuaHang','LichSuThanhToan','ThongBao','NhatKyHoatDong','NhaCungCap','PhieuNhap',
    'ChiTietPhieuNhap','TonKhoBienThe','PasswordResetToken','OtpCode','LoginActivity',
    'EmailVerificationToken','BangSize','CauHoiSanPham','PhienXemSanPham','LichSuTrangThaiVanChuyen',
    'VaiTro','QuyenHan','VaiTro_QuyenHan','NhanVien','LichSuDangNhapNV'
)
# Children before parents; self-referencing MenuDieuHuong is empty.
$retire = @(
    'ChiTietFlashSale','LookbookHotspot','TinNhan','SanPhamEmbedding','LichSuDiem',
    'GioiThieu','DangKyNewsletter','HomepageBlock','MenuDieuHuong','CauHinhTrangChu',
    'TrangTinh','KhuyenMai','FlashSale','Lookbook','CuocHoiThoai','BoSuuTap'
)
function Query([string]$sql) {
    $result = & $MySqlExe @common "--execute=$sql"
    if ($LASTEXITCODE -ne 0) { throw "MySQL command failed (exit $LASTEXITCODE)." }
    return $result
}
function Tables {
    @(Query "SELECT TABLE_NAME FROM information_schema.TABLES WHERE TABLE_SCHEMA='kidstyle' AND TABLE_TYPE='BASE TABLE' ORDER BY TABLE_NAME;")
}
function CountRows([string]$table) {
    if ($table -notin ($keep + $retire)) { throw "Unexpected table name: $table" }
    return [long](Query ('SELECT COUNT(*) FROM ' + $table + ';'))
}
function AssertQuiescent {
    $ports = @(Get-NetTCPConnection -State Listen -LocalPort 5053,5089,5265,5155,5173 -ErrorAction SilentlyContinue)
    if ($ports.Count -gt 0) { throw 'Stop KidStyle FE and all BE services before applying this migration.' }
    $sessions = [long](Query "SELECT COUNT(*) FROM information_schema.PROCESSLIST WHERE DB='kidstyle' AND ID<>CONNECTION_ID();")
    if ($sessions -ne 0) { throw 'Other connections to kidstyle remain open; close them before applying.' }
}
$actual = @(Tables)
$columnCount = [int](Query "SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA='kidstyle' AND TABLE_NAME='SanPham' AND COLUMN_NAME='BoSuuTapId';")
$alreadyCore = ($actual.Count -eq 35 -and @(Compare-Object ($keep | Sort-Object) ($actual | Sort-Object)).Count -eq 0)
if ($alreadyCore -and $columnCount -eq 0) {
    Write-Host 'PASS: schema already has the expected 35 tables. Nothing changed.'
    exit 0
}
$expected = @($keep + $retire)
if ($actual.Count -ne 51 -or @(Compare-Object ($expected | Sort-Object) ($actual | Sort-Object)).Count -ne 0 -or $columnCount -ne 1) {
    throw "Schema differs from the exact 51-table baseline (actual $($actual.Count) tables). No change made. Inspect schema manually."
}
$before = @{}
$blocked = @()
foreach ($table in $expected) {
    $before[$table] = CountRows $table
    if ($table -in $retire) {
        Write-Host "Retire candidate: $table rows=$($before[$table])"
        if ($before[$table] -ne 0) { $blocked += $table }
    }
}
$linked = [long](Query 'SELECT COUNT(*) FROM SanPham WHERE BoSuuTapId IS NOT NULL;')
if ($linked -ne 0) { $blocked += 'SanPham.BoSuuTapId' }
$fkRows = @(Query "SELECT TABLE_SCHEMA,TABLE_NAME,CONSTRAINT_NAME,COLUMN_NAME,REFERENCED_TABLE_SCHEMA,REFERENCED_TABLE_NAME FROM information_schema.KEY_COLUMN_USAGE WHERE REFERENCED_TABLE_SCHEMA='kidstyle' AND REFERENCED_TABLE_NAME IS NOT NULL ORDER BY TABLE_SCHEMA,TABLE_NAME,CONSTRAINT_NAME,ORDINAL_POSITION;")
$collectionFks = @()
foreach ($row in $fkRows) {
    $parts = $row -split "\t"
    if ($parts.Count -ne 6) { throw 'Unrecognized foreign-key metadata.' }
    $childSchema,$child,$constraint,$column,$parentSchema,$parent = $parts
    if ($parent -notin $retire) { continue }
    if ($childSchema -ne 'kidstyle') { throw "External schema references retired table: $childSchema.$child -> $parent" }
    if ($child -notin $retire) {
        if ($child -eq 'SanPham' -and $parent -eq 'BoSuuTap' -and $column -eq 'BoSuuTapId' -and $constraint -match '^[a-zA-Z0-9_]+$') {
            $collectionFks += $constraint
        } else { throw "Unexpected retained-table FK: $child.$column -> $parent" }
    } elseif ($child -ne $parent) {
        $childIdx = [array]::IndexOf(@($retire | ForEach-Object { $_.ToLowerInvariant() }), $child.ToLowerInvariant())
        $parentIdx = [array]::IndexOf(@($retire | ForEach-Object { $_.ToLowerInvariant() }), $parent.ToLowerInvariant())
        if ($childIdx -lt 0 -or $parentIdx -lt 0 -or $childIdx -ge $parentIdx) { throw "Unexpected FK order: $child -> $parent" }
    }
}
if ($collectionFks.Count -ne 1) { throw 'Expected exactly one collection FK on SanPham; inspect manually.' }
# Do not remove a table used by any retained view or trigger.
$views = [long](Query "SELECT COUNT(*) FROM information_schema.TABLES WHERE TABLE_SCHEMA='kidstyle' AND TABLE_TYPE='VIEW';")
$triggers = [long](Query "SELECT COUNT(*) FROM information_schema.TRIGGERS WHERE TRIGGER_SCHEMA='kidstyle';")
$routines = [long](Query "SELECT COUNT(*) FROM information_schema.ROUTINES WHERE ROUTINE_SCHEMA='kidstyle';")
$events = [long](Query "SELECT COUNT(*) FROM information_schema.EVENTS WHERE EVENT_SCHEMA='kidstyle';")
if ($views + $triggers + $routines + $events -ne 0) { throw 'Custom views/triggers/routines/events exist; review dependencies before applying.' }
Write-Host "Preflight: 51 tables, $($fkRows.Count) FK column references; product collection links=$linked."
if ($blocked.Count -gt 0) { throw "Retired data exists in: $($blocked -join ', '). No data was deleted." }
if (!$Apply) {
    Write-Host 'READ-ONLY PASS: 16 retired tables empty; migration can reduce to 35 after shutdown and backup. No change made.'
    exit 0
}
AssertQuiescent
if (!(Test-Path -LiteralPath $DumpExe -PathType Leaf)) { throw "Missing mysqldump.exe: $DumpExe" }
$backupDir = Join-Path $env:LOCALAPPDATA 'KidStyle-QA\DatabaseBackups'
New-Item -ItemType Directory -Path $backupDir -Force | Out-Null
$backup = Join-Path $backupDir ('kidstyle-before-core-' + [Guid]::NewGuid().ToString('N') + '.sql')
& $DumpExe '--protocol=TCP' '--host=127.0.0.1' '--port=3306' '--user=root' '--default-character-set=utf8mb4' '--single-transaction' '--quick' '--routines' '--events' '--triggers' '--databases' 'kidstyle' "--result-file=$backup"
if ($LASTEXITCODE -ne 0 -or !(Test-Path -LiteralPath $backup -PathType Leaf)) { throw 'Backup failed; no DDL executed.' }
if ((Get-Item -LiteralPath $backup).Length -le 0 -or -not ((Get-Content -LiteralPath $backup -Tail 12) -match '^-- Dump completed on')) { throw 'Backup is incomplete; no DDL executed.' }
$hash = (Get-FileHash -LiteralPath $backup -Algorithm SHA256).Hash
Write-Host "Backup created: $backup (SHA256 $hash). Keep private."
AssertQuiescent
foreach ($table in $expected) {
    if ((CountRows $table) -ne $before[$table]) { throw "Data changed after preflight: $table. No DDL executed." }
}
if ([long](Query 'SELECT COUNT(*) FROM SanPham WHERE BoSuuTapId IS NOT NULL;') -ne 0) { throw 'Product collection links changed. No DDL executed.' }
# MariaDB DDL auto-commits. Do not continue after failure; backup is retained.
$fk = $collectionFks[0]
$ddl = @("ALTER TABLE SanPham DROP FOREIGN KEY $fk, DROP COLUMN BoSuuTapId;")
$ddl += $retire | ForEach-Object { "DROP TABLE $_;" }
try {
    Query ($ddl -join ' ') | Out-Null
} catch {
    throw "DDL stopped on error. Inspect partial schema and private backup $backup; no automatic restore. $_"
}
$after = @(Tables)
if ($after.Count -ne 35 -or @(Compare-Object ($keep | Sort-Object) ($after | Sort-Object)).Count -ne 0) { throw 'Post-migration table list mismatch; inspect backup.' }
foreach ($table in $keep) {
    $n = CountRows $table
    if ($n -ne $before[$table]) { throw "Post-migration row-count mismatch: $table. Inspect backup." }
    Write-Host "Preserved: $table rows=$n"
}
$remainingColumn = [int](Query "SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA='kidstyle' AND TABLE_NAME='SanPham' AND COLUMN_NAME='BoSuuTapId';")
if ($remainingColumn -ne 0) { throw 'Retired collection column still exists.' }
Write-Host 'PASS: 51 -> 35 tables. All 35 retained table row counts unchanged; no FK checks disabled.'
