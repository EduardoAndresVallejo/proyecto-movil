$ErrorActionPreference = 'Stop'

$lib = Join-Path $PSScriptRoot 'lib-sqlite-jdbc.jar'
if (-not (Test-Path $lib)) {
  throw "No se encontró lib-sqlite-jdbc.jar."
}

if (-not (Test-Path (Join-Path $PSScriptRoot 'out'))) {
  New-Item -ItemType Directory (Join-Path $PSScriptRoot 'out') | Out-Null
}

javac -cp ".;`"$lib`"" -d .\out .\src\*.java
Write-Host "Compilación completa."

