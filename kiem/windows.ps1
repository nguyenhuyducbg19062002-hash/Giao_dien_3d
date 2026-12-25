# In trạng thái Windows dạng JSON: thanh tác vụ, vùng làm việc, hình nền, tự chạy, thứ tự cửa sổ.
Add-Type -Namespace K -Name W -MemberDefinition @'
[StructLayout(LayoutKind.Sequential)] public struct R { public int l, t, r, b; }
[DllImport("user32.dll", CharSet = CharSet.Unicode)] public static extern System.IntPtr FindWindow(string a, string b);
[DllImport("user32.dll")] public static extern bool IsWindowVisible(System.IntPtr h);
[DllImport("user32.dll")] public static extern System.IntPtr GetWindow(System.IntPtr h, uint c);
[DllImport("user32.dll")] public static extern System.IntPtr GetTopWindow(System.IntPtr h);
[DllImport("user32.dll")] public static extern System.IntPtr GetForegroundWindow();
[DllImport("user32.dll")] public static extern uint GetWindowThreadProcessId(System.IntPtr h, out uint p);
[DllImport("user32.dll", CharSet = CharSet.Unicode)] public static extern int GetClassName(System.IntPtr h, System.Text.StringBuilder s, int n);
[DllImport("user32.dll")] public static extern bool GetWindowRect(System.IntPtr h, out R r);
[DllImport("user32.dll")] public static extern bool SystemParametersInfo(int a, int b, int[] c, int d);
'@
function Lop($h) { $s = New-Object Text.StringBuilder 99; [void][K.W]::GetClassName($h, $s, 99); $s.ToString() }
$vung = New-Object int[] 4
[void][K.W]::SystemParametersInfo(0x30, 0, $vung, 0)
$cua = @()
$h = [K.W]::GetTopWindow([IntPtr]::Zero)
while ($h -ne [IntPtr]::Zero) {
  if ([K.W]::IsWindowVisible($h)) {
    $r = New-Object K.W+R; [void][K.W]::GetWindowRect($h, [ref]$r)
    $p = [uint32]0; [void][K.W]::GetWindowThreadProcessId($h, [ref]$p)
    $cua += @{ lop = (Lop $h); pid = $p; cho = @($r.l, $r.t, $r.r, $r.b) }
  }
  $h = [K.W]::GetWindow($h, 2)
}
$man = Get-ItemProperty 'HKCU:\Control Panel\Desktop'
@{
  thanhTacVu = [K.W]::IsWindowVisible([K.W]::FindWindow('Shell_TrayWnd', [NullString]::Value))
  vungLamViec = $vung
  hinhNen = $man.WallPaper; kieu = $man.WallpaperStyle
  tuChay = (Get-ItemProperty 'HKCU:\Software\Microsoft\Windows\CurrentVersion\Run').NhipNgay
  truocMat = Lop ([K.W]::GetForegroundWindow())
  cuaSo = $cua
} | ConvertTo-Json -Depth 4 -Compress
