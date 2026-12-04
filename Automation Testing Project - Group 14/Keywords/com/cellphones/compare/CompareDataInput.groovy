package com.cellphones.compare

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

class CompareDataInput {

    static final String BASE = "https://cellphones.com.vn"
    static final String COMPARE_URL = BASE + "/so-sanh"

    // Sản phẩm A
    static final String A_SLUG = "samsung-galaxy-watch-3-41mm"
    static final String A_NAME = "Đồng hồ thông minh Samsung Galaxy Watch 3 viền thép 41mm"
    static final String A_DETAIL_URL = BASE + "/" + A_SLUG + ".html"
    static final String A_COMPARE_URL = COMPARE_URL + "/" + A_SLUG

    // Sản phẩm B (thêm bằng ô tìm kiếm)
    static final String B_KEYWORD = "Apple Watch Series 12"

    // Dữ liệu âm tính
    static final String BAD_COMPARE_URL = COMPARE_URL + "/san-pham-khong-ton-tai-xyz"
    static final String NO_RESULT_KEYWORD = "zzzxxx123"
    static final String NO_RESULT_MESSAGE = "Không tìm được sản phẩm phù hợp"

    static final String EMPTY_SLOT_TEXT = "Thêm sản phẩm để so sánh"
    static final String PAGE_TITLE = "So sánh sản phẩm"

    // Các dòng của bảng "Thông tin cơ bản"
    static final String SPEC_TABLE_TITLE = "Thông tin cơ bản"
    static final List<String> SPEC_ROWS = [
        "Dung lượng RAM", "Bộ nhớ trong", "Công nghệ màn hình", "Kích thước màn hình",
        "Đường kính mặt", "Tương thích", "Thời lượng pin", "Hãng sản xuất"
    ]

    static final List<String> ERROR_KEYWORDS = [
        "exception", "stack trace", "stacktrace", "sql syntax", "fatal error", "traceback", "nullpointer"
    ]

    static final int MOBILE_WIDTH = 375
    static final int MOBILE_HEIGHT = 812
}
