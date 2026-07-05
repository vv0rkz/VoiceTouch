param(
    [string]$InputPath = "C:\Users\Linar\AndroidStudioProjects\VoiceTouch\datasets\functiongemma\functiongemma_dataset_1000_canonical.csv",
    [string]$OutputDir = "C:\Users\Linar\AndroidStudioProjects\VoiceTouch\datasets\functiongemma\splits",
    [int]$Seed = 42
)

$ErrorActionPreference = "Stop"

if (-not (Test-Path $OutputDir)) {
    New-Item -ItemType Directory -Path $OutputDir | Out-Null
}

$rows = Import-Csv -Path $InputPath
$rand = [System.Random]::new($Seed)
$shuffled = $rows | Sort-Object { $rand.Next() }

$total = $shuffled.Count
$trainCount = [math]::Floor($total * 0.8)
$valCount = [math]::Floor($total * 0.1)
$testCount = $total - $trainCount - $valCount

$train = $shuffled[0..($trainCount - 1)]
$val = $shuffled[$trainCount..($trainCount + $valCount - 1)]
$test = $shuffled[($trainCount + $valCount)..($total - 1)]

$train | Export-Csv -Path (Join-Path $OutputDir "train.csv") -NoTypeInformation -Encoding UTF8
$val | Export-Csv -Path (Join-Path $OutputDir "val.csv") -NoTypeInformation -Encoding UTF8
$test | Export-Csv -Path (Join-Path $OutputDir "test.csv") -NoTypeInformation -Encoding UTF8

Write-Output "Split completed. train=$($train.Count) val=$($val.Count) test=$($test.Count)"
