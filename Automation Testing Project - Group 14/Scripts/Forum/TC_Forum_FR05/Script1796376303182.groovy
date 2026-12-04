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

import org.openqa.selenium.Keys as Keys
import com.cellphones.forum.ForumHelper as H
import com.cellphones.forum.ForumDataInput as D
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI

// FR05 - Click bài viết nổi bật mở đúng bài viết
H.openHome()

def link = H.firstLinkAfterHeading("Nổi bật nhất", "article")
H.check(link != null, "Tìm thấy bài đầu tiên trong khối 'Nổi bật nhất'")

String title = H.normText(H.titleOf(link))
println("Tiêu đề đã chọn: " + title)

H.clickEl(link)

H.check(WebUI.getUrl().startsWith(D.BASE + "/"), "Mở trang chi tiết bài viết, URL bắt đầu bằng " + D.BASE + "/ (thực tế: " + WebUI.getUrl() + ")")
String h1 = H.normText(H.getH1())
H.check(h1.length() > 0 && (h1.contains(title) || title.contains(h1)), "H1 '" + h1 + "' trùng tiêu đề đã chọn '" + title + "'")
H.check(!H.containsError(H.pageText()), "Không báo lỗi hệ thống")
