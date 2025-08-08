$ErrorActionPreference = 'Stop'

$lib = Join-Path $PSScriptRoot 'lib-sqlite-jdbc.jar'
if (-not (Test-Path $lib)) {
  throw "No se encontró lib-sqlite-jdbc.jar."
}

$slf4jApi = Join-Path $PSScriptRoot 'slf4j-api.jar'
$slf4jSimple = Join-Path $PSScriptRoot 'slf4j-simple.jar'
if (-not (Test-Path $slf4jApi)) { throw "Falta slf4j-api.jar (descárgalo en el directorio del proyecto)." }
if (-not (Test-Path $slf4jSimple)) { throw "Falta slf4j-simple.jar (descárgalo en el directorio del proyecto)." }

java -cp ".;`"$lib`";`"$slf4jApi`";`"$slf4jSimple`";out" Main

