$ErrorActionPreference = "Stop"

$projectRoot = Split-Path -Parent $PSScriptRoot
Set-Location $projectRoot

& ".\scripts\build.ps1"
java -cp out com.equifax.simulation.Main

