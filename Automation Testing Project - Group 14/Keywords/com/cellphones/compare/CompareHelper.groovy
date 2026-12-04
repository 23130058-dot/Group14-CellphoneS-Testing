package com.cellphones.compare

import org.openqa.selenium.WebDriver
import org.openqa.selenium.WebElement
import org.openqa.selenium.chrome.ChromeDriver
import org.openqa.selenium.chrome.ChromeOptions

import com.kms.katalon.core.util.KeywordUtil
import com.kms.katalon.core.webui.driver.DriverFactory
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI

/**
 * Hàm dùng chung cho các test case Compare.
 * Phần tử được tìm theo VĂN BẢN (tên sản phẩm, "Xem chi tiết", placeholder "Tìm sản phẩm"...)
 * thay vì class CSS. Nếu website đổi cấu trúc, chỉ cần sửa JS trong file này.
 */
class CompareHelper {

    static final String LIB = '''
function norm(s){ return (s||"").replace(/\\s+/g," ").trim().toLowerCase(); }
function inChrome(e){ return !!e.closest("header,nav,footer"); }
function visible(e){ return !!(e.offsetWidth || e.offsetHeight || e.getClientRects().length); }
function findSearchInput(){
  var ins=document.querySelectorAll("input");
  var fb=null;
  for(var i=0;i<ins.length;i++){
    var e=ins[i], t=(e.type||"text").toLowerCase();
    if(!(t==="text"||t==="search") || !visible(e) || e.disabled || e.readOnly) continue;
    var ph=norm(e.getAttribute("placeholder"));
    if(ph.indexOf("tìm sản phẩm")>=0) return e;
    if(!fb && !inChrome(e)) fb=e;
  }
  return fb;
}
function findNameEl(name){
  name=norm(name);
  var best=null, bl=1e9;
  var els=document.querySelectorAll("a,h1,h2,h3,h4,h5,p,span,div,strong");
  for(var i=0;i<els.length;i++){
    var e=els[i];
    if(!visible(e) || inChrome(e)) continue;
    var t=norm(e.textContent);
    if(t.indexOf(name)>=0 && t.length<name.length+80 && t.length<bl){ best=e; bl=t.length; }
  }
  return best;
}

'''

    static final String JS_PAGE_TEXT = '''return document.body.innerText.toLowerCase();'''

    static final String JS_SEARCH_INPUT = '''return findSearchInput();'''

    // arguments[0] = từ khoá cần xuất hiện trong danh sách gợi ý
    static final String JS_SUGGESTION = '''
var kw=norm(arguments[0]);
var els=document.querySelectorAll("li,a,[role='option'],div,p,span");
var best=null, bl=1e9;
for(var i=0;i<els.length;i++){
  var e=els[i];
  if(!visible(e) || inChrome(e)) continue;
  var t=norm(e.textContent);
  if(t.indexOf(kw)>=0 && t.length<kw.length+120 && t.length<bl){ best=e; bl=t.length; }
}
return best;
'''

    // arguments[0] = chữ trên liên kết, ví dụ "xem chi tiết"
    static final String JS_LINK_BY_TEXT = '''
var want=norm(arguments[0]);
var els=document.querySelectorAll("a,button");
for(var i=0;i<els.length;i++){
  if(visible(els[i]) && norm(els[i].textContent)===want) return els[i];
}
return null;
'''

    static final String JS_EMPTY_SLOT = '''
var imgs=document.querySelectorAll("img[alt='Không có sản phẩm']");
for(var i=0;i<imgs.length;i++){ if(visible(imgs[i])) return imgs[i]; }
var els=document.querySelectorAll("div,span,p,button,a");
var best=null, bl=1e9;
for(var i=0;i<els.length;i++){
  var e=els[i];
  if(!visible(e) || inChrome(e)) continue;
  var t=norm(e.textContent);
  if((t.indexOf("thêm sản phẩm để so sánh")>=0 || t.indexOf("chọn sản phẩm so sánh")>=0) && t.length<60 && t.length<bl){ best=e; bl=t.length; }
}
return best;
'''

    // arguments[0] = tên sản phẩm; tìm nút/biểu tượng xóa (X) trong ô của sản phẩm đó
    static final String JS_REMOVE_BUTTON = '''
var n=findNameEl(arguments[0]); if(!n) return null;
var p=n;
for(var k=0;k<6 && p;k++){
  p=p.parentElement; if(!p) break;
  var c=p.querySelectorAll("button,a,[role='button'],i,svg,span,div");
  for(var j=0;j<c.length;j++){
    var e=c[j]; if(!visible(e)) continue;
    var meta=((e.getAttribute("class")||"")+" "+(e.getAttribute("aria-label")||"")+" "+(e.getAttribute("title")||"")+" "+(e.id||"")).toLowerCase();
    var tx=(e.textContent||"").trim().toLowerCase();
    if(/(close|remove|delete|xoa|xóa|clear|trash)/.test(meta) || (e.children.length===0 && ["x","×","✕","✖","✗"].indexOf(tx)>=0)) return e;
  }
}
return null;
'''

    // arguments[0] = tên sản phẩm; đếm ảnh trong ô sản phẩm
    static final String JS_IMAGE_NEAR_NAME = '''
var n=findNameEl(arguments[0]); if(!n) return 0;
var p=n;
for(var k=0;k<6 && p;k++){
  p=p.parentElement; if(!p) break;
  var imgs=p.querySelectorAll("img");
  for(var j=0;j<imgs.length;j++){ if(visible(imgs[j])) return 1; }
}
return 0;
'''

    static final String JS_SCROLL_INFO = '''return [document.documentElement.scrollWidth, window.innerWidth];'''

	// Đếm ô trống theo ảnh alt="Không có sản phẩm"
	static final String JS_COUNT_EMPTY_IMG = '''
var n=0, imgs=document.querySelectorAll("img[alt='Không có sản phẩm']");
for(var i=0;i<imgs.length;i++){ if(visible(imgs[i])) n++; }
return n;
'''
	
	// Link "+ Chọn để so sánh" trên dòng sản phẩm có chứa từ khóa (arguments[0])
	static final String JS_CHOOSE_LINK = '''
var kw=norm(arguments[0]);
var els=document.querySelectorAll("li,a,div,p,span,h3,h4");
var best=null, bl=1e9;
for(var i=0;i<els.length;i++){
  var e=els[i];
  if(!visible(e) || inChrome(e)) continue;
  var t=norm(e.textContent);
  if(t.indexOf(kw)>=0 && t.length<kw.length+150 && t.length<bl){ best=e; bl=t.length; }
}
if(!best) return null;
var p=best;
for(var k=0;k<6 && p;k++){
  var as=p.querySelectorAll("a,button");
  for(var j=0;j<as.length;j++){
    if(visible(as[j]) && norm(as[j].textContent).indexOf("chọn để so sánh")>=0) return as[j];
  }
  p=p.parentElement;
}
return best;
'''
	
static final String JS_COMPARE_BUTTON = '''
var links=document.querySelectorAll("a[href*='/so-sanh']");
for(var i=0;i<links.length;i++){
  if(visible(links[i]) && !inChrome(links[i])) return links[i];
}
var els=document.querySelectorAll("a,button,div,span");
for(var i=0;i<els.length;i++){
  var e=els[i];
  if(!visible(e) || inChrome(e)) continue;
  var t=norm(e.textContent);
  if(t.indexOf("so sánh")===0 && t.length<25 && e.children.length<=2) return e;
}
return null;
'''

    // ------------------------------------------------------------------
    static Object js(String body, List args = null) {
        return WebUI.executeJavaScript(LIB + "\n" + body, args)
    }
	
	

    static void openPage(String url) {
        WebUI.openBrowser("")
        WebUI.maximizeWindow()
        WebUI.navigateToUrl(url)
        WebUI.waitForPageLoad(30)
    }

    static void scrollThrough() {
        for (int i = 0; i < 8; i++) {
            WebUI.executeJavaScript("window.scrollBy(0, Math.max(600, document.body.scrollHeight / 8));", null)
            Thread.sleep(400)
        }
        WebUI.executeJavaScript("window.scrollTo(0, 0);", null)
    }

    static void openMobileBrowser() {
        System.setProperty("webdriver.chrome.driver", DriverFactory.getChromeDriverPath())
        ChromeOptions opts = new ChromeOptions()
        opts.addArguments("--remote-allow-origins=*")
        Map<String, Object> metrics = [width: CompareDataInput.MOBILE_WIDTH, height: CompareDataInput.MOBILE_HEIGHT, pixelRatio: 3.0d]
        Map<String, Object> emu = [deviceMetrics: metrics,
            userAgent: "Mozilla/5.0 (iPhone; CPU iPhone OS 16_0 like Mac OS X) AppleWebKit/605.1.15 (KHTML, like Gecko) Version/16.0 Mobile/15E148 Safari/604.1"]
        opts.setExperimentalOption("mobileEmulation", emu)
        WebDriver driver = new ChromeDriver(opts)
        DriverFactory.changeWebDriver(driver)
    }

    static void check(boolean ok, String message) {
        if (ok) {
            KeywordUtil.logInfo("PASS - " + message)
        } else {
            KeywordUtil.markFailed("FAIL - " + message)
        }
    }

    static String normText(String s) {
        return (s ?: "").replaceAll("\\s+", " ").trim().toLowerCase()
    }

    static String pageText() { return (String) js(JS_PAGE_TEXT) }

    /** Đợi tới khi trang có đoạn văn bản (không phân biệt hoa/thường). */
    static boolean waitText(String text, int seconds) {
        String want = text.toLowerCase()
        for (int i = 0; i < seconds * 2; i++) {
            if (pageText().contains(want)) {
                return true
            }
            Thread.sleep(500)
        }
        return false
    }

    /** Số ô còn trống ("Thêm sản phẩm để so sánh") đang hiển thị. */
    

    static WebElement searchInput()  { return (WebElement) js(JS_SEARCH_INPUT) }
    static WebElement suggestion(String kw) { return (WebElement) js(JS_SUGGESTION, [kw]) }
    static WebElement linkByText(String text) { return (WebElement) js(JS_LINK_BY_TEXT, [text]) }
    static WebElement compareButton() { return (WebElement) js(JS_COMPARE_BUTTON) }
    static WebElement removeButton(String productName) { return (WebElement) js(JS_REMOVE_BUTTON, [productName]) }
    static int imageNear(String productName) { return ((Number) js(JS_IMAGE_NEAR_NAME, [productName])).intValue() }
    static List scrollInfo() { return (List) js(JS_SCROLL_INFO) }

   /** Số ô trống đang hiển thị (đếm ảnh "Không có sản phẩm"; nếu không có ảnh thì đếm theo chữ). */
	static int emptySlots() {
    int imgs = ((Number) js(JS_COUNT_EMPTY_IMG)).intValue()
    if (imgs > 0) {
        return imgs
    }
    return pageText().split(CompareDataInput.EMPTY_SLOT_TEXT.toLowerCase(), -1).length - 1
}

static WebElement chooseLink(String keyword) { return (WebElement) js(JS_CHOOSE_LINK, [keyword]) }

/** Bấm vào ô trống để mở khung chọn sản phẩm, rồi gõ từ khóa vào ô tìm kiếm. */
static WebElement typeInSearch(String keyword) {
    WebElement slot = (WebElement) js(JS_EMPTY_SLOT)
    if (slot != null) {
        clickEl(slot)
        Thread.sleep(1500)
    }
    WebElement input = null
    for (int i = 0; i < 10 && input == null; i++) {
        input = searchInput()
        if (input == null) {
            Thread.sleep(500)
        }
    }
    check(input != null, "Tìm thấy ô tìm kiếm sản phẩm")

    WebUI.executeJavaScript("arguments[0].scrollIntoView({block:'center'});", [input])
    try {
        input.click()
        input.clear()
        input.sendKeys(keyword)
    } catch (Exception e) {
        println("sendKeys lỗi (" + e.getClass().getSimpleName() + "), nhập bằng JS")
        WebUI.executeJavaScript("var el=arguments[0]; el.focus(); var s=Object.getOwnPropertyDescriptor(window.HTMLInputElement.prototype,'value').set; s.call(el, arguments[1]); el.dispatchEvent(new Event('input',{bubbles:true})); el.dispatchEvent(new Event('change',{bubbles:true}));", [input, keyword])
    }
    return input
}

    static void clickEl(WebElement el) {
        if (el == null) {
            KeywordUtil.markFailed("FAIL - Không tìm thấy phần tử cần click")
            return
        }
        WebDriver driver = DriverFactory.getWebDriver()
        int before = driver.getWindowHandles().size()
        WebUI.executeJavaScript("arguments[0].scrollIntoView({block:'center'});", [el])
        try {
            el.click()
        } catch (Exception e) {
            WebUI.executeJavaScript("arguments[0].click();", [el])
        }
        Thread.sleep(1500)
        List<String> handles = new ArrayList<String>(driver.getWindowHandles())
        if (handles.size() > before) {
            driver.switchTo().window(handles.get(handles.size() - 1))
        }
        WebUI.waitForPageLoad(30)
    }

    static boolean containsError(String lowerText) {
        return CompareDataInput.ERROR_KEYWORDS.any { lowerText.contains(it) }
    }

    static String cleanUrl(String url) {
        String u = url.split("\\?")[0].split("#")[0]
        return u.endsWith("/") ? u.substring(0, u.length() - 1) : u
    }
}

