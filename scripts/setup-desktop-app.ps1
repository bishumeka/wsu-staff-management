$ErrorActionPreference = "Stop"
$projectDir = $PSScriptRoot
$iconPath = Join-Path $projectDir "src\main\resources\images\wsu-hr.ico"
$batPath = Join-Path $projectDir "run-app.bat"
$desktopDir = [Environment]::GetFolderPath("Desktop")
$shortcutPath = Join-Path $desktopDir "WSU HR System.lnk"

# 1. Generate a 64x64 WSU HR icon (.ico) using built-in Windows .NET Drawing
Add-Type -AssemblyName System.Drawing
$bmp = New-Object System.Drawing.Bitmap(64, 64)
$g = [System.Drawing.Graphics]::FromImage($bmp)
$g.SmoothingMode = [System.Drawing.Drawing2D.SmoothingMode]::AntiAlias

$bgBrush = New-Object System.Drawing.SolidBrush([System.Drawing.Color]::FromArgb(22, 50, 79))
$accentBrush = New-Object System.Drawing.SolidBrush([System.Drawing.Color]::FromArgb(37, 99, 235))
$textBrush = New-Object System.Drawing.SolidBrush([System.Drawing.Color]::White)
$subBrush = New-Object System.Drawing.SolidBrush([System.Drawing.Color]::FromArgb(147, 197, 253))

$g.FillRectangle($bgBrush, 2, 2, 60, 60)
$g.FillRectangle($accentBrush, 2, 52, 60, 10)

$fontMain = New-Object System.Drawing.Font("Segoe UI", 18, [System.Drawing.FontStyle]::Bold)
$fontSub = New-Object System.Drawing.Font("Segoe UI", 8, [System.Drawing.FontStyle]::Bold)
$g.DrawString("HR", $fontMain, $textBrush, 11, 16)
$g.DrawString("WSU", $fontSub, $subBrush, 17, 5)
$g.Dispose()

$ms = New-Object System.IO.MemoryStream
$bmp.Save($ms, [System.Drawing.Imaging.ImageFormat]::Png)
$pngBytes = $ms.ToArray()
$ms.Dispose()
$bmp.Dispose()

# Wrap PNG inside a standard single-image ICO container
$icoHeader = [byte[]](0,0, 1,0, 1,0, 64,64, 0,0, 1,0, 32,0)
$sizeBytes = [BitConverter]::GetBytes([uint32]$pngBytes.Length)
$offsetBytes = [byte[]](22,0,0,0)
[System.IO.File]::WriteAllBytes($iconPath, ($icoHeader + $sizeBytes + $offsetBytes + $pngBytes))

# 2. Create run-app.bat in the project folder (for easy instructor execution)
$batContent = @"
@echo off
cd /d "%~dp0"
if not exist "target\wsu-staff-management-1.0.0.jar" (
    call mvn clean package
)
start "" javaw --module-path "target\lib" --add-modules javafx.controls,javafx.fxml -cp "target\wsu-staff-management-1.0.0.jar;target\lib\*" edu.wsu.hr.app.Launcher
"@
Set-Content -Path $batPath -Value $batContent -Encoding ASCII

# 3. Create the clickable Desktop shortcut with the custom icon
$javawPath = (Get-Command javaw.exe).Source
$wsh = New-Object -ComObject WScript.Shell
$shortcut = $wsh.CreateShortcut($shortcutPath)
$shortcut.TargetPath = $javawPath
$shortcut.Arguments = '--module-path "target\lib" --add-modules javafx.controls,javafx.fxml -cp "target\wsu-staff-management-1.0.0.jar;target\lib\*" edu.wsu.hr.app.Launcher'
$shortcut.WorkingDirectory = $projectDir
$shortcut.IconLocation = "$iconPath,0"
$shortcut.Description = "WSU Staff Management (HR) System"
$shortcut.Save()

Write-Host "Created icon at: $iconPath" -ForegroundColor Green
Write-Host "Created batch launcher at: $batPath" -ForegroundColor Green
Write-Host "Created Desktop shortcut at: $shortcutPath" -ForegroundColor Green