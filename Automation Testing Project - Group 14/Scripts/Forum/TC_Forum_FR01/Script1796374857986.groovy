import com.cellphones.forum.ForumHelper as H
import com.cellphones.forum.ForumDataInput as D
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI

// FR01 - Hiển thị trang chủ Sforum
H.openHome()

H.check(H.cleanUrl(WebUI.getUrl()).startsWith(D.BASE), "URL thuộc " + D.BASE + " (thực tế: " + WebUI.getUrl() + ")")
H.check(WebUI.getWindowTitle().toLowerCase().contains("sforum"), "Tiêu đề tab có cụm 'Sforum' (thực tế: " + WebUI.getWindowTitle() + ")")
H.check(H.logo() != null, "Hiển thị logo Sforum")
String title = WebUI.getWindowTitle().toLowerCase()
H.check(title.contains("sforum") && title.contains("tin tức công nghệ"),
        "Tiêu đề tab chứa 'Tin tức công nghệ' và 'Sforum' (thực tế: " + WebUI.getWindowTitle() + ")")
H.check(!H.containsError(H.pageText()), "Trang không báo lỗi hệ thống")
