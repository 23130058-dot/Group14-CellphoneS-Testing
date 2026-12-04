import com.cellphones.compare.CompareHelper as H
import com.cellphones.compare.CompareDataInput as D
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI

// Compare-16 - Bảng thông số "Thông tin cơ bản" của sản phẩm
H.openPage(D.A_COMPARE_URL)
H.check(H.waitText(D.A_NAME, 10), "Hiển thị sản phẩm A")
H.scrollThrough()

String text = H.pageText()
H.check(text.contains(D.SPEC_TABLE_TITLE.toLowerCase()), "Hiển thị bảng '" + D.SPEC_TABLE_TITLE + "'")

List<String> missing = []
D.SPEC_ROWS.each { String row ->
	if (!text.contains(row.toLowerCase())) {
		missing.add(row)
	}
}
H.check(missing.isEmpty(), "Bảng có đủ " + D.SPEC_ROWS.size() + " dòng thông số. Dòng bị thiếu: " + missing)
