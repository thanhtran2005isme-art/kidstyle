# Generate only a dedicated synthetic banner asset for local Katalon TS12.
$ErrorActionPreference = 'Stop'
$root = Split-Path (Split-Path $PSScriptRoot -Parent) -Parent
$folder = Join-Path $root 'kaito-kid-react\public\images\qa'
if (!(Test-Path (Join-Path $root 'kaito-kid-react\package.json'))) { throw 'KidStyle repository required.' }
New-Item -ItemType Directory -Path $folder -Force | Out-Null
$path = Join-Path $folder 'banner-ts12.png'
if (Test-Path -LiteralPath $path) { Write-Host 'Dedicated QA PNG already exists.'; return }
Add-Type -AssemblyName System.Drawing
$bitmap = New-Object Drawing.Bitmap 640,240
$graphics = [Drawing.Graphics]::FromImage($bitmap)
$font = New-Object Drawing.Font('Arial',28)
try {
    $graphics.Clear([Drawing.Color]::LightSteelBlue)
    $graphics.DrawString('KidStyle QA Banner',$font,[Drawing.Brushes]::Navy,40,80)
    $bitmap.Save($path,[Drawing.Imaging.ImageFormat]::Png)
} finally {
    $font.Dispose(); $graphics.Dispose(); $bitmap.Dispose()
}
Write-Host 'Created dedicated local QA PNG.'
