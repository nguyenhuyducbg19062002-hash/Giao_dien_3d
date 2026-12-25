const phut = (s) => {
  const [g, p] = s.split(':').map(Number)
  return g * 60 + p
}
const lapLai = (n, chu) => Array(n).fill(chu)
const MAU = [
  ['07:00', '07:30', 'meal', 'Ăn sáng'],
  [
    '08:30',
    '11:30',
    'work',
    'Làm việc tập trung',
    { viec: ['Xong việc khó nhất trước', 'Trả lời tin nhắn'] },
  ],
  ['12:00', '12:45', 'meal', 'Ăn trưa'],
  ['15:30', '17:00', 'study', 'Học tiếng Anh', { viec: ['Nghe 20 phút', 'Ôn 30 từ mới'] }],
  [
    '17:30',
    '18:45',
    'gym',
    'Tập thân trên',
    {
      baiTap: [
        { ten: 'Khởi động vai', nghi: 30, hiep: lapLai(2, '60 giây') },
        { ten: 'Đẩy ngực tạ đơn', nghi: 90, hiep: lapLai(4, '10 × 14 kg') },
        { ten: 'Kéo xô', nghi: 90, hiep: lapLai(4, '12 × 30 kg') },
        { ten: 'Plank', nghi: 45, hiep: lapLai(3, '45 giây') },
      ],
    },
  ],
  ['19:15', '20:00', 'meal', 'Ăn tối'],
  ['21:00', '21:45', 'me', 'Đọc sách'],
]

/** Một ngày mẫu để dùng thử, không lặp lại. */
export const lichMau = (ngay, maMoi) =>
  MAU.map(([bd, kt, loai, ten, them]) => ({
    id: maMoi(),
    ngay,
    bd: phut(bd),
    kt: phut(kt),
    loai,
    ten,
    ghiChu: '',
    viec: [],
    baiTap: [],
    lap: 'khong',
    boQua: [],
    xong: {},
    ...them,
  }))
