param(
    [string]$ToolsPath = "C:\Users\Linar\AndroidStudioProjects\VoiceTouch\datasets\functiongemma\functiongemma_tools.json",
    [string]$DatasetPath = "C:\Users\Linar\AndroidStudioProjects\VoiceTouch\datasets\functiongemma\functiongemma_dataset_1000_canonical.csv"
)

$ErrorActionPreference = "Stop"

$tools = Get-Content -Path $ToolsPath -Raw | ConvertFrom-Json
$toolMap = @{}
foreach ($entry in $tools) {
    $fn = $entry.function
    $required = @()
    if ($fn.parameters.required) {
        $required = @($fn.parameters.required)
    }
    $toolMap[$fn.name] = @{
        required = $required
    }
}

$rows = Import-Csv -Path $DatasetPath
$errors = New-Object System.Collections.Generic.List[string]
$index = 1

foreach ($row in $rows) {
    if (-not $toolMap.ContainsKey($row.tool_name)) {
        $errors.Add("row=$index unknown_tool=$($row.tool_name)")
        $index++
        continue
    }

    $argsMap = @{}
    if ($row.arguments_json -and $row.arguments_json.Trim() -ne "") {
        $argsObj = $row.arguments_json | ConvertFrom-Json
        foreach ($prop in $argsObj.PSObject.Properties) {
            $argsMap[$prop.Name] = $prop.Value
        }
    }

    foreach ($requiredName in $toolMap[$row.tool_name].required) {
        if (-not $argsMap.ContainsKey($requiredName)) {
            $errors.Add("row=$index missing_required=$requiredName tool=$($row.tool_name)")
        }
    }

    $expected = $row.expected_call
    if ($expected -notmatch "^<start_function_call>call:[a-z0-9_]+\{.*\}<end_function_call>$") {
        $errors.Add("row=$index invalid_expected_call_format")
    }

    $index++
}

if ($errors.Count -gt 0) {
    Write-Output "Validation FAILED. errors=$($errors.Count)"
    $errors | Select-Object -First 50 | ForEach-Object { Write-Output $_ }
    exit 1
}

Write-Output "Validation OK. rows=$($rows.Count)"
