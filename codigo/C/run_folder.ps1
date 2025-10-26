# Caminho base da pasta dados
$basePath = "..\..\dados"

# Caminho do executável
$exePath = ".\busca_binaria.exe"

# Parâmetro opcional de debug
$debugFlag = "--debug"  # ou "" se não quiser debug

# Pergunta qual pasta nXXXXX você quer processar
$folderNumber = Read-Host "Digite o número da pasta nXXXXX (ex: 010000, 050000, 100000)"
$targetFolder = Join-Path $basePath "n$folderNumber"

# Verifica se a pasta existe
if (!(Test-Path $targetFolder)) {
    Write-Host "Pasta não encontrada: $targetFolder"
    exit
}

# Processa todos os CSVs dentro da pasta escolhida
Get-ChildItem -Path $targetFolder -Filter "*.csv" | ForEach-Object {
    $csv = $_.FullName
    Write-Host "Rodando: $csv"
    & $exePath $csv $debugFlag
}

Write-Host "Todos os CSVs da pasta n$folderNumber foram processados."
