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

// FR14 - Breadcrumb hiển thị đúng và điều hướng được
H.openPage(D.ARTICLE_URL)

String bc = H.breadcrumbText()
H.check(bc.length() > 0, "Trang bài viết có breadcrumb")

int i1 = bc.indexOf("trang chủ")
int i2 = bc.indexOf("trên tay")
int i3 = bc.indexOf("di động")
H.check(i1 >= 0 && i2 > i1 && i3 > i2, "Breadcrumb gồm: Trang chủ > Trên tay > Di động (thực tế: '" + bc + "')")

def item = H.breadcrumbLink("Trên tay")
H.check(item != null, "Có liên kết 'Trên tay' trong breadcrumb")

H.clickEl(item)

H.check(WebUI.getUrl().contains("/sforum/tren-tay"), "Chuyển đến /sforum/tren-tay (thực tế: " + WebUI.getUrl() + ")")
H.check(!H.containsError(H.pageText()), "Không báo lỗi hệ thống")
