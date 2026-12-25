const TOI_DA = 3

/** Thêm các thẻ mới vào đầu, bỏ thẻ đã từng hiện (Java gửi kèm thẻ của 9 giây gần nhất), giữ tối đa 3. */
export function xepThe(dangHien, daHien, moiNhan) {
  const them = moiNhan.filter((t) => !daHien.has(t.id))
  them.forEach((t) => daHien.add(t.id))
  return [...them.reverse(), ...dangHien].slice(0, TOI_DA)
}
