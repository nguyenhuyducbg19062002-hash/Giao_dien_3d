# Bản độc lập của CheDo.veWindows(): đọc trạng thái gốc mà Nhịp Ngày đã ghi, rồi trả lại.
$tep = Join-Path $env:APPDATA 'NhipNgay\tra-lai-windows.json'
if ($env:NHIPNGAY_TRA_LAI) { $tep = $env:NHIPNGAY_TRA_LAI }
$goc = if (Test-Path $tep) { Get-Content $tep -Raw -Encoding UTF8 | ConvertFrom-Json } else { $null }

Add-Type -Namespace NhipNgay -Name Win -MemberDefinition @'
[StructLayout(LayoutKind.Sequential)] public struct Vung { public int l, t, r, b; }
[StructLayout(LayoutKind.Sequential)] public struct Thanh { public int co; public System.IntPtr h; public int tin; public int mep; public Vung v; public System.IntPtr so; }
[DllImport("shell32.dll")] public static extern System.IntPtr SHAppBarMessage(int lenh, ref Thanh t);
[DllImport("user32.dll", CharSet = CharSet.Unicode)] public static extern System.IntPtr FindWindow(string lop, string ten);
[DllImport("user32.dll", CharSet = CharSet.Unicode)] public static extern System.IntPtr FindWindowEx(System.IntPtr cha, System.IntPtr sau, string lop, string ten);
[DllImport("user32.dll")] public static extern bool ShowWindow(System.IntPtr h, int cach);
[DllImport("user32.dll", CharSet = CharSet.Unicode)] public static extern bool SystemParametersInfo(int viec, int so, string chu, int co);
'@

$chinh = [NhipNgay.Win]::FindWindow('Shell_TrayWnd', [NullString]::Value)
if ($null -ne $goc -and $null -ne $goc.thanhTacVu) {
  $t = New-Object NhipNgay.Win+Thanh
  $t.co = [Runtime.InteropServices.Marshal]::SizeOf($t)
  $t.h = $chinh
  $t.so = [IntPtr][int]$goc.thanhTacVu
  [void][NhipNgay.Win]::SHAppBarMessage(10, [ref]$t)
}
[void][NhipNgay.Win]::ShowWindow($chinh, 8)
$phu = [IntPtr]::Zero
while (($phu = [NhipNgay.Win]::FindWindowEx([IntPtr]::Zero, $phu, 'Shell_SecondaryTrayWnd', [NullString]::Value)) -ne [IntPtr]::Zero) {
  [void][NhipNgay.Win]::ShowWindow($phu, 8)
}

if ($null -ne $goc -and $null -ne $goc.hinhNen) {
  Set-ItemProperty 'HKCU:\Control Panel\Desktop' WallpaperStyle $goc.hinhNen.kieu
  Set-ItemProperty 'HKCU:\Control Panel\Desktop' TileWallpaper $goc.hinhNen.lat
  [void][NhipNgay.Win]::SystemParametersInfo(20, 0, $goc.hinhNen.tep, 3)
}
if ($null -ne $goc) { [IO.File]::WriteAllText($tep, '{"thanhTacVu":null,"hinhNen":null}') }
Write-Host 'Đã trả lại thanh tác vụ và hình nền của Windows.'
