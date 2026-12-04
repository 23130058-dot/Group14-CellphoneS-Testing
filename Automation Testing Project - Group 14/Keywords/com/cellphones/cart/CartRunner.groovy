package com.cellphones.cart

import org.openqa.selenium.WebDriver
import org.openqa.selenium.WebElement
import org.openqa.selenium.interactions.Actions

import com.cellphones.PageKeywords as PK
import com.kms.katalon.core.annotation.Keyword
import com.kms.katalon.core.configuration.RunConfiguration
import com.kms.katalon.core.util.KeywordUtil
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI

import com.cellphones.cart.CartConfig as C
import com.cellphones.cart.CartKeywords as K
import com.cellphones.cart.CartLocators as L

/**
 * Chạy 1 test case tự động của chức năng "Giỏ hàng" - CellphoneS - Nhóm 14
 * Nguồn: sheet "Cart" (Group14_23130362_NguyenThanhTu.xlsx), ID [Cart-1] .. [Cart-26]
 * Mỗi test case Cart-05 .. Cart-26 chỉ gọi CartRunner.run('Cart-xx'). Cart-01 .. Cart-04 viết riêng (đã có sẵn).
 * Dữ liệu (tài khoản, URL sản phẩm, mã giảm giá) lấy từ CartConfig; xpath lấy từ CartLocators.
 */
public class CartRunner {

	@Keyword
	static void run(String tcId) {
		String n = tcId.replaceAll('[^0-9]', '')
		KeywordUtil.logInfo("=== ${tcId} ===")
		boolean profile = (n == '05')
		if (profile) openProfileBrowser() else K.startBrowser()
		try {
			CartRunner."c${n}"()
		} finally {
			if (profile) K.resetBrowserArgs()
			K.stopBrowser()
		}
	}

	// ------------------------------------------------------------------ tiện ích
	/** Đăng nhập, dọn giỏ, thêm `qty` sản phẩm url rồi mở trang giỏ hàng. */
	static String prep(String url, int qty = 1) {
		K.loginViaHeader()
		K.resetCart()
		String name = K.addProduct(url, qty)
		K.openCartPage()
		K.check(K.findRowByName(name) > 0, "Precondition: giỏ có sản phẩm ${name}")
		return name
	}

	/** Precondition chung Cart-14..18: popup B2B đang hiển thị. Trả về số lượng tối đa. */
	static int prepB2B() {
		prep(C.PRODUCT_LIMIT_URL, 1)
		int max = K.increaseUntilLimit(1)
		K.check(K.isB2BVisible(), 'Precondition: popup B2B đang hiển thị')
		return max
	}

	/** Mở Chrome có profile cố định (giữ cookie khi đóng/mở lại) + chặn popup quyền. */
	static void openProfileBrowser() {
		RunConfiguration.setWebDriverPreferencesProperty('args', ['user-data-dir=' + C.PROFILE_DIR, '--disable-notifications', '--no-default-browser-check'])
		WebUI.openBrowser('')
		PK.denyPermissions()
		WebUI.maximizeWindow()
		WebUI.navigateToUrl(C.BASE_URL)
		WebUI.waitForPageLoad(C.TIMEOUT)
		K.pause(2)
	}

	static void typeVoucher(String code) {
		WebUI.setText(K.xp(L.VOUCHER_INPUT), code)
		K.check((WebUI.getAttribute(K.xp(L.VOUCHER_INPUT), 'value') ?: '').length() > 0, "Chuỗi mã hiển thị trong ô input: ${code.take(20)}")
	}

	static void voucherError(String code, String msg) {
		prep(C.PRODUCT_A_URL, 1)
		long sub = K.getGrandTotal()
		typeVoucher(code)
		K.click(L.VOUCHER_APPLY)
		K.pause()
		K.checkText(msg, 'Báo lỗi mã giảm giá')
		K.checkEq(K.getGrandTotal(), sub, 'Tổng tiền giữ nguyên')
	}

	// ------------------------------------------------------------------ Cart-05 .. Cart-06: phiên đăng nhập
	static void c05() {
		K.loginViaHeader()
		K.resetCart()
		String name = K.addProduct(C.PRODUCT_A_URL)
		K.stopBrowser()                                   // 1. đóng toàn bộ trình duyệt
		openProfileBrowser()                              // 2. mở lại, vào cellphones.com.vn
		K.check(K.isLoggedIn(), 'Bước 2: vẫn còn đăng nhập (session persistent)')
		K.clickHeaderCart()                               // 3. vào Giỏ hàng
		K.check(K.findRowByName(name) > 0, "Bước 3: giỏ hàng còn sản phẩm cũ: ${name}")
	}

	static void c06() {
		K.loginViaHeader()
		K.resetCart()
		String name = K.addProduct(C.PRODUCT_A_URL)
		K.openCartPage()
		int i1 = K.findRowByName(name)
		int qty1 = K.getQty(i1)
		long price1 = K.getUnitPrice(i1)
		WebDriver d1 = K.driver()
		WebDriver d2 = K.openSecondBrowser()               // trình duyệt 2 (phiên sạch)
		try {
			K.loginViaHeader()
			K.openCartPage()
			int i2 = K.findRowByName(name)
			K.check(i2 > 0, "Trình duyệt 2 hiển thị sản phẩm: ${name}")
			K.checkEq(K.getQty(i2), qty1, 'Số lượng khớp trình duyệt 1')
			K.checkEq(K.getUnitPrice(i2), price1, 'Giá khớp trình duyệt 1')
		} finally {
			try { d2.quit() } catch (Exception e) { }
			K.switchTo(d1)
		}
	}

	// ------------------------------------------------------------------ Cart-07 .. Cart-08: thêm sản phẩm
	static void c07() {
		K.loginViaHeader()
		K.resetCart()
		K.openProduct(C.PRODUCT_VARIANT_URL)
		String name = K.getProductName()
		K.selectVariant(C.COLOR)
		K.selectVariant(C.CAPACITY)
		K.clickAddToCart()
		K.openCartPage()
		int i = K.findRowByName(name)
		K.check(i > 0, "Giỏ hàng có sản phẩm vừa thêm: ${name}")
		K.check(K.isRowImageDisplayed(i), 'Hiển thị hình ảnh sản phẩm')
		K.check(K.getUnitPrice(i) > 0, 'Hiển thị giá tiền')
		String row = K.getRowText(i).toLowerCase()
		K.check(row.contains(C.COLOR.toLowerCase()), "Hiển thị màu sắc ${C.COLOR}")
		K.check(row.contains(C.CAPACITY.toLowerCase()), "Hiển thị dung lượng ${C.CAPACITY}")
	}

	static void c08() {
		String name = prep(C.PRODUCT_A_URL, 1)
		K.checkEq(K.rowCount(), 1, 'Bước 1: giỏ có đúng 1 dòng')
		K.checkEq(K.getQty(1), 1, 'Bước 1: số lượng = 1')
		K.openProduct(C.PRODUCT_A_URL)
		K.clickAddToCart()
		if (!WebUI.verifyTextPresent(C.MSG_ADDED, false, com.kms.katalon.core.model.FailureHandling.OPTIONAL)) {
			KeywordUtil.markWarning("Bước 2: không thấy thông báo '${C.MSG_ADDED}' (có thể đã tự ẩn)")
		}
		K.openCartPage()
		K.checkEq(K.rowCount(), 1, 'Bước 3: vẫn chỉ 1 dòng')
		K.checkEq(K.getQty(K.findRowByName(name)), 2, 'Bước 3: số lượng tăng từ 1 lên 2')
	}

	// ------------------------------------------------------------------ Cart-09 .. Cart-13: sửa / xóa
	static void c09() {
		K.loginViaHeader()
		K.resetCart()
		String nameA = K.addProduct(C.PRODUCT_A_URL)
		String nameB = K.addProduct(C.PRODUCT_B_URL)
		K.openCartPage()
		K.checkEq(K.rowCount(), 2, 'Precondition: giỏ có 2 sản phẩm A và B')
		long total0 = K.getGrandTotal()
		int ia = K.findRowByName(nameA)
		long lineA = K.getUnitPrice(ia) * K.getQty(ia)
		K.clickTrash(ia)
		K.checkEq(K.findRowByName(nameA), 0, 'Sản phẩm A biến mất khỏi giỏ')
		K.check(K.findRowByName(nameB) > 0, 'Sản phẩm B giữ nguyên')
		K.checkEq(K.getGrandTotal(), total0 - lineA, 'Tổng tiền giảm đúng giá sản phẩm A')
	}

	static void c10() {
		prep(C.PRODUCT_A_URL, 1)
		K.clickTrash(1)
		K.verifyEmptyCart()
	}

	static void c11() {
		prep(C.PRODUCT_A_URL, 2)
		K.checkEq(K.getQty(1), 2, 'Precondition: số lượng = 2')
		long unit = K.getUnitPrice(1)
		long total0 = K.getGrandTotal()
		K.clickPlus(1)
		K.checkEq(K.getQty(1), 3, 'Bước 1: số lượng đổi thành 3')
		K.checkEq(K.getGrandTotal(), total0 + unit, 'Bước 1: tổng đơn hàng tăng thêm 1 đơn giá')
		K.clickMinus(1)
		K.checkEq(K.getQty(1), 2, 'Bước 2: số lượng giảm về 2')
		K.checkEq(K.getGrandTotal(), total0, 'Bước 2: tổng đơn hàng về lại ban đầu')
	}

	static void c12() {
		prep(C.PRODUCT_A_URL, 1)
		K.checkEq(K.getQty(1), 1, 'Bước 2: số lượng = 1')
		K.check(K.hasTrash(1), 'Bước 3: nút bên trái số lượng là icon Thùng rác')
	}

	static void c13() {
		prep(C.PRODUCT_A_URL, 1)
		WebElement q = K.rowChild(1, L.ROW_QTY)
		try { q.click() } catch (Exception e) { }
		try { new Actions(K.driver()).doubleClick(q).perform() } catch (Exception e) { }
		try { q.sendKeys('9abc') } catch (Exception e) { KeywordUtil.logInfo('Ô số lượng chặn gõ phím: ' + e.message) }
		K.pause(1)
		K.checkEq(K.getQty(1), 1, 'Số lượng giữ nguyên sau khi gõ tay (read-only)')
	}

	// ------------------------------------------------------------------ Cart-14 .. Cart-18: popup B2B
	static void c14() {
		int max = prepB2B()
		K.checkText(C.MSG_B2B_TITLE, 'Popup B2B')
		K.checkText(C.MSG_B2B_MAX, 'Thông báo đạt mức tối đa')
		K.checkEq(K.getQty(1), max, 'Số lượng giữ nguyên ở mức tối đa')
	}

	static void c15() {
		int max = prepB2B()
		K.closeB2BByX()
		K.check(K.isAbsentNow(L.B2B_POPUP), 'Đóng popup bằng nút [X]')
		K.checkEq(K.getQty(1), max, 'Số lượng giữ nguyên mức tối đa sau khi đóng')
		K.clickPlus(1)                                       // mở lại popup để thử phím Esc
		K.check(K.isB2BVisible(), 'Popup B2B hiện lại')
		K.closeB2BByEsc()
		K.check(K.isAbsentNow(L.B2B_POPUP), 'Đóng popup bằng phím Esc')
	}

	static void c16() {
		prepB2B()
		K.click(L.B2B_SUBMIT)
		K.pause(1)
		K.checkText(C.MSG_B2B_REQUIRED, 'Thông báo bắt buộc nhập')
		K.check(K.isB2BVisible(), 'Popup giữ nguyên, form không gửi đi')
		K.checkEq(WebUI.getAttribute(K.xp(L.B2B_COMPANY), 'value'), '', 'Ô Tên công ty vẫn trống')
	}

	/** Gửi form thật lên CellphoneS (dữ liệu giả) + reCAPTCHA cần tự giải trong CAPTCHA_MANUAL_WAIT_SEC giây. */
	static void c17() {
		prepB2B()
		K.fillB2BForm(C.B2B_COMPANY, C.B2B_NAME, C.B2B_PHONE, C.B2B_EMAIL)
		K.checkEq(WebUI.getAttribute(K.xp(L.B2B_COMPANY), 'value'), C.B2B_COMPANY, 'Tên công ty hiển thị đúng')
		K.tickRecaptchaOrWaitManual()
		K.click(L.B2B_SUBMIT)
		K.pause(3)
		K.checkText(C.MSG_B2B_SUCCESS, 'Thông báo gửi thành công')
		K.check(K.isAbsentNow(L.B2B_POPUP), 'Popup tự động đóng')
	}

	static void c18() {
		prepB2B()
		String evil = ('A' * 500) + '<script>alert(1)</script>'
		WebUI.setText(K.xp(L.B2B_NAME), evil)
		String v = WebUI.getAttribute(K.xp(L.B2B_NAME), 'value') ?: ''
		K.check(v.length() < evil.length(), "Ô Tên cắt chuỗi theo maxLength | độ dài còn ${v.length()}/${evil.length()}")
		K.check(!K.isAlertPresent(), 'Script không được thực thi (không có alert)')
		K.check(!K.hasHorizontalOverflow(), 'Giao diện không vỡ layout')
		K.check(K.isB2BVisible(), 'Popup vẫn hiển thị bình thường')
	}

	// ------------------------------------------------------------------ Cart-19 .. Cart-20: đổi icon Thùng rác <-> [-]
	static void c19() {
		prep(C.PRODUCT_A_URL, 1)
		K.check(K.hasTrash(1), 'Precondition: nút giảm là Thùng rác')
		K.clickPlus(1)
		K.checkEq(K.getQty(1), 2, 'Số lượng tăng từ 1 lên 2')
		K.check(K.hasMinus(1), 'Nút giảm chuyển sang dấu trừ [-]')
		K.check(!K.hasTrash(1), 'Icon Thùng rác không còn')
	}

	static void c20() {
		String name = prep(C.PRODUCT_A_URL, 2)
		K.checkEq(K.getQty(1), 2, 'Precondition: số lượng = 2')
		K.check(K.hasMinus(1), 'Precondition: nút giảm là dấu trừ [-]')
		K.clickMinus(1)
		K.checkEq(K.getQty(1), 1, 'Số lượng giảm từ 2 về 1')
		K.check(K.findRowByName(name) > 0, 'Sản phẩm không bị xóa')
		K.check(K.hasTrash(1), 'Nút giảm chuyển sang Thùng rác')
	}

	// ------------------------------------------------------------------ Cart-21 .. Cart-26: mã giảm giá
	static void c21() {
		prep(C.PRODUCT_A_URL, 1)
		long sub = K.getGrandTotal()
		typeVoucher(C.VOUCHER_VALID)
		K.click(L.VOUCHER_APPLY)
		K.pause()
		K.checkText(C.MSG_VOUCHER_OK, 'Thông báo áp dụng thành công')
		long discount = K.parseMoney(WebUI.getText(K.xp(L.DISCOUNT_LINE)))
		K.checkEq(discount, C.VOUCHER_VALID_DISCOUNT, 'Dòng Giảm giá = 100.000đ')
		K.checkEq(K.getGrandTotal(), sub - C.VOUCHER_VALID_DISCOUNT, 'Tổng tiền giảm đúng 100.000đ')
	}

	static void c22() { voucherError(C.VOUCHER_INVALID, C.MSG_VOUCHER_INVALID) }

	static void c23() { voucherError(C.VOUCHER_EXPIRED, C.MSG_VOUCHER_EXPIRED) }

	static void c24() {
		prep(C.PRODUCT_A_URL, 1)
		long sub = K.getGrandTotal()
		K.applyVoucher(C.VOUCHER_VALID)
		K.check(K.getGrandTotal() < sub, 'Precondition: mã giảm giá đã áp dụng')
		K.removeVoucher()
		K.checkEq(K.getGrandTotal(), sub, 'Tổng tiền khôi phục về giá trị gốc')
	}

	static void c25() {
		if (C.PRODUCT_CHEAP_URL.contains('TODO')) {
			KeywordUtil.markFailedAndStop('Chưa cấu hình CartConfig.PRODUCT_CHEAP_URL (sản phẩm giá ~200k) cho Cart-25')
		}
		prep(C.PRODUCT_CHEAP_URL, 1)
		long sub = K.getGrandTotal()
		K.check(sub < 500000L, "Precondition: tổng tiền < 500k | thực tế ${sub}")
		typeVoucher(C.VOUCHER_MIN500K)
		K.click(L.VOUCHER_APPLY)
		K.pause()
		K.checkText(C.MSG_VOUCHER_MIN, 'Báo lỗi chưa đạt giá trị tối thiểu')
		K.checkEq(K.getGrandTotal(), sub, 'Tổng tiền giữ nguyên')
	}

	static void c26() {
		prep(C.PRODUCT_A_URL, 1)
		long sub = K.getGrandTotal()
		String evil = ('B' * 500) + '<script>alert(1)</script>'
		WebUI.setText(K.xp(L.VOUCHER_INPUT), evil)
		String v = WebUI.getAttribute(K.xp(L.VOUCHER_INPUT), 'value') ?: ''
		K.check(v.length() < evil.length(), "Ô mã giảm giá cắt chuỗi theo maxLength | còn ${v.length()}/${evil.length()}")
		K.click(L.VOUCHER_APPLY)
		K.pause()
		K.check(!K.isAlertPresent(), 'Script không được thực thi (không có alert)')
		K.check(!K.hasHorizontalOverflow(), 'Khung nhập liệu không vỡ layout')
		K.checkText('không hợp lệ', 'Báo lỗi mã không hợp lệ')
		K.checkEq(K.getGrandTotal(), sub, 'Tổng tiền giữ nguyên')
	}
}
