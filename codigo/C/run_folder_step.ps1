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

# Lista todos os CSVs dentro da pasta escolhida
$csvFiles = Get-ChildItem -Path $targetFolder -Filter "*.csv"

if ($csvFiles.Count -eq 0) {
    Write-Host "Nenhum CSV encontrado na pasta n$folderNumber."
    exit
}

# Executa cada CSV um por um, aguardando confirmação
foreach ($csv in $csvFiles) {
    Write-Host "Próximo arquivo: $($csv.Name)"
    $response = Read-Host "Deseja executar este arquivo? (s/n)"
    if ($response -eq "s") {
        & $exePath $csv.FullName $debugFlag
        Write-Host "`nArquivo processado.`n"
    } else {
        Write-Host "Arquivo ignorado.`n"
    }
}

Write-Host "Todos os arquivos da pasta n$folderNumber foram processados."
