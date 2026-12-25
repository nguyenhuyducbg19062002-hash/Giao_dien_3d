# Bấm phím tắt thật rồi xem Windows mở gì. Tham số: "ten=ma,ma,..." (mã phím ảo thập phân). In JSON.
# Từ chối chạy khi có người vừa dùng máy, để không cướp bàn phím.
param([string]$Bai, [int]$Nghi = 45)
Add-Type -Namespace P -Name W -MemberDefinition @'
[StructLayout(LayoutKind.Sequential)] public struct L { public uint co; public uint luc; }
[StructLayout(LayoutKind.Sequential)] public struct R { public int l, t, r, b; }
[DllImport("user32.dll")] public static extern bool GetLastInputInfo(ref L l);
[DllImport("kernel32.dll")] public static extern uint GetTickCount();
[DllImport("user32.dll")] public static extern void keybd_event(byte v, byte s, uint f, System.IntPtr e);
[DllImport("user32.dll")] public static extern System.IntPtr GetForegroundWindow();
[DllImport("user32.dll")] public static extern bool GetWindowRect(System.IntPtr h, out R r);
[DllImport("user32.dll")] public static extern uint GetWindowThreadProcessId(System.IntPtr h, out uint p);
[DllImport("user32.dll")] public static extern bool PostMessage(System.IntPtr h, uint m, System.IntPtr w, System.IntPtr l);
[DllImport("user32.dll", CharSet = CharSet.Unicode)] public static extern int GetClassName(System.IntPtr h, System.Text.StringBuilder s, int n);
[DllImport("user32.dll", CharSet = CharSet.Unicode)] public static extern int GetWindowText(System.IntPtr h, System.Text.StringBuilder s, int n);
'@
function Xem([IntPtr]$h = [P.W]::GetForegroundWindow()) {
  $c = New-Object Text.StringBuilder 200; [void][P.W]::GetClassName($h, $c, 200)
  $t = New-Object Text.StringBuilder 200; [void][P.W]::GetWindowText($h, $t, 200)
  $r = New-Object P.W+R; [void][P.W]::GetWindowRect($h, [ref]$r)
  $p = [uint32]0; [void][P.W]::GetWindowThreadProcessId($h, [ref]$p)
  $n = (Get-Process -Id $p -ErrorAction SilentlyContinue).ProcessName
  @{ tay = [long]$h; lop = "$c"; ten = "$t"; tienTrinh = $n; pid = $p; cho = @($r.l, $r.t, $r.r, $r.b) }
}
function Bam([int[]]$ma) {
  foreach ($m in $ma) { [P.W]::keybd_event($m, 0, $(if ($m -in 91, 37, 38, 39, 40, 46) { 1 } else { 0 }), [IntPtr]::Zero); Start-Sleep -Milliseconds 40 }
  [array]::Reverse($ma)
  foreach ($m in $ma) { [P.W]::keybd_event($m, 0, $(if ($m -in 91, 37, 38, 39, 40, 46) { 3 } else { 2 }), [IntPtr]::Zero); Start-Sleep -Milliseconds 40 }
}
$l = New-Object P.W+L; $l.co = 8; [void][P.W]::GetLastInputInfo([ref]$l)
$giay = ([P.W]::GetTickCount() - $l.luc) / 1000
if ($Nghi -gt 0 -and $giay -lt $Nghi) { '{"ban":' + [int]$giay + '}'; exit }
$truoc = Xem
if ($Bai) { Bam ($Bai.Split(',') | ForEach-Object { [int]$_ }) }
Start-Sleep -Milliseconds 1500
# goc: cửa sổ lúc đầu, vì sau khi chia thì bảng gợi ý của Windows nhảy lên trước
@{ truoc = $truoc; sau = (Xem); goc = (Xem ([IntPtr]$truoc.tay)) } | ConvertTo-Json -Depth 4 -Compress
