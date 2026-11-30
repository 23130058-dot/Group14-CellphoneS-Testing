package com.cellphones

import com.cellphones.PageKeywords as PK
import com.kms.katalon.core.annotation.Keyword
import com.kms.katalon.core.util.KeywordUtil
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI

/**
 * Final Project - Chạy 1 test case tự động của chức năng "Hỗ trợ khách hàng" - CellphoneS - Nhóm 14
 * SV: Văn Võ Chí Đạt - 23130058
 * Mỗi test case TC_Support_CSxx chỉ gọi run(mã, mode). Test case gửi form (Hỏi và đáp, đăng ký nhận tin) làm thủ công,
 * vì gửi dữ liệu thật lên website; xem sheet "Customer Support" trong file Excel.
 */
public class SupportRunner {

	static final String CONTACT = '/lien-he'
	static final String POLICY = '/huong-dan-huy-giao-dich-doi-tra'
	static final String WARRANTY = '/bieu-phi-bao-hanh-mo-rong'
	static final String STORES = '/dia-chi-cua-hang/ho-chi-minh'

	@Keyword
	static void run(String tcId, String mode) {
		KeywordUtil.logInfo("=== ${tcId} | mode=${mode} ===")
		com.cellphones.PageKeywords.openBrowser()
		WebUI.maximizeWindow()

		try {
			switch (mode) {

				// CS01: trang Liên hệ
				case 'contact_load':
					PK.openPage(CONTACT)
					PK.check(!PK.hasSystemError(), 'Trang Liên hệ báo lỗi hệ thống')
					PK.check(WebUI.getUrl().contains('lien-he'), 'URL không phải trang Liên hệ: ' + WebUI.getUrl())
					PK.checkGroups(PK.pageText(), [['liên hệ', 'hotline', 'hỗ trợ']], 'Trang Liên hệ')
					break

				// CS02: hotline mua hàng, bảo hành, kỹ thuật
				case 'hotline_sales_tech':
					PK.openPage(CONTACT)
					String t1 = PK.pageText()
					Set<String> h1 = PK.hotlines(t1)
					PK.check(h1.contains('18002097'), "Không thấy hotline 1800.2097, các số tìm được: ${h1}")
					PK.check(PK.matches(t1, /7\s*[h:]\s*30.{0,15}22\s*[h:]\s*00/), 'Không thấy giờ làm việc 7h30 - 22h00')
					PK.checkGroups(t1, [['mua hàng', 'bảo hành'], ['kỹ thuật']], 'Hotline mua hàng, bảo hành, kỹ thuật')
					break

				// CS03: hotline khiếu nại
				case 'hotline_complaint':
					PK.openPage(CONTACT)
					String t2 = PK.pageText()
					Set<String> h2 = PK.hotlines(t2)
					PK.check(h2.contains('18002063'), "Không thấy hotline khiếu nại 1800.2063, các số tìm được: ${h2}")
					PK.check(PK.matches(t2, /8\s*[h:]\s*00.{0,15}21\s*[h:]\s*30/), 'Không thấy giờ làm việc 8h00 - 21h30')
					PK.checkGroups(t2, [['khiếu nại']], 'Hotline khiếu nại')
					break

				// CS04: email chăm sóc khách hàng
				case 'email':
					PK.openPage(CONTACT)
					PK.checkGroups(PK.pageText(), [['cskh@cellphones.com.vn']], 'Email chăm sóc khách hàng')
					break

				// CS05: form Hỏi và đáp
				case 'qa_form':
					PK.openPage(CONTACT)
					PK.checkGroups(PK.pageText(), [['gửi câu hỏi'], ['phản hồi', 'trả lời']], 'Form Hỏi và đáp')
					break

				// CS06: trang chính sách đổi trả
				case 'policy_load':
					PK.openPage(POLICY)
					PK.check(!PK.hasSystemError(), 'Trang chính sách đổi trả báo lỗi hệ thống')
					PK.checkGroups(PK.pageText(), [['hủy giao dịch', 'huỷ giao dịch', 'hủy đơn', 'huỷ đơn'], ['đổi trả', 'đổi/trả', 'đổi, trả', 'trả hàng']], 'Trang chính sách đổi trả')
					break

				// CS07: bảng thời hạn đổi trả có đủ nhóm sản phẩm
				case 'policy_table':
					PK.openPage(POLICY)
					PK.checkGroups(PK.pageText(), [['điện thoại'], ['apple watch'], ['samsung watch'], ['laptop'], ['phụ kiện'], ['bảo hành mở rộng', 'bhmr']],
						'Bảng thời hạn đổi trả')
					break

				// CS08: thời gian hoàn tiền
				case 'refund_time':
					PK.openPage(POLICY)
					PK.checkGroups(PK.pageText(), [['24 giờ', '24h', '24 tiếng'], ['7 ngày'], ['14 ngày'], ['zalopay']], 'Thời gian hoàn tiền')
					break

				// CS09: hotline nhất quán giữa các trang
				case 'hotline_consistent':
					List<String> problems = []
					[CONTACT, POLICY, WARRANTY].each { String p ->
						PK.openPage(p)
						Set<String> hl = PK.hotlines(PK.pageText())
						['18002097', '18002063'].each { String need ->
							if (!hl.contains(need)) {
								problems.add("${p} thiếu ${need} (có: ${hl})")
							}
						}
					}
					PK.check(problems.isEmpty(), 'Hotline không nhất quán giữa các trang: ' + problems.join('; '))
					break

				// CS10: trang bảo hành mở rộng
				case 'warranty_load':
					PK.openPage(WARRANTY)
					PK.check(!PK.hasSystemError(), 'Trang bảo hành mở rộng báo lỗi hệ thống')
					PK.checkGroups(PK.pageText(), [['1 đổi 1'], ['vip'], ['s24'], ['rơi', 'vỡ', 'nước']], 'Trang bảo hành mở rộng')
					break

				// CS11: bảng phí có dữ liệu
				case 'warranty_fee_table':
					PK.openPage(WARRANTY)
					int amounts = 0
					def fm = (PK.pageText() =~ /\d{1,3}(?:[.,]\d{3})+/)
					while (fm.find()) { amounts++ }
					PK.check(amounts >= 30, "Bảng phí bảo hành mở rộng có quá ít mức phí (tìm thấy ${amounts}, cần từ 30)")
					break

				// CS12: danh sách cửa hàng
				case 'store_load':
					PK.openPage(STORES)
					PK.check(!PK.hasSystemError(), 'Trang cửa hàng báo lỗi hệ thống')
					String t3 = PK.pageText()
					PK.checkGroups(t3, [['cửa hàng']], 'Trang danh sách cửa hàng')
					PK.check(PK.matches(t3, /8\s*[h:]\s*00.{0,10}22\s*[h:]\s*00/), 'Không thấy giờ mở cửa 8h00 đến 22h00')
					break

				// CS13: số lượng cửa hàng nhất quán
				case 'store_count':
					PK.openPage(STORES)
					String t4 = PK.pageText()
					def c1 = (t4 =~ /có\s+(\d+)\s+cửa hàng/)
					def c2 = (t4 =~ /danh sách\s+(\d+)\s+cửa hàng/)
					boolean f1 = c1.find()
					boolean f2 = c2.find()
					if (!f1 || !f2) {
						KeywordUtil.markWarning('Không đọc được số lượng cửa hàng (câu "Có N cửa hàng" hoặc "Danh sách N cửa hàng"), có thể trang đã đổi cách ghi. Kiểm tra thủ công.')
						break
					}
					String n1 = c1.group(1)
					String n2 = c2.group(1)
					PK.check(n1 == n2, "Số cửa hàng không nhất quán: 'Có ${n1} cửa hàng' nhưng 'Danh sách ${n2} cửa hàng'")
					break

				// CS14: liên kết "Cửa hàng gần bạn" trên trang chủ
				case 'store_link':
					PK.openPage('/')
					PK.check(PK.clickAnchor(['dia-chi-cua-hang'], ['cửa hàng gần', 'tìm cửa hàng']), 'Không tìm thấy liên kết cửa hàng trên trang chủ')
					PK.check(WebUI.getUrl().contains('dia-chi-cua-hang'), 'Chưa chuyển sang trang địa chỉ cửa hàng: ' + WebUI.getUrl())
					PK.check(!PK.hasSystemError(), 'Trang địa chỉ cửa hàng báo lỗi hệ thống')
					break

				// CS15: đường dẫn hỗ trợ không tồn tại
				case 'bad_url':
					PK.openPage('/lien-he-khong-ton-tai-xyz')
					PK.check(!PK.hasSystemError(), 'Lộ lỗi hệ thống khi truy cập đường dẫn không tồn tại')
					PK.check(WebUI.getUrl().startsWith(PK.BASE_URL), 'Bị chuyển ra ngoài website: ' + WebUI.getUrl())
					PK.check(PK.pageText().length() > 50, 'Trang trống khi truy cập đường dẫn không tồn tại')
					break

				// CS16: nút Back
				case 'back':
					PK.openPage(CONTACT)
					PK.check(PK.clickAnchor(['dia-chi-cua-hang'], ['cửa hàng gần', 'tìm cửa hàng']), 'Không tìm thấy liên kết cửa hàng trên trang Liên hệ')
					PK.check(WebUI.getUrl().contains('dia-chi-cua-hang'), 'Chưa chuyển sang trang địa chỉ cửa hàng: ' + WebUI.getUrl())
					WebUI.back()
					WebUI.waitForPageLoad(30)
					WebUI.delay(2)
					PK.check(WebUI.getUrl().contains('lien-he'), 'Back không quay về trang Liên hệ: ' + WebUI.getUrl())
					PK.check(!PK.hasSystemError(), 'Sau khi Back trang báo lỗi hệ thống')
					break

				// CS17: liên kết trang Liên hệ không lỗi
				case 'contact_links_ok':
					PK.openPage(CONTACT)
					List<String> bad1 = PK.badLinks([], 25)
					PK.check(bad1.isEmpty(), 'Có liên kết lỗi: ' + bad1.join('; '))
					break

				// CS18: tiêu đề tab trang Liên hệ
				case 'title':
					PK.openPage(CONTACT)
					String title = PK.pageTitle()
					PK.check(title.contains('liên hệ'), "Tiêu đề tab không nêu liên hệ: '${title}'")
					break

				// CS19: tải lại trang Liên hệ
				case 'refresh':
					PK.openPage(CONTACT)
					WebUI.refresh()
					WebUI.waitForPageLoad(30)
					WebUI.delay(2)
					PK.check(WebUI.getUrl().contains('lien-he'), 'Sau Refresh URL đổi: ' + WebUI.getUrl())
					PK.check(!PK.hasSystemError(), 'Sau Refresh trang báo lỗi hệ thống')
					PK.check(PK.hotlines(PK.pageText()).size() > 0, 'Sau Refresh không thấy hotline 1800')
					break

				// CS20: trang Liên hệ trên điện thoại
				case 'contact_mobile':
					WebUI.setViewPortSize(375, 812)
					PK.openPage(CONTACT)
					PK.check(!PK.overflowsHorizontally(), 'Trang Liên hệ bị cuộn ngang trên màn hình 375px')
					PK.check(PK.hotlines(PK.pageText()).size() > 0, 'Không thấy hotline 1800 trên điện thoại')
					break

				// CS21: liên kết trang chính sách không lỗi
				case 'policy_links_ok':
					PK.openPage(POLICY)
					List<String> bad2 = PK.badLinks([], 25)
					PK.check(bad2.isEmpty(), 'Có liên kết lỗi: ' + bad2.join('; '))
					break

				// CS22: trang cửa hàng trên điện thoại
				case 'store_mobile':
					WebUI.setViewPortSize(375, 812)
					PK.openPage(STORES)
					PK.check(!PK.overflowsHorizontally(), 'Trang cửa hàng bị cuộn ngang trên màn hình 375px')
					PK.checkGroups(PK.pageText(), [['cửa hàng']], 'Trang cửa hàng trên điện thoại')
					break

				default:
					KeywordUtil.markFailedAndStop("mode không hợp lệ: ${mode}")
			}
		} finally {
			PK.snap(tcId)
			WebUI.closeBrowser()
		}
	}
}
