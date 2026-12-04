package com.cellphones.forum

import static com.kms.katalon.core.checkpoint.CheckpointFactory.findCheckpoint
import static com.kms.katalon.core.testcase.TestCaseFactory.findTestCase
import static com.kms.katalon.core.testdata.TestDataFactory.findTestData
import static com.kms.katalon.core.testobject.ObjectRepository.findTestObject
import static com.kms.katalon.core.testobject.ObjectRepository.findWindowsObject

import com.kms.katalon.core.annotation.Keyword
import com.kms.katalon.core.checkpoint.Checkpoint
import com.kms.katalon.core.cucumber.keyword.CucumberBuiltinKeywords as CucumberKW
import com.kms.katalon.core.llm.keyword.LlmKeywords as LLM
import com.kms.katalon.core.mobile.keyword.MobileBuiltInKeywords as Mobile
import com.kms.katalon.core.model.FailureHandling
import com.kms.katalon.core.testcase.TestCase
import com.kms.katalon.core.testdata.TestData
import com.kms.katalon.core.testobject.TestObject
import com.kms.katalon.core.webservice.keyword.WSBuiltInKeywords as WS
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI
import com.kms.katalon.core.windows.keyword.WindowsBuiltinKeywords as Windows

import internal.GlobalVariable

public class ForumDataInput {
	static final String BASE = "https://cellphones.com.vn/sforum"
	
		// Bài viết dùng làm dữ liệu test (FR09, FR13, FR14)
		static final String ARTICLE_URL = BASE + "/tren-tay-iphone-duo"
		static final String AUTHOR_NAME = "Jay Nguyen"
		static final String ARTICLE_TITLE_KEYWORD = "iPhone Duo"
	
		// Dữ liệu cho test case âm tính (FR24)
		static final String BAD_ARTICLE_URL = BASE + "/bai-viet-khong-ton-tai-xyz"
	
		// FR02: các khối nội dung phải có trên trang chủ (so sánh không phân biệt hoa/thường)
		static final List<String> HOME_SECTIONS = [
			"Chủ đề hot", "Nổi bật nhất", "Xem nhiều tuần qua", "Tin tức mới nhất",
			"Góc Chọn & Mua", "Xu hướng AI", "S-Games", "Thủ thuật - Mẹo hay", "Sự kiện"
		]
	
		// FR06, FR07, FR08: [tên khối, đường dẫn trang đích]
		static final List<List<String>> MORE_BUTTONS = [
			["Thủ thuật - Mẹo hay", "/sforum/thu-thuat"],
			["Góc Chọn & Mua",      "/sforum/tu-van"],
			["S-Games",             "/sforum/s-games"]
		]
	
		// FR24: các từ khoá lộ lỗi hệ thống không được xuất hiện trên trang
		static final List<String> ERROR_KEYWORDS = [
			"exception", "stack trace", "stacktrace", "sql syntax", "fatal error", "traceback", "nullpointer"
		]
	
		// FR29: giả lập điện thoại
		static final int MOBILE_WIDTH = 375
		static final int MOBILE_HEIGHT = 812
}
