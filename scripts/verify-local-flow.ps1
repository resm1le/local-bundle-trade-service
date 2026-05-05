param(
    [string]$BaseUrl = "http://127.0.0.1:18091"
)

$ErrorActionPreference = "Stop"

function Write-StepResult {
    param(
        [string]$Name,
        [bool]$Success,
        [string]$Message
    )

    if ($Success) {
        Write-Host "[PASS] $Name - $Message"
    }
    else {
        Write-Host "[FAIL] $Name - $Message"
    }
}

function New-TradeNo {
    $seed = Get-Date -Format "HHmmss"
    $suffix = Get-Random -Minimum 10 -Maximum 99
    return "23$seed$suffix"
}

function Invoke-JsonPost {
    param(
        [string]$Url,
        [string]$Json
    )

    Invoke-RestMethod -Uri $Url -Method Post -ContentType "application/json" -Body $Json
}

try {
    $health = Invoke-RestMethod -Uri "$BaseUrl/actuator/health" -Method Get
    if ($health.status -ne "UP") {
        throw "健康检查状态不是 UP"
    }
    Write-StepResult -Name "health" -Success $true -Message "服务健康检查通过"
}
catch {
    Write-StepResult -Name "health" -Success $false -Message "$($_.Exception.Message)。请确认应用已按 local 环境启动。"
    exit 1
}

try {
    $previewBody = '{"userId":"xfg01","source":"s01","channel":"c01","goodsId":"9890001"}'
    $preview = Invoke-JsonPost -Url "$BaseUrl/api/v1/deal/index/preview_package_quote" -Json $previewBody
    if ($preview.code -ne "0000") {
        throw ($preview | ConvertTo-Json -Depth 8 -Compress)
    }
    Write-StepResult -Name "price-preview" -Success $true -Message "报价预览成功"
}
catch {
    Write-StepResult -Name "price-preview" -Success $false -Message "$($_.Exception.Message)。请检查初始化数据和 MySQL 连接。"
    exit 1
}

$tradeNo = New-TradeNo
$userId = "u$tradeNo"
$notifyUrl = "$BaseUrl/api/v1/test/team_order_notify"

try {
    $lockBody = @"
{"userId":"$userId","activityId":100123,"goodsId":"9890001","source":"s01","channel":"c01","outTradeNo":"$tradeNo","notifyConfigVO":{"notifyType":"HTTP","notifyUrl":"$notifyUrl"}}
"@
    $lockResponse = Invoke-JsonPost -Url "$BaseUrl/api/v1/deal/trade/lock_team_order" -Json $lockBody
    if ($lockResponse.code -ne "0000") {
        throw ($lockResponse | ConvertTo-Json -Depth 8 -Compress)
    }
    Write-StepResult -Name "lock-order" -Success $true -Message "锁单成功，teamId=$($lockResponse.data.teamId)"
}
catch {
    Write-StepResult -Name "lock-order" -Success $false -Message "$($_.Exception.Message)。请检查 Redis、MySQL 和活动初始化数据。"
    exit 1
}

try {
    $settlementTime = (Get-Date).ToString("yyyy-MM-ddTHH:mm:sszzz")
    $settlementBody = @"
{"userId":"$userId","source":"s01","channel":"c01","outTradeNo":"$tradeNo","outTradeTime":"$settlementTime"}
"@
    $settlementResponse = Invoke-JsonPost -Url "$BaseUrl/api/v1/deal/trade/settle_team_order" -Json $settlementBody
    if ($settlementResponse.code -ne "0000") {
        throw ($settlementResponse | ConvertTo-Json -Depth 8 -Compress)
    }
    Write-StepResult -Name "settlement" -Success $true -Message "结算成功"
}
catch {
    Write-StepResult -Name "settlement" -Success $false -Message "$($_.Exception.Message)。请检查订单状态和 Redis / RabbitMQ 连接。"
    exit 1
}

try {
    $refundBody = @"
{"userId":"$userId","outTradeNo":"$tradeNo","source":"s01","channel":"c01"}
"@
    $refundResponse = Invoke-JsonPost -Url "$BaseUrl/api/v1/deal/trade/refund_team_order" -Json $refundBody
    if ($refundResponse.code -ne "0000") {
        throw ($refundResponse | ConvertTo-Json -Depth 8 -Compress)
    }
    Write-StepResult -Name "refund" -Success $true -Message "退款成功"
}
catch {
    Write-StepResult -Name "refund" -Success $false -Message "$($_.Exception.Message)。请检查退款状态和 MQ 补偿流程。"
    exit 1
}

Write-Host "本地主链路验证完成"

