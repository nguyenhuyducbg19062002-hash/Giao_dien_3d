/* Nút bấm một chạm: { ten, lenh }. cauHinh.terminal.nut = null là dùng bộ này; chỉ gồm lệnh xem, không đổi gì trên máy. */
export const NUT_MAC_DINH = [
  { ten: 'Mở dự án', lenh: 'cd D:\\IT\\NhipNgay\\app' },
  { ten: 'Thay đổi code', lenh: 'git status' },
  {
    ten: 'Dung lượng ổ đĩa',
    lenh: "Get-PSDrive -PSProvider FileSystem | Where-Object Used | Sort-Object Root -Unique | Where-Object { $_.Name.Length -eq 1 } | Format-Table @{n='Ổ đĩa';e={$_.Name + ':'}}, @{n='Còn trống (GB)';e={[math]::Round($_.Free/1GB)}}, @{n='Đã dùng (GB)';e={[math]::Round($_.Used/1GB)}} -AutoSize",
  },
  {
    ten: 'Địa chỉ mạng',
    lenh: "Get-NetIPAddress -AddressFamily IPv4 | Where-Object PrefixOrigin -in Dhcp, Manual | Format-Table @{n='Mạng';e={$_.InterfaceAlias}}, @{n='Địa chỉ';e={$_.IPAddress}} -AutoSize",
  },
  { ten: 'Phần mềm có bản mới', lenh: 'winget upgrade' },
  { ten: 'Dọn màn hình', lenh: 'cls' },
]

export const doiCho = (ds, i, buoc) => {
  const j = i + buoc
  if (j < 0 || j >= ds.length) return ds
  const ra = [...ds]
  ;[ra[i], ra[j]] = [ra[j], ra[i]]
  return ra
}

/** Bỏ dòng trống, thiếu tên thì lấy lệnh làm tên. */
export const donNut = (ds) =>
  ds
    .map((n) => ({ ten: n.ten.trim(), lenh: n.lenh.trim() }))
    .filter((n) => n.lenh)
    .map((n) => ({ ...n, ten: n.ten || n.lenh.slice(0, 24) }))
