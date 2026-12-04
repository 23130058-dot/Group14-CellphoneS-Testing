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

// FR13 - Hiển thị trang chi tiết bài viết
H.openPage(D.ARTICLE_URL)

String h1 = H.getH1()
String text = H.pageText()

H.check(h1.length() > 0, "Có tiêu đề bài viết (H1): '" + h1 + "'")
H.check(text.contains(D.AUTHOR_NAME.toLowerCase()), "Hiển thị tên tác giả '" + D.AUTHOR_NAME + "'")
H.check(text.contains("cập nhật"), "Hiển thị ngày cập nhật")
H.check(H.imageCount() > 0, "Nội dung bài có hình ảnh")
H.check(WebUI.getWindowTitle().toLowerCase().contains(D.ARTICLE_TITLE_KEYWORD.toLowerCase()),
		"Tiêu đề tab có cụm '" + D.ARTICLE_TITLE_KEYWORD + "' (thực tế: " + WebUI.getWindowTitle() + ")")
H.check(!H.containsError(text), "Không báo lỗi hệ thống")
