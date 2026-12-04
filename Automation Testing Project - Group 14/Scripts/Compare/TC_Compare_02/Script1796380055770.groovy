import com.cellphones.compare.CompareHelper as H
import com.cellphones.compare.CompareDataInput as D
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI

// Compare-2 - Truy cập /so-sanh, trang So sánh ở trạng thái trống
H.openPage(D.COMPARE_URL)
H.waitText(D.EMPTY_SLOT_TEXT, 10)
String text = H.pageText()
String title = WebUI.getWindowTitle().toLowerCase()

H.check(!H.containsError(text), "Trang tải không báo lỗi hệ thống")
H.check(title.contains(D.PAGE_TITLE.toLowerCase()), "Tiêu đề tab có '" + D.PAGE_TITLE + "' (thực tế: " + WebUI.getWindowTitle() + ")")
H.check(text.contains(D.PAGE_TITLE.toLowerCase()), "Tiêu đề trang '" + D.PAGE_TITLE + "' hiển thị")
H.check(H.emptySlots() == 3, "Hiển thị 3 ô trống 'Thêm sản phẩm để so sánh' (thực tế: " + H.emptySlots() + ")")
H.check(H.searchInput() != null, "Có khu vực tìm kiếm 'Tìm sản phẩm để so sánh'")
