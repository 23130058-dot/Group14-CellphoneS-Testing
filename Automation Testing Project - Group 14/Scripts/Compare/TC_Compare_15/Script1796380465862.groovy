import com.cellphones.compare.CompareHelper as H
import com.cellphones.compare.CompareDataInput as D
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI

// Compare-15 - Bấm [Xem chi tiết] chuyển đúng trang chi tiết sản phẩm
H.openPage(D.A_COMPARE_URL)
H.check(H.waitText(D.A_NAME, 10), "Hiển thị sản phẩm A")

def link = H.linkByText("Xem chi tiết")
H.check(link != null, "Có liên kết [Xem chi tiết]")
H.clickEl(link)

H.check(H.cleanUrl(WebUI.getUrl()) == D.A_DETAIL_URL, "Chuyển đến " + D.A_DETAIL_URL + " (thực tế: " + WebUI.getUrl() + ")")
H.check(H.waitText(D.A_NAME, 10), "Trang chi tiết hiển thị đúng sản phẩm A")
H.check(!H.containsError(H.pageText()), "Không báo lỗi hệ thống")
