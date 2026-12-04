import com.cellphones.forum.ForumHelper as H
import com.cellphones.forum.ForumDataInput as D
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI

// FR02 - Hiển thị các khối nội dung chính trên trang chủ
H.openHome()

String text = H.pageText()          // đã chuyển về chữ thường nên không phân biệt hoa/thường
List<String> missing = []
D.HOME_SECTIONS.each { String name ->
    if (!text.contains(name.toLowerCase())) {
        missing.add(name)
    }
}
H.check(missing.isEmpty(), "Hiển thị đủ " + D.HOME_SECTIONS.size() + " khối. Khối bị thiếu: " + missing)
