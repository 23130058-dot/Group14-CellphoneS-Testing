import com.cellphones.compare.CompareHelper as H
import com.cellphones.compare.CompareDataInput as D
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI

// Compare-20 - Xóa hết sản phẩm, trang trở về trạng thái ban đầu
H.openPage(D.A_COMPARE_URL)
H.check(H.waitText(D.A_NAME, 10), "Trang So sánh có sản phẩm A")

def removeBtn = H.removeButton(D.A_NAME)
H.check(removeBtn != null, "Tìm thấy biểu tượng xóa (X) trên ô sản phẩm A")
H.clickEl(removeBtn)
Thread.sleep(2000)

String text = H.pageText()
H.check(!text.contains(D.A_NAME.toLowerCase()), "Sản phẩm A đã bị xóa")
H.check(H.emptySlots() == 3, "Trang hiển thị 3 ô trống (thực tế: " + H.emptySlots() + ")")
H.check(!text.contains(D.SPEC_TABLE_TITLE.toLowerCase()), "Không còn bảng thông số")
