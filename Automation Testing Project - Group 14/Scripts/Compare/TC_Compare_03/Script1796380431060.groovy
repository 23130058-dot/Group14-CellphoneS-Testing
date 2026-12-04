import com.cellphones.compare.CompareHelper as H
import com.cellphones.compare.CompareDataInput as D
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI

// Compare-3 - Truy cập /so-sanh/<sản phẩm>, hiển thị đúng sản phẩm đã chọn
H.openPage(D.A_COMPARE_URL)

H.check(H.waitText(D.A_NAME, 10), "Hiển thị sản phẩm A: " + D.A_NAME)
String text = H.pageText()
H.check(!H.containsError(text), "Không báo lỗi hệ thống")
int posName = text.indexOf(D.A_NAME.toLowerCase())
int posEmpty = text.indexOf(D.EMPTY_SLOT_TEXT.toLowerCase())
H.check(posName >= 0 && posEmpty > posName, "Sản phẩm A nằm ở ô đầu tiên (trước các ô trống)")
H.check(H.emptySlots() == 2, "2 ô còn lại hiển thị 'Thêm sản phẩm để so sánh' (thực tế: " + H.emptySlots() + ")")
