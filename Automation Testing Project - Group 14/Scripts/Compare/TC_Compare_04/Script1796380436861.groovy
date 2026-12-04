import com.cellphones.compare.CompareHelper as H
import com.cellphones.compare.CompareDataInput as D
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI

// Compare-4 - Truy cập /so-sanh với sản phẩm không tồn tại, hệ thống xử lý an toàn
H.openPage(D.BAD_COMPARE_URL)
Thread.sleep(2000)

String text = H.pageText()
H.check(!H.containsError(text), "Không lộ lỗi hệ thống (exception, stack trace, lỗi SQL)")
H.check(WebUI.getUrl().contains("cellphones.com.vn"), "Vẫn ở trong website (thực tế: " + WebUI.getUrl() + ")")
H.check(text.trim().length() > 0, "Hiển thị trang hợp lệ (không phải trang trắng)")
