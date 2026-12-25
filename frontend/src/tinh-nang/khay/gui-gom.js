/** Kéo thanh trượt: mỗi lúc chỉ gửi một lệnh, xong thì gửi giá trị mới nhất. Lỗi của lệnh cuối được ném ra. */
export function guiGom(ham) {
  let dangGui = false
  let coMoi = false
  let moi
  return async (giaTri) => {
    moi = giaTri
    coMoi = true
    if (dangGui) return
    dangGui = true
    let loi = null
    while (coMoi) {
      coMoi = false
      loi = null
      try {
        await ham(moi)
      } catch (e) {
        loi = e
      }
    }
    dangGui = false
    if (loi) throw loi
  }
}
