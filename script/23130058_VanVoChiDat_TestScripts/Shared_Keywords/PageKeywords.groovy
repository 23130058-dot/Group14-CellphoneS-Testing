package com.cellphones

import java.text.Normalizer
import java.util.regex.Matcher

import com.kms.katalon.core.annotation.Keyword
import com.kms.katalon.core.configuration.RunConfiguration
import com.kms.katalon.core.model.FailureHandling
import com.kms.katalon.core.util.KeywordUtil
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI

/**
 * Final Project - Keywords dùng chung cho chức năng "Thu cũ đổi mới" và "Hỗ trợ khách hàng" - CellphoneS - Nhóm 14
 * SV: Văn Võ Chí Đạt - 23130058
 * Đặt file tại: Keywords/com/cellphones/PageKeywords.groovy
 *
 * Các test case này kiểm tra nội dung và điều hướng của trang (không gửi form lên website thật).
 * Nội dung được đọc từ chữ hiển thị trên trang nên không phụ thuộc vào selector CSS.
 */
public class PageKeywords {

	static final String BASE_URL = 'https://cellphones.com.vn'
	static final List<String> SYSTEM_ERRORS = ['internal server error', 'stack trace', 'traceback', 'nullpointerexception',
		'sql syntax', 'bad gateway', 'service unavailable', 'gateway timeout', 'fatal error', 'unhandled exception']

	// ---------------------------------------------------------------- tiện ích chạy JavaScript
	static String js(String script) {
		Object r = WebUI.executeJavaScript(script, null)
		return r == null ? '' : r.toString()
	}

	/** Chuyển danh sách chuỗi thành mảng JavaScript, ví dụ ["a","b"]. */
	static String jsArray(List<String> items) {
		return '[' + items.collect { String s -> '"' + s.replace('\\', '\\\\').replace('"', '\\"') + '"' }.join(',') + ']'
	}

	// ---------------------------------------------------------------- mở trang
	@Keyword
	static void openPage(String path) {
		String url = path.startsWith('http') ? path : BASE_URL + path
		WebUI.navigateToUrl(url)
		WebUI.waitForPageLoad(30)
		try {
			SearchKeywords.closePopups()
		} catch (Throwable ignore) {
			KeywordUtil.logInfo('Không đóng được popup (bỏ qua): ' + ignore.getMessage())
		}
		WebUI.delay(2)
	}

	// ---------------------------------------------------------------- đọc nội dung trang
	/** Toàn bộ chữ hiển thị trên trang (kèm alt/title/aria-label), viết thường, gộp khoảng trắng. */
	@Keyword
	static String pageText() {
		String script = '''var t = (document.body ? document.body.innerText : "") || "";
var nodes = document.querySelectorAll("[alt],[title],[aria-label]");
var extra = [];
for (var i = 0; i < nodes.length; i++) {
  extra.push((nodes[i].getAttribute("alt") || "") + " " + (nodes[i].getAttribute("title") || "") + " " + (nodes[i].getAttribute("aria-label") || ""));
}
var all = (t + " " + extra.join(" ")).split(String.fromCharCode(160)).join(" ");
return all.replace(/\\s+/g, " ").toLowerCase();'''
		return Normalizer.normalize(js(script), Normalizer.Form.NFC)
	}

	/** Số hotline dạng 1800xxxx có trong văn bản, đã bỏ dấu cách và dấu chấm (VD 18002097). */
	static Set<String> hotlines(String text) {
		Set<String> found = new LinkedHashSet<String>()
		Matcher m = (text =~ /1800[\s.\-]?\d{4}/)
		while (m.find()) {
			found.add(m.group().replaceAll(/\D/, ''))
		}
		return found
	}

	static boolean hasSystemError() {
		String t = pageText()
		return SYSTEM_ERRORS.any { String e -> t.contains(e) }
	}

	// ---------------------------------------------------------------- kiểm tra
	static void check(boolean condition, String message) {
		if (!condition) {
			KeywordUtil.markFailedAndStop(message)
		}
	}

	/** Mỗi nhóm trong groups chỉ cần xuất hiện ít nhất một từ (viết thường). */
	static void checkGroups(String text, List<List<String>> groups, String what) {
		List<String> missing = []
		groups.each { List<String> g ->
			if (!g.any { String w -> text.contains(w.toLowerCase()) }) {
				missing.add(g.join(' / '))
			}
		}
		check(missing.isEmpty(), "${what}: thiếu nội dung ${missing}")
	}

	static boolean matches(String text, String regex) {
		return (text =~ regex).find()
	}

	// ---------------------------------------------------------------- liên kết
	/** Click liên kết đầu tiên có href chứa một trong hrefParts, hoặc chữ chứa một trong textParts. Trả về true nếu click được. */
	@Keyword
	static boolean clickAnchor(List<String> hrefParts, List<String> textParts = []) {
		String script = 'var hp = ' + jsArray(hrefParts.collect { it.toLowerCase() }) + '; var tp = ' + jsArray(textParts.collect { it.toLowerCase() }) + ';' +
			'var list = document.querySelectorAll("a[href]"); var found = null;' +
			'for (var i = 0; i < list.length && !found; i++) {' +
			' var a = list[i]; var h = (a.href || "").toLowerCase();' +
			' var t = ((a.innerText || "") + " " + (a.getAttribute("aria-label") || "") + " " + (a.getAttribute("title") || "")).toLowerCase();' +
			' for (var j = 0; j < hp.length; j++) { if (h.indexOf(hp[j]) >= 0) { found = a; break; } }' +
			' if (!found) { for (var k = 0; k < tp.length; k++) { if (t.indexOf(tp[k]) >= 0) { found = a; break; } } }' +
			'}' +
			'if (!found) { return "false"; }' +
			'found.removeAttribute("target"); found.scrollIntoView({block: "center"}); found.click(); return "true";'
		boolean ok = js(script) == 'true'
		if (ok) {
			WebUI.waitForPageLoad(30)
			WebUI.delay(2)
		}
		return ok
	}

	// ---------------------------------------------------------------- kiểm tra liên kết và giao diện
	/** Tiêu đề tab (viết thường). */
	static String pageTitle() {
		return js('return (document.title || "").toLowerCase();')
	}

	/**
	 * Gửi yêu cầu tới các liên kết cùng website (href chứa một trong hrefParts; rỗng = tất cả), tối đa limit liên kết.
	 * Trả về danh sách liên kết lỗi 404, 410 hoặc 5xx. Mã 403/429 (chống bot) không tính là lỗi.
	 */
	static List<String> badLinks(List<String> hrefParts, int limit) {
		String script = 'var hp = ' + jsArray(hrefParts.collect { it.toLowerCase() }) + '; var limit = ' + limit + ';' +
			'var list = document.querySelectorAll("a[href]"); var seen = {}; var bad = []; var n = 0;' +
			'for (var i = 0; i < list.length && n < limit; i++) {' +
			' var h = list[i].href || "";' +
			' if (h.indexOf(location.origin) !== 0 || h.indexOf("#") >= 0 || seen[h]) { continue; }' +
			' var ok = hp.length == 0; for (var j = 0; j < hp.length; j++) { if (h.toLowerCase().indexOf(hp[j]) >= 0) { ok = true; } }' +
			' if (!ok) { continue; }' +
			' seen[h] = true; n++;' +
			' try { var x = new XMLHttpRequest(); x.open("GET", h, false); x.send(null);' +
			'  if (x.status == 404 || x.status == 410 || x.status >= 500) { bad.push(h + " -> " + x.status); } } catch (e) { }' +
			'}' +
			'return bad.join("|");'
		String r = js(script)
		return r == '' ? [] : r.split('\\|').toList()
	}

	/** true nếu trang bị cuộn ngang (nội dung rộng hơn màn hình). */
	static boolean overflowsHorizontally() {
		return js('return (document.documentElement.scrollWidth > window.innerWidth + 5) ? "true" : "false";') == 'true'
	}

	// ---------------------------------------------------------------- minh chứng
	/** Chụp màn hình vào thư mục Evidence của project, tên file = mã test case. Không bao giờ làm test fail. */
	@Keyword
	static void snap(String tcId) {
		try {
			File dir = new File(RunConfiguration.getProjectDir() + '/Evidence')
			dir.mkdirs()
			WebUI.takeScreenshot(dir.getAbsolutePath() + File.separator + tcId + '.png', FailureHandling.OPTIONAL)
		} catch (Throwable t) {
			KeywordUtil.logInfo('Không chụp được ảnh minh chứng: ' + t.getMessage())
		}
	}
}
