# Downloads the runtime JARs SmartWaste needs into web/WEB-INF/lib.
# Run from the project root:  powershell -ExecutionPolicy Bypass -File .\download-libs.ps1

$ErrorActionPreference = 'Stop'
$libDir = Join-Path $PSScriptRoot 'web\WEB-INF\lib'
New-Item -ItemType Directory -Force -Path $libDir | Out-Null

$jars = @{
    'jakarta.servlet.jsp.jstl-api-3.0.0.jar' =
        'https://repo1.maven.org/maven2/jakarta/servlet/jsp/jstl/jakarta.servlet.jsp.jstl-api/3.0.0/jakarta.servlet.jsp.jstl-api-3.0.0.jar'
    'jakarta.servlet.jsp.jstl-3.0.1.jar' =
        'https://repo1.maven.org/maven2/org/glassfish/web/jakarta.servlet.jsp.jstl/3.0.1/jakarta.servlet.jsp.jstl-3.0.1.jar'
    'mysql-connector-j-8.4.0.jar' =
        'https://repo1.maven.org/maven2/com/mysql/mysql-connector-j/8.4.0/mysql-connector-j-8.4.0.jar'
}

foreach ($name in $jars.Keys) {
    $dest = Join-Path $libDir $name
    if (Test-Path $dest) {
        Write-Host "Already present: $name"
        continue
    }
    Write-Host "Downloading $name ..."
    Invoke-WebRequest -Uri $jars[$name] -OutFile $dest
}

Write-Host ""
Write-Host "Done. JARs in: $libDir"
Get-ChildItem $libDir | Select-Object Name, Length
