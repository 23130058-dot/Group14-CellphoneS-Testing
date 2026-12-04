import com.cellphones.compare.CompareHelper as H
import com.cellphones.compare.CompareDataInput as D
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI

// Compare-10 - Tìm sản phẩm bằng từ khóa không có kết quả
H.openPage(D.COMPARE_URL)
Thread.sleep(3000)
int before = H.emptySlots()
println("Số ô trống ban đầu: " + before)

def input = H.typeInSearch(D.NO_RESULT_KEYWORD)
H.check(input.getAttribute("value") == D.NO_RESULT_KEYWORD, "Từ khóa hiển thị đúng trong ô tìm kiếm")

Thread.sleep(3000)   // chờ website tìm kiếm xong

// đếm số sản phẩm có thể chọn (link "+ Chọn để so sánh")
int results = ((Number) H.js("var n=0, as=document.querySelectorAll('a,button'); for(var i=0;i<as.length;i++){ if(visible(as[i]) && norm(as[i].textContent).indexOf('chọn để so sánh')>=0) n++; } return n;")).intValue()
H.check(results == 0, "Danh sách kết quả trống, không có sản phẩm nào để chọn (thực tế: " + results + " sản phẩm)")
H.check(H.emptySlots() == before, "Không có sản phẩm nào được thêm vào ô so sánh (ô trống: " + H.emptySlots() + "/" + before + ")")