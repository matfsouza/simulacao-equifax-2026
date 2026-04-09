$ErrorActionPreference = "Stop"

$projectRoot = Split-Path -Parent $PSScriptRoot
Set-Location $projectRoot

New-Item -ItemType Directory -Force out | Out-Null
$files = Get-ChildItem -Recurse -Path .\src -Filter *.java | Select-Object -ExpandProperty FullName

if (-not $files) {
    throw "Nenhum arquivo .java encontrado em src."
}

javac -encoding UTF-8 -d out $files
Write-Host "Build concluido com sucesso em .\\out"

