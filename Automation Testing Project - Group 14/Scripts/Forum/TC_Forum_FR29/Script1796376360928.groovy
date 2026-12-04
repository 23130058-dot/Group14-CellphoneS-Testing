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

// FR29 - Trang chủ Sforum trên màn hình điện thoại (375x812) không bị tràn ngang
try {
	H.openMobileBrowser()                       // Chrome mobile emulation 375x812
} catch (Throwable t) {
	println("Không bật được mobile emulation, dùng setViewPortSize: " + t.getMessage())
	WebUI.openBrowser("")
	WebUI.setViewPortSize(D.MOBILE_WIDTH, D.MOBILE_HEIGHT)
}
WebUI.navigateToUrl(D.BASE)
WebUI.waitForPageLoad(30)
H.scrollThrough()

List info = H.scrollInfo()
long scrollWidth = ((Number) info[0]).longValue()
long innerWidth = ((Number) info[1]).longValue()
println("scrollWidth=" + scrollWidth + ", innerWidth=" + innerWidth)

H.check(innerWidth <= 500, "Cửa sổ đã ở kích thước điện thoại (innerWidth=" + innerWidth + ")")
H.check(scrollWidth <= innerWidth + 1, "Trang không bị cuộn ngang (scrollWidth=" + scrollWidth + " <= innerWidth=" + innerWidth + ")")
H.check(H.logo() != null, "Vẫn hiển thị logo Sforum")
H.check(H.articleLinkCount() > 0, "Vẫn hiển thị danh sách bài viết")