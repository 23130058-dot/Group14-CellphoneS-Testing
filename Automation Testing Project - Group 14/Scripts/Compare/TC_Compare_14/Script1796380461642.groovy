import com.cellphones.compare.CompareHelper as H
import com.cellphones.compare.CompareDataInput as D
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI

// Compare-14 - Thông tin trong ô sản phẩm: hình ảnh, tên, giá, liên kết [Xem chi tiết]
H.openPage(D.A_COMPARE_URL)
H.check(H.waitText(D.A_NAME, 10), "Hiển thị tên sản phẩm A")

String text = H.pageText()
H.check(H.imageNear(D.A_NAME) > 0, "Ô sản phẩm có hình ảnh")
// giá dạng 1.234.000đ (dấu chấm ngăn cách hàng nghìn + đơn vị đ)
H.check(text ==~ /(?s).*\d{1,3}(\.\d{3})+\s*đ.*/, "Có giá bán dạng 1.234.000đ")
H.check(H.linkByText("Xem chi tiết") != null, "Có liên kết [Xem chi tiết]")
