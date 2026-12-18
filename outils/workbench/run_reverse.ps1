# II-4) Lance MySQL Workbench en mode script pour faire le reverse engineering d'une base
# et exporter son diagramme EER (PNG, PDF) et le modèle (.mwb).
# MySQL Workbench doit être FERMÉ (une seule instance autorisée).
#
# Exemples :
#   .\run_reverse.ps1 -Schemas dvdshop -Nom II-4_workbench_dvdshop
#   .\run_reverse.ps1 -Schemas "client,boutique,stock" -Nom I_workbench_modele_existant
param(
    [Parameter(Mandatory = $true)] [string] $Schemas,
    [Parameter(Mandatory = $true)] [string] $Nom,
    [string] $Workbench = "C:\Program Files\MySQL\MySQL Workbench 8.0\MySQLWorkbench.exe"
)

if (Get-Process MySQLWorkbench -ErrorAction SilentlyContinue) {
    throw "MySQL Workbench est ouvert : fermez-le avant de lancer ce script."
}

$sortie = Join-Path $PSScriptRoot "..\..\docs\workbench"
New-Item -ItemType Directory -Force $sortie | Out-Null
$sortie = (Resolve-Path $sortie).Path
$base = Join-Path $sortie $Nom
Remove-Item "$base.*" -ErrorAction SilentlyContinue

$env:WB_RE_SCHEMAS = $Schemas
$env:WB_RE_OUT = $base
$script = Join-Path $PSScriptRoot "reverse_engineer_wb.py"

$p = Start-Process -FilePath $Workbench -ArgumentList "--run-script", "`"$script`"", "--quit-when-done" -PassThru
if (-not $p.WaitForExit(180000)) {
    Write-Warning "Workbench ne s'est pas fermé seul après 3 minutes (dialogue ouvert ?)."
}
Get-Content "$base.log"
