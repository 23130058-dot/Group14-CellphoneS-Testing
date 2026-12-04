import com.cellphones.compare.CompareHelper as H
import com.cellphones.compare.CompareDataInput as D
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI

// Compare-24 - Trang So sánh trên màn hình điện thoại (375x812) không bị tràn ngang
try {
    H.openMobileBrowser()
} catch (Throwable t) {
    println("Không bật được mobile emulation, dùng setViewPortSize: " + t.getMessage())
    WebUI.openBrowser("")
    WebUI.setViewPortSize(D.MOBILE_WIDTH, D.MOBILE_HEIGHT)
}
WebUI.navigateToUrl(D.A_COMPARE_URL)
WebUI.waitForPageLoad(30)
H.waitText(D.A_NAME, 10)
H.scrollThrough()

List info = H.scrollInfo()
long scrollWidth = ((Number) info[0]).longValue()
long innerWidth = ((Number) info[1]).longValue()
println("scrollWidth=" + scrollWidth + ", innerWidth=" + innerWidth)

H.check(innerWidth <= 500, "Cửa sổ ở kích thước điện thoại (innerWidth=" + innerWidth + ")")
H.check(scrollWidth <= innerWidth + 1, "Trang không bị cuộn ngang (scrollWidth=" + scrollWidth + " <= innerWidth=" + innerWidth + ")")
H.check(H.pageText().contains(D.A_NAME.toLowerCase()), "Vẫn hiển thị sản phẩm A")
