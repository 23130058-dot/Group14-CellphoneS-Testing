package com.cellphones.forum

import org.openqa.selenium.WebDriver
import org.openqa.selenium.WebElement
import org.openqa.selenium.chrome.ChromeDriver
import org.openqa.selenium.chrome.ChromeOptions

import com.kms.katalon.core.util.KeywordUtil
import com.kms.katalon.core.webui.driver.DriverFactory
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI

/**
 * Các hàm dùng chung cho 11 test case Forum.
 *
 * Ý tưởng: không phụ thuộc class CSS (hay đổi). Phần tử được tìm theo VĂN BẢN tiêu đề khối
 * ("Chủ đề hot", "Nổi bật nhất"...), rồi lấy liên kết đầu tiên nằm sau tiêu đề đó.
 * Nếu website đổi cấu trúc, chỉ cần sửa JS trong file này (không phải sửa từng test case).
 */

public class ForumHelper {
	// ---------------------------------------------------------------------
	// JS dùng chung (được ghép vào đầu mọi đoạn JS bên dưới)
	// ---------------------------------------------------------------------
	static final String LIB = '''
function norm(s){ return (s||"").replace(/\\s+/g," ").trim().toLowerCase(); }
function inChrome(e){ return !!e.closest("header,nav,footer"); }
function linkText(a){
  var t=(a.innerText||a.textContent||"").trim();
  if(!t) t=(a.getAttribute("title")||"").trim();
  if(!t){ var im=a.querySelector("img"); if(im) t=(im.getAttribute("alt")||"").trim(); }
  return t;
}
function findHeading(name){
  name=norm(name);
  var list=document.querySelectorAll("h1,h2,h3,h4,h5,h6,p,span,div,a");
  var fallback=null;
  for(var i=0;i<list.length;i++){
    var e=list[i];
    if(inChrome(e)) continue;
    var t=norm(e.textContent);
    if(t===name || (t.indexOf(name)===0 && t.length<=name.length+3)){
      if(/^H[1-6]$/.test(e.tagName)) return e;
      if(!fallback && e.children.length<=2) fallback=e;
    }
  }
  return fallback;
}
function after(h, sel){
  var all=document.querySelectorAll(sel), out=[];
  for(var i=0;i<all.length;i++){ if(h.compareDocumentPosition(all[i]) & 4) out.push(all[i]); }
  return out;
}
function isArticle(a){
  var u; try{ u=new URL(a.href); }catch(e){ return false; }
  if(u.hostname.indexOf("cellphones.com.vn")<0) return false;
  var parts=u.pathname.replace(/\\/+$/,"").split("/").filter(Boolean);
  if(parts.length!==2 || parts[0]!=="sforum") return false;
  if(parts[1]==="tag" || parts[1]==="author") return false;
  return parts[1].split("-").length>=3 && linkText(a).length>=20;
}
function findLogo(){
  var all=document.querySelectorAll("a[href]");
  for(var i=0;i<all.length;i++){
    var a=all[i], u;
    try{ u=new URL(a.href); }catch(e){ continue; }
    var p=u.pathname.replace(/\\/+$/,"");
    if(u.hostname.indexOf("cellphones.com.vn")>=0 && p==="/sforum" && a.offsetWidth>0 &&
       (a.querySelector("img,svg") || norm(a.getAttribute("aria-label")).indexOf("sforum")>=0)) return a;
  }
  return null;
}
function findBreadcrumb(){
  var bc=document.querySelector("[class*='readcrumb'],[aria-label*='readcrumb'],[id*='readcrumb']");
  if(bc) return bc;
  var as=document.querySelectorAll("a");
  for(var i=0;i<as.length;i++){
    if(inChrome(as[i]) || norm(as[i].textContent)!=="trang chủ") continue;
    var p=as[i].parentElement;
    for(var k=0;k<4 && p;k++){
      var t=norm(p.innerText);
      if(t.indexOf("trên tay")>=0 && t.length<120) return p;
      p=p.parentElement;
    }
  }
  return null;
}
'''

	static final String JS_PAGE_TEXT = '''return document.body.innerText.toLowerCase();'''

    static final String JS_HEADER_TEXT = '''var hd=document.querySelector("header")||document.body; return hd.innerText.toLowerCase();'''

	static final String JS_H1 = '''var h=document.querySelector("h1"); return h ? h.innerText.trim() : "";'''

    static final String JS_LOGO = '''return findLogo();'''

	// arguments[0] = tên khối, arguments[1] = "tag" | "article" | "more"
	static final String JS_FIRST_AFTER = '''
var h=findHeading(arguments[0]); if(!h) return null;
var mode=arguments[1];
var list = (mode==="more") ? after(h,"a,button") : after(h,"a[href]");
for(var i=0;i<list.length;i++){
  var a=list[i];
  if(a.offsetWidth===0 && a.offsetHeight===0) continue;
  if(mode==="tag" && (a.href||"").indexOf("/sforum/tag/")>=0 && linkText(a)) return a;
  if(mode==="article" && isArticle(a)) return a;
  if(mode==="more"){ var t=norm(linkText(a)); if(t.indexOf("xem thêm")===0 && t.length<20) return a; }
}
return null;
'''

	static final String JS_COUNT_ARTICLES = '''
var n=0, all=document.querySelectorAll("a[href]");
for(var i=0;i<all.length;i++){ if(isArticle(all[i])) n++; }
return n;
'''

	static final String JS_IMAGE_COUNT = '''
var scope=document.querySelector("article")||document.querySelector("main")||document.body;
return scope.querySelectorAll("img").length;
'''

	static final String JS_BREADCRUMB_TEXT = '''
var bc=findBreadcrumb();
return bc ? norm(bc.innerText) : "";
'''

// arguments[0] = tên mục breadcrumb cần click
	static final String JS_BREADCRUMB_LINK = '''
var bc=findBreadcrumb();
if(!bc) return null;
var as=bc.querySelectorAll("a"), want=norm(arguments[0]);
for(var i=0;i<as.length;i++){ if(norm(as[i].textContent)===want) return as[i]; }
return null;
'''

	static final String JS_SCROLL_INFO = '''return [document.documentElement.scrollWidth, window.innerWidth];'''

    // ---------------------------------------------------------------------
    // Hàm tiện ích
    // ---------------------------------------------------------------------
    static Object js(String body, List args = null) {
        return WebUI.executeJavaScript(LIB + "\n" + body, args)
    }

    /** Mở Chrome và vào URL. */
    static void openPage(String url) {
        WebUI.openBrowser("")
        WebUI.maximizeWindow()
        WebUI.navigateToUrl(url)
        WebUI.waitForPageLoad(30)
    }

    /** Mở trang chủ Sforum và cuộn hết trang để các khối lazy-load hiện ra. */
    static void openHome() {
        openPage(ForumDataInput.BASE)
        scrollThrough()
    }

    static void scrollThrough() {
        for (int i = 0; i < 8; i++) {
            WebUI.executeJavaScript("window.scrollBy(0, Math.max(600, document.body.scrollHeight / 8));", null)
            Thread.sleep(400)
        }
        WebUI.executeJavaScript("window.scrollTo(0, 0);", null)
    }

    /** Mở Chrome giả lập điện thoại 375x812 (Chrome mobile emulation). */
    static void openMobileBrowser() {
        System.setProperty("webdriver.chrome.driver", DriverFactory.getChromeDriverPath())
        ChromeOptions opts = new ChromeOptions()
        opts.addArguments("--remote-allow-origins=*")
        Map<String, Object> metrics = [width: ForumDataInput.MOBILE_WIDTH, height: ForumDataInput.MOBILE_HEIGHT, pixelRatio: 3.0d]
        Map<String, Object> emu = [deviceMetrics: metrics,
            userAgent: "Mozilla/5.0 (iPhone; CPU iPhone OS 16_0 like Mac OS X) AppleWebKit/605.1.15 (KHTML, like Gecko) Version/16.0 Mobile/15E148 Safari/604.1"]
        opts.setExperimentalOption("mobileEmulation", emu)
        WebDriver driver = new ChromeDriver(opts)
        DriverFactory.changeWebDriver(driver)
    }

    /** Ghi PASS vào log, hoặc đánh dấu FAIL (dừng test case) nếu điều kiện sai. */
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

    static String pageText()   { return (String) js(JS_PAGE_TEXT) }
    static String headerText() { return (String) js(JS_HEADER_TEXT) }
//    static String getH1()      { return (String) js(JS_H1) }
    static WebElement logo()   { return (WebElement) js(JS_LOGO) }

    static WebElement firstLinkAfterHeading(String heading, String mode) {
        return (WebElement) js(JS_FIRST_AFTER, [heading, mode])
    }

    static int articleLinkCount() { return ((Number) js(JS_COUNT_ARTICLES)).intValue() }
    static int imageCount()       { return ((Number) js(JS_IMAGE_COUNT)).intValue() }
    static String breadcrumbText() { return (String) js(JS_BREADCRUMB_TEXT) }
    static WebElement breadcrumbLink(String name) { return (WebElement) js(JS_BREADCRUMB_LINK, [name]) }

	static String getH1() {
		for (int i = 0; i < 10; i++) {
			String t = (String) js('''var h=document.querySelector("h1"); return h ? (h.innerText||h.textContent||"").trim() : "";''')
        if (t) {
            return t
        }
        Thread.sleep(1000)
		}
    	return ""
	}

    static List scrollInfo() { return (List) js(JS_SCROLL_INFO) }

    /** Lấy tiêu đề (dòng dài nhất) của một liên kết bài viết/chủ đề. */
    static String titleOf(WebElement el) {
        String t = el.getText()
        if (!t?.trim()) {
            t = el.getAttribute("textContent")
        }
        String best = ""
        t?.split("\n")?.each { String line ->
            if (line.trim().length() > best.length()) {
                best = line.trim()
            }
        }
        return best
    }

    /** Click phần tử (cuộn tới, nếu bị che thì click bằng JS); tự chuyển sang tab mới nếu có. */
//    static void clickEl(WebElement el) {
//        int before = WebUI.getNumberOfTotalWindow()
//        WebUI.executeJavaScript("arguments[0].scrollIntoView({block:'center'});", [el])
//        try {
//            el.click()
//        } catch (Exception e) {
//            WebUI.executeJavaScript("arguments[0].click();", [el])
//        }
//        Thread.sleep(1000)
//        int after = WebUI.getNumberOfTotalWindow()
//        if (after > before) {
//            WebUI.switchToWindowIndex(after - 1)
//        }
//        WebUI.waitForPageLoad(30)
//    }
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
		Thread.sleep(1000)
	
		List<String> handles = new ArrayList<String>(driver.getWindowHandles())
		if (handles.size() > before) {
			driver.switchTo().window(handles.get(handles.size() - 1))
		}
		WebUI.waitForPageLoad(30)
	}

    static boolean containsError(String lowerText) {
        return ForumDataInput.ERROR_KEYWORDS.any { lowerText.contains(it) }
    }

    /** Bỏ dấu / ở cuối URL và phần query để so sánh. */
    static String cleanUrl(String url) {
        String u = url.split("\\?")[0].split("#")[0]
        return u.endsWith("/") ? u.substring(0, u.length() - 1) : u
    }
}
