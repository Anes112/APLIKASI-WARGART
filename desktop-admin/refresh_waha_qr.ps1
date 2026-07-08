$apiKey = $env:WAHA_API_KEY
$baseUrl = $env:WAHA_BASE_URL

if ([string]::IsNullOrWhiteSpace($apiKey) -or [string]::IsNullOrWhiteSpace($baseUrl)) {
    throw "Set WAHA_API_KEY and WAHA_BASE_URL before running this script."
}

$headers = @{
    "X-Api-Key" = $apiKey
}
$sessionName = "default"
$outFile = Join-Path $PSScriptRoot "waha_qr_new_account.png"

try {
    Invoke-WebRequest -Uri "$baseUrl/api/sessions/$sessionName" -Method DELETE -Headers $headers -UseBasicParsing -TimeoutSec 20 | Out-Null
} catch {
}

Invoke-WebRequest -Uri "$baseUrl/api/sessions" -Method POST -Headers $headers -ContentType "application/json" -Body "{""name"":""$sessionName""}" -UseBasicParsing -TimeoutSec 20 | Out-Null
Invoke-WebRequest -Uri "$baseUrl/api/sessions/start" -Method POST -Headers $headers -ContentType "application/json" -Body "{""name"":""$sessionName""}" -UseBasicParsing -TimeoutSec 20 | Out-Null

$status = ""
for ($i = 0; $i -lt 18; $i++) {
    $response = Invoke-WebRequest -Uri "$baseUrl/api/sessions/$sessionName" -Headers $headers -UseBasicParsing -TimeoutSec 20
    $payload = $response.Content | ConvertFrom-Json
    $status = $payload.status
    if ($status -eq "SCAN_QR_CODE") {
        break
    }
    Start-Sleep -Seconds 5
}

if ($status -ne "SCAN_QR_CODE") {
    throw "WAHA session belum masuk status SCAN_QR_CODE. Status terakhir: $status"
}

Invoke-WebRequest -Uri "$baseUrl/api/$sessionName/auth/qr" -Headers $headers -OutFile $outFile -UseBasicParsing -TimeoutSec 30
Write-Host "QR updated:" $outFile
