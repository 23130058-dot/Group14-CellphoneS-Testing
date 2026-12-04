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

// FR04 - Click chủ đề hot chuyển đến trang thẻ tương ứng
H.openHome()

def link = H.firstLinkAfterHeading("Chủ đề hot", "tag")
H.check(link != null, "Tìm thấy chủ đề đầu tiên trong khối 'Chủ đề hot'")

String topic = H.normText(H.titleOf(link)).replace("#", "").trim()
println("Chủ đề đã chọn: " + topic)

H.clickEl(link)

H.check(WebUI.getUrl().contains("/sforum/tag/"), "Chuyển sang trang thẻ, URL chứa /sforum/tag/ (thực tế: " + WebUI.getUrl() + ")")
String h1 = H.normText(H.getH1())
String tabTitle = H.normText(WebUI.getWindowTitle())
println("H1 = '" + h1 + "' | Tiêu đề tab = '" + tabTitle + "'")
H.check((h1.length() > 0 && (h1.contains(topic) || topic.contains(h1))) || tabTitle.contains(topic),
        "Trang thẻ hiển thị đúng chủ đề '" + topic + "' (H1: '" + h1 + "', tab: '" + tabTitle + "')")
H.check(!H.containsError(H.pageText()), "Không báo lỗi hệ thống")

