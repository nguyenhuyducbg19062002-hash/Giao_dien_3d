# Vòng lặp giữ phiên cho terminal của Nhịp Ngày. Java nạp tệp này vào PowerShell qua stdin (xem PhienPowerShell).
# Lệnh của người dùng chạy trong một runspace riêng nên cd, biến, hàm còn nguyên và dừng được giữa chừng.
$ErrorActionPreference = 'Stop'
$ProgressPreference = 'SilentlyContinue'
$utf8 = New-Object Text.UTF8Encoding $false
[Console]::InputEncoding = $utf8
[Console]::OutputEncoding = $utf8
try { $Host.UI.RawUI.BufferSize = New-Object Management.Automation.Host.Size __RONG__, 3000 } catch { }

$ma = '__MA__'
$dung = [Threading.EventWaitHandle]::OpenExisting('__SU_KIEN__')
# app bị tắt đột ngột thì phiên cũng tự dừng
$app = [Diagnostics.Process]::GetProcessById(__APP__)
$appTat = New-Object Threading.ManualResetEvent $false
$appTat.SafeWaitHandle = New-Object Microsoft.Win32.SafeHandles.SafeWaitHandle $app.Handle, $false

$phien = [runspacefactory]::CreateRunspace($Host)
$phien.Open()

function Giai($s) { $utf8.GetString([Convert]::FromBase64String($s)) }

# Dấu hết lệnh đi trên cả hai đường ra để Java biết đã đọc hết chữ của lệnh
function Bao($so) {
    $noi = [Convert]::ToBase64String($utf8.GetBytes($phien.SessionStateProxy.Path.CurrentLocation.Path))
    $dau = [char]1 + $ma + ' ' + $so + ' ' + $noi + [char]1
    [Console]::Error.Write($dau); [Console]::Error.Flush()
    [Console]::Out.Write($dau); [Console]::Out.Flush()
}

$dat = [powershell]::Create()
$dat.Runspace = $phien
[void]$dat.AddScript('param($noi) $global:ProgressPreference = "SilentlyContinue"; $global:OutputEncoding = New-Object Text.UTF8Encoding $false; Set-Location -LiteralPath $noi
# Read-Host gốc viết câu hỏi ra cửa sổ dòng lệnh đang ẩn, người dùng không thấy
function global:Read-Host([Parameter(Position = 0, ValueFromRemainingArguments)][string]$Prompt, [switch]$AsSecureString) {
    if ($Prompt) { [Console]::Out.Write("$($Prompt): "); [Console]::Out.Flush() }
    $chu = [Console]::In.ReadLine()
    [Console]::Out.WriteLine()
    if ($AsSecureString) { ConvertTo-SecureString $chu -AsPlainText -Force } else { $chu }
}').AddArgument((Giai '__THU_MUC__'))
try { [void]$dat.Invoke() } catch { }
$dat.Dispose()
Bao 0

while ($null -ne ($dong = [Console]::In.ReadLine())) {
    # chữ người dùng gõ trả lời mà chương trình không đọc thì còn lại ở đây: bỏ qua, không coi là lệnh
    if (-not $dong.StartsWith($ma + ' ')) { continue }
    [void]$dung.Reset()
    $phien.SessionStateProxy.SetVariable('global:LASTEXITCODE', $null)
    $phien.SessionStateProxy.SetVariable('global:NhipNgayOn', $true)
    $chay = [powershell]::Create()
    $chay.Runspace = $phien
    [void]$chay.AddScript((Giai $dong.Substring($ma.Length + 1)) + "`n`$global:NhipNgayOn = `$?", $false)
    $ra = New-Object Management.Automation.Runspaces.Command 'Out-Default'
    $ra.MergeUnclaimedPreviousCommandResults = 'Error, Output'
    [void]$chay.Commands.AddCommand($ra)
    $hong = $false
    $viec = $chay.BeginInvoke()
    $tinHieu = [Threading.WaitHandle]::WaitAny([Threading.WaitHandle[]]@($viec.AsyncWaitHandle, $dung, $appTat))
    if ($tinHieu -ne 0) { $chay.Stop() }
    try { [void]$chay.EndInvoke($viec) }
    catch {
        $hong = $true
        if ($tinHieu -eq 0) {
            $loi = $_.Exception
            while ($loi.InnerException -and -not ($loi -is [Management.Automation.RuntimeException])) { $loi = $loi.InnerException }
            if ($loi.InnerException -is [Management.Automation.RuntimeException]) { $loi = $loi.InnerException }
            $chu = "$($loi.ErrorRecord | Out-String)".Trim()
            if (-not $chu) { $chu = $loi.Message }
            [Console]::Error.WriteLine($chu)
        }
    }
    if ($tinHieu -eq 2) { exit }
    $so = $phien.SessionStateProxy.GetVariable('LASTEXITCODE')
    if ($tinHieu -eq 1) { $so = 130 }
    elseif ($null -eq $so -or ($so -eq 0 -and $hong)) { $so = [int]($hong -or -not $phien.SessionStateProxy.GetVariable('NhipNgayOn')) }
    $chay.Dispose()
    Bao $so
}
