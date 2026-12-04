import com.cellphones.compare.CompareHelper as H
import com.cellphones.compare.CompareDataInput as D
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI

// Compare-6 - Tìm và thêm sản phẩm thứ 2 vào so sánh
H.openPage(D.A_COMPARE_URL)
H.check(H.waitText(D.A_NAME, 10), "Sản phẩm A đã ở trang So sánh")
int before = H.emptySlots()
println("Số ô trống trước khi thêm: " + before)

def input = H.typeInSearch(D.B_KEYWORD)
H.check(input.getAttribute("value") == D.B_KEYWORD, "Từ khóa hiển thị đúng trong ô tìm kiếm")

// chờ danh sách kết quả, lấy link "+ Chọn để so sánh" của sản phẩm B
def item = null
for (int i = 0; i < 16 && item == null; i++) {
    Thread.sleep(500)
    item = H.chooseLink(D.B_KEYWORD)
}
H.check(item != null, "Hiển thị danh sách sản phẩm chứa '" + D.B_KEYWORD + "'")
H.clickEl(item)

// chờ tối đa 10 giây cho B được thêm vào ô trống
boolean added = false
for (int i = 0; i < 20 && !added; i++) {
    Thread.sleep(500)
    added = (H.emptySlots() == before - 1)
}
H.check(added, "Số ô trống giảm từ " + before + " còn " + (before - 1) + " (thực tế: " + H.emptySlots() + ")")
String text = H.pageText()
H.check(text.contains(D.A_NAME.toLowerCase()), "Sản phẩm A vẫn còn trên trang")
H.check(text.contains(D.B_KEYWORD.toLowerCase()), "Sản phẩm B '" + D.B_KEYWORD + "' đã được thêm")