package com.cellphones

import com.cellphones.PageKeywords as PK
import com.kms.katalon.core.annotation.Keyword
import com.kms.katalon.core.util.KeywordUtil
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI

/**
 * Final Project - Chạy 1 test case tự động của chức năng "Thu cũ đổi mới" - CellphoneS - Nhóm 14
 * SV: Văn Võ Chí Đạt - 23130058
 * Mỗi test case TC_TradeIn_TIxx chỉ gọi run(mã, mode). Test case có nhập form (định giá, xác nhận) làm thủ công,
 * vì gửi dữ liệu thật lên website; xem sheet "Trade-in" trong file Excel.
 */
public class TradeInRunner {

	static final String HOME = '/thu-cu-doi-moi'

	@Keyword
	static void run(String tcId, String mode) {
		KeywordUtil.logInfo("=== ${tcId} | mode=${mode} ===")
		com.cellphones.PageKeywords.openBrowser()
		WebUI.maximizeWindow()

		try {
			switch (mode) {

				// TI01: trang Thu cũ đổi mới hiển thị
				case 'page_load':
					PK.openPage(HOME)
					PK.check(!PK.hasSystemError(), 'Trang Thu cũ đổi mới báo lỗi hệ thống')
					PK.check(WebUI.getUrl().contains('thu-cu-doi-moi'), 'URL không phải trang Thu cũ đổi mới: ' + WebUI.getUrl())
					PK.checkGroups(PK.pageText(), [['thu cũ'], ['đổi mới'], ['quy trình']], 'Trang Thu cũ đổi mới')
					break

				// TI02: các nhóm thiết bị
				case 'categories':
					PK.openPage(HOME)
					PK.checkGroups(PK.pageText(), [['iphone'], ['samsung'], ['macbook'], ['xiaomi'], ['laptop'], ['ipad'], ['đồng hồ'], ['màn hình']],
						'Các nhóm thiết bị thu cũ')
					break

				// TI03, TI04, TI05: click nhóm thiết bị -> sang trang của nhóm đó
				case 'go_iphone':
					goCategory(['trade-in-iphone'], 'trade-in-iphone', 'iphone')
					break
				case 'go_samsung':
					goCategory(['trade-in-samsung'], 'trade-in-samsung', 'samsung')
					break
				case 'go_laptop':
					PK.openPage(HOME)
					PK.check(PK.clickAnchor(['trade-in-laptop', 'trade-in-may-tinh']), 'Không tìm thấy liên kết nhóm Laptop trên trang')
					String u = WebUI.getUrl()
					PK.check(u.contains('trade-in-laptop') || u.contains('trade-in-may-tinh'), 'Chưa chuyển sang trang thu cũ laptop: ' + u)
					PK.check(!PK.hasSystemError(), 'Trang thu cũ laptop báo lỗi hệ thống')
					break

				// TI06: hotline 1800 2097
				case 'hotline':
					PK.openPage(HOME)
					Set<String> hl = PK.hotlines(PK.pageText())
					PK.check(hl.contains('18002097'), "Không thấy hotline 1800 2097 trên trang, các số tìm được: ${hl}")
					break

				// TI07: ghi chú giá tham khảo
				case 'ref_note':
					PK.openPage(HOME)
					PK.checkGroups(PK.pageText(), [['tham khảo']], 'Ghi chú giá thu')
					break

				// TI08: bảng giá thu mẫu trang iPhone
				case 'price_table':
					PK.openPage(HOME + '/trade-in-iphone')
					String text = PK.pageText()
					PK.checkGroups(text, [['iphone 15']], 'Bảng giá thu iPhone')
					int prices = 0
					def m = (text =~ /\d{1,3}(?:[.,]\d{3}){2}/)
					while (m.find()) { prices++ }
					PK.check(prices >= 3, "Bảng giá thu mẫu hiển thị quá ít giá (tìm thấy ${prices}, cần từ 3)")
					break

				// TI09: liên kết hướng dẫn IMEI
				case 'imei_link':
					PK.openPage(HOME)
					String href = PK.js('var a = document.querySelectorAll("a[href]"); for (var i = 0; i < a.length; i++) { var t = ((a[i].innerText || "") + " " + a[i].href).toLowerCase(); if (t.indexOf("imei") >= 0) { return a[i].href; } } return "";')
					PK.check(href != '', 'Không tìm thấy liên kết hướng dẫn kiểm tra IMEI trên trang')
					WebUI.navigateToUrl(href)
					WebUI.waitForPageLoad(30)
					WebUI.delay(2)
					PK.check(!PK.hasSystemError(), 'Trang hướng dẫn IMEI báo lỗi hệ thống: ' + href)
					PK.checkGroups(PK.pageText(), [['imei']], 'Trang hướng dẫn IMEI')
					break

				// TI10: nhóm thiết bị không tồn tại
				case 'bad_slug':
					verifyGraceful(HOME + '/trade-in-khong-ton-tai-xyz')
					break

				// TI11: tham số id không hợp lệ
				case 'bad_id':
					verifyGraceful(HOME + '?id=abc')
					verifyGraceful(HOME + '?id=999999999')
					break

				// TI12: nút Back
				case 'back':
					PK.openPage(HOME)
					PK.check(PK.clickAnchor(['trade-in-iphone']), 'Không tìm thấy liên kết nhóm iPhone trên trang')
					PK.check(WebUI.getUrl().contains('trade-in-iphone'), 'Chưa chuyển sang trang iPhone: ' + WebUI.getUrl())
					WebUI.back()
					WebUI.waitForPageLoad(30)
					WebUI.delay(2)
					String back = WebUI.getUrl()
					PK.check(back.contains('thu-cu-doi-moi') && !back.contains('trade-in-'), 'Back không quay về trang Thu cũ đổi mới: ' + back)
					PK.check(!PK.hasSystemError(), 'Sau khi Back trang báo lỗi hệ thống')
					break

				// TI13: liên kết thu cũ không lỗi
				case 'links_ok':
					PK.openPage(HOME)
					List<String> bad = PK.badLinks(['trade-in', 'thu-cu'], 25)
					PK.check(bad.isEmpty(), 'Có liên kết lỗi: ' + bad.join('; '))
					break

				// TI14: tiêu đề tab
				case 'title':
					PK.openPage(HOME)
					String title = PK.pageTitle()
					PK.check(title.contains('thu cũ') || title.contains('trade in') || title.contains('trade-in'), "Tiêu đề tab không nêu thu cũ đổi mới: '${title}'")
					break

				// TI15: tải lại trang
				case 'refresh':
					PK.openPage(HOME)
					WebUI.refresh()
					WebUI.waitForPageLoad(30)
					WebUI.delay(2)
					PK.check(WebUI.getUrl().contains('thu-cu-doi-moi'), 'Sau Refresh URL đổi: ' + WebUI.getUrl())
					PK.check(!PK.hasSystemError(), 'Sau Refresh trang báo lỗi hệ thống')
					PK.checkGroups(PK.pageText(), [['thu cũ']], 'Trang sau Refresh')
					break

				// TI16: logo về trang chủ
				case 'logo_home':
					PK.openPage(HOME)
					String clicked = PK.js('var a = document.querySelectorAll("a[href]"); for (var i = 0; i < a.length; i++) { var h = a[i].href; if (h === location.origin + "/" || h === location.origin) { a[i].removeAttribute("target"); a[i].click(); return "true"; } } return "false";')
					PK.check(clicked == 'true', 'Không tìm thấy liên kết về trang chủ')
					WebUI.waitForPageLoad(30)
					WebUI.delay(2)
					String home = WebUI.getUrl()
					PK.check(home == PK.BASE_URL + '/' || home == PK.BASE_URL, 'Chưa về trang chủ: ' + home)
					PK.check(!PK.hasSystemError(), 'Trang chủ báo lỗi hệ thống')
					break

				// TI17: chân trang có hotline và chính sách
				case 'footer':
					PK.openPage(HOME)
					String ft = PK.pageText()
					PK.check(PK.hotlines(ft).size() > 0, 'Không thấy hotline 1800 trên trang')
					PK.checkGroups(ft, [['chính sách']], 'Chân trang')
					break

				// TI18: giao diện điện thoại
				case 'mobile':
					WebUI.setViewPortSize(375, 812)
					PK.openPage(HOME)
					PK.check(!PK.overflowsHorizontally(), 'Trang bị cuộn ngang trên màn hình 375px')
					PK.checkGroups(PK.pageText(), [['thu cũ']], 'Trang thu cũ trên điện thoại')
					break

				default:
					KeywordUtil.markFailedAndStop("mode không hợp lệ: ${mode}")
			}
		} finally {
			PK.snap(tcId)
			WebUI.closeBrowser()
		}
	}

	/** Mở trang Thu cũ đổi mới, click nhóm thiết bị, kiểm tra đã sang đúng trang. */
	static void goCategory(List<String> hrefParts, String expectedInUrl, String expectedText) {
		PK.openPage(HOME)
		PK.check(PK.clickAnchor(hrefParts), "Không tìm thấy liên kết ${hrefParts} trên trang Thu cũ đổi mới")
		String u = WebUI.getUrl()
		PK.check(u.contains(expectedInUrl), "Chưa chuyển sang trang ${expectedInUrl}: ${u}")
		PK.check(!PK.hasSystemError(), 'Trang nhóm thiết bị báo lỗi hệ thống')
		PK.checkGroups(PK.pageText(), [[expectedText]], 'Trang nhóm thiết bị')
	}

	/** Đường dẫn bất thường: không được lộ lỗi hệ thống, không bị chuyển ra ngoài website, trang không trống. */
	static void verifyGraceful(String path) {
		PK.openPage(path)
		PK.check(!PK.hasSystemError(), 'Lộ lỗi hệ thống khi truy cập ' + path)
		PK.check(WebUI.getUrl().startsWith(PK.BASE_URL), 'Bị chuyển ra ngoài website: ' + WebUI.getUrl())
		PK.check(PK.pageText().length() > 50, 'Trang trống khi truy cập ' + path)
	}
}
