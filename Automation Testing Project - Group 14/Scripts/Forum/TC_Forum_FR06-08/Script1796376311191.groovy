import static com.kms.katalon.core.checkpoint.CheckpointFactory.findCheckpoint
import static com.kms.katalon.core.testcase.TestCaseFactory.findTestCase
import static com.kms.katalon.core.testdata.TestDataFactory.findTestData
import static com.kms.katalon.core.testobject.ObjectRepository.findTestObject
import static com.kms.katalon.core.testobject.ObjectRepository.findWindowsObject
import com.kms.katalon.core.checkpoint.Checkpoint as Checkpoint
import com.kms.katalon.core.cucumber.keyword.CucumberBuiltinKeywords as CucumberKW
import com.kms.katalon.core.llm.keyword.LlmKeywords as LLM
import com.kms.katalon.core.mobile.keyword.MobileBuiltInKeywords as Mobile
import com.kms.katalon.core.model.FailureHandling as FailureHandling
import com.kms.katalon.core.testcase.TestCase as TestCase
import com.kms.katalon.core.testdata.TestData as TestData
import com.kms.katalon.core.testng.keyword.TestNGBuiltinKeywords as TestNGKW
import com.kms.katalon.core.testobject.TestObject as TestObject
import com.kms.katalon.core.webservice.keyword.WSBuiltInKeywords as WS
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI
import com.kms.katalon.core.windows.keyword.WindowsBuiltinKeywords as Windows
import internal.GlobalVariable as GlobalVariable

import org.openqa.selenium.Keys as Keys

import com.cellphones.forum.ForumHelper as H
import com.cellphones.forum.ForumDataInput as D
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI

// FR06, FR07, FR08 - Nút [Xem thêm] của các khối Thủ thuật / Góc Chọn & Mua / S-Games
// Data-driven: lặp qua D.MORE_BUTTONS = [[tên khối, đường dẫn đích], ...]
List<String> failures = []

D.MORE_BUTTONS.each { List<String> row ->
	String block = row[0]
	String expectedPath = row[1]
	println("=== Kiểm tra khối: " + block + " -> " + expectedPath)
	try {
		H.openHome()
		def btn = H.firstLinkAfterHeading(block, "more")
		H.check(btn != null, "Khối '" + block + "' có nút [Xem thêm]")

		H.clickEl(btn)

		H.check(WebUI.getUrl().contains(expectedPath), "Chuyển đến " + expectedPath + " (thực tế: " + WebUI.getUrl() + ")")
		H.check(H.articleLinkCount() > 0, "Trang chuyên mục có danh sách bài viết")
		H.check(!H.containsError(H.pageText()), "Không báo lỗi hệ thống")
	} catch (Throwable t) {
		failures.add(block + ": " + t.getMessage())
	} finally {
		try { WebUI.closeBrowser() } catch (Throwable ignore) { }
	}
}

// chạy hết 3 dòng dữ liệu rồi mới báo kết quả chung
H.check(failures.isEmpty(), "Tất cả nút [Xem thêm] hoạt động. Lỗi: " + failures)
