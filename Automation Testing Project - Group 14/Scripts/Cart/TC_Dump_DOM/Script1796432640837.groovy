import com.cellphones.cart.CartKeywords as K
import com.cellphones.cart.CartConfig as C
import com.kms.katalon.core.util.KeywordUtil
import com.kms.katalon.core.configuration.RunConfiguration
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI

String dir = RunConfiguration.getProjectDir() + '/Reports/dom_dump/'
new File(dir).mkdirs()

def dump = { String name ->
	new File(dir + name + '.html').setText(K.driver().getPageSource(), 'UTF-8')
	WebUI.takeScreenshot(dir + name + '.png')
	KeywordUtil.logInfo("Saved ${name} | URL=" + K.getCurrentUrl())
}

K.startBrowser()
WebUI.delay(3)
dump('1_home_guest')

WebUI.navigateToUrl(C.PRODUCT_A_URL)
WebUI.delay(10)                       // chờ dialog/overlay (nếu có) xuất hiện
dump('2_product_guest')

K.loginViaHeader()
WebUI.delay(3)
dump('3_home_logged_in')

WebUI.navigateToUrl(C.PRODUCT_A_URL)
WebUI.delay(5)
KeywordUtil.logInfo('>>> BẤM TAY "Thêm vào giỏ" ngay bây giờ, bạn có 40 giây <<<')
WebUI.delay(40)

WebUI.navigateToUrl(C.CART_URL)
WebUI.delay(6)
dump('4_cart_with_item')
// không đóng trình duyệt để bạn còn F12 xem thêm