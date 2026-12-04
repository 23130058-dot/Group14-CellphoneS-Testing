# KẾ HOẠCH AUTOMATION TESTING
## Search, Thu cũ đổi mới và Hỗ trợ khách hàng

## 1. Mục tiêu

Xây dựng bộ kiểm thử tự động cho ba chức năng được giao trên website CellphoneS: **Tìm kiếm sản phẩm (Search)**, **Thu cũ đổi mới (Trade-in)** và **Hỗ trợ khách hàng (Support)**. Bộ kiểm thử tập trung vào các luồng người dùng nhìn thấy trên giao diện: tìm kiếm, điều hướng, nội dung hiển thị, liên kết, khả năng phản hồi trên màn hình điện thoại và xử lý đầu vào không hợp lệ.

Kế hoạch kế thừa cấu trúc trong project Group 14: Katalon Studio, Groovy, các suite `TS_Search`, `TS_TradeIn`, `TS_Support`, cùng các runner/keyword hiện có. Ba suite hiện có tổng cộng **63 test case**: Search 23, Trade-in 18 và Support 22.

## 2. Phạm vi và nguyên tắc

### Trong phạm vi tự động hóa

- Tải trang, kiểm tra URL, title và nội dung chính.
- Tìm kiếm sản phẩm, lọc kết quả, mở trang chi tiết và điều hướng giữa các trang.
- Kiểm tra thông tin hỗ trợ như hotline, email, giờ làm việc, chính sách, bảng phí và trang cửa hàng.
- Kiểm tra URL bất thường không làm lộ lỗi hệ thống hoặc đưa người dùng ra khỏi website.
- Kiểm tra một số giao diện ở viewport điện thoại 375 × 812.
- Lưu kết quả, log và ảnh màn hình theo từng lần chạy.

### Ngoài phạm vi tự động hóa hiện tại

- Không gửi câu hỏi, đăng ký nhận tin hoặc tạo yêu cầu hỗ trợ thực lên website.
- Không xác nhận giao dịch thu cũ/định giá thật. Những bước có thể tạo yêu cầu hoặc gửi dữ liệu khách hàng được kiểm thử thủ công.
- Không xem các kiểm tra đầu vào giống XSS/SQL là kiểm thử bảo mật đầy đủ. Chúng chỉ là kiểm tra UI cơ bản về alert, trang lỗi và URL.
- Không kiểm tra tính đúng đắn của dữ liệu nghiệp vụ ở backend hoặc database.

## 3. Công cụ Automation Testing

| Thành phần | Lựa chọn | Vai trò |
|---|---|---|
| IDE/framework | Katalon Studio | Quản lý project, test case, test suite, chạy test và tạo report |
| Ngôn ngữ | Groovy | Viết runner và custom keyword |
| Điều khiển browser | Katalon WebUI dựa trên Selenium WebDriver | Mở trang, nhập liệu, click, chờ và điều hướng |
| Browser mục tiêu | Google Chrome | Browser dùng cho các suite hiện tại |
| Định vị/kiểm tra DOM | CSS selector, JavaScript và nội dung trang | Tìm ô Search, đếm sản phẩm, đọc text, bấm một số liên kết |
| Báo kết quả | Katalon `KeywordUtil` | Ghi log, đánh dấu fail hoặc warning |
| Lưu minh chứng | Katalon screenshot và thư mục `Evidence` | Lưu ảnh giao diện theo mã test case |

Lý do chọn: project hiện tại đã được xây dựng bằng Katalon/Groovy và có sẵn custom keyword cùng suite riêng cho ba chức năng. Dùng cùng công cụ giúp tái sử dụng `PageKeywords`, `SearchKeywords`, cấu hình browser và cách tạo report.

## 4. Tổ chức Test Scripts

### Cấu trúc đề xuất

```text
Test Cases/
├── Search/       TC_Search_SP01 ... TC_Search_SP28
├── TradeIn/      TC_TradeIn_TI01 ... TC_TradeIn_TI18
└── Support/      TC_Support_CS01 ... TC_Support_CS22

Keywords/com/cellphones/
├── SearchKeywords.groovy
├── SearchRunner.groovy
├── TradeInRunner.groovy
├── SupportRunner.groovy
└── PageKeywords.groovy

Data Files/
├── search_data.csv
└── TestData_Search_Cellphones.xlsx

Test Suites/
├── TS_Search
├── TS_TradeIn
└── TS_Support

Evidence/       Ảnh chụp màn hình
Reports/        Log và report theo từng lần chạy
```

### Quy ước tổ chức

1. **Mỗi test case là một wrapper ngắn:** truyền `tcId` và `mode` vào runner. Với Search, wrapper truyền thêm từ khóa và token kỳ vọng.
2. **Runner điều phối kịch bản:** dùng `switch(mode)` để chọn luồng cần chạy. Ví dụ `valid`, `notfound`, `page_load`, `hotline`, `mobile`.
3. **Keyword thực hiện thao tác:** `SearchKeywords` quản lý ô tìm kiếm và sản phẩm; `PageKeywords` dùng chung cho mở trang, đọc nội dung, kiểm tra hotline/liên kết, viewport và screenshot.
4. **Mỗi chức năng có suite độc lập:** có thể chạy và xem kết quả Search, Trade-in hoặc Support riêng.
5. **Dọn dẹp browser trong `finally`:** chụp ảnh minh chứng và đóng browser kể cả khi một assertion thất bại.

Trong project, các test case Search riêng truyền dữ liệu trực tiếp cho `SearchRunner`. `Data Files/search_data.csv` cũng có bộ dữ liệu `tcId, keyword, token, mode` cho luồng chạy data-driven. Nên thống nhất một nguồn dữ liệu chính để tránh dữ liệu trong wrapper và CSV lệch nhau.

## 5. Test Cases tự động hóa

### 5.1 Search — Tìm kiếm sản phẩm

| ID | Test case/ý tưởng kiểm thử | Kỳ vọng chính | Ưu tiên |
|---|---|---|---|
| SP01 | Tìm bằng tên đầy đủ `iPhone 15` | Có sản phẩm liên quan và từ khóa xuất hiện | P1 |
| SP02 | Gửi tìm kiếm bằng nút kính lúp | Hiển thị trang kết quả hợp lệ | P1 |
| SP03 | Tìm từ khóa `Samsung` | Có sản phẩm và kết quả liên quan Samsung | P1 |
| SP04 | Tìm từ khóa `laptop` | Có sản phẩm laptop | P1 |
| SP05 | So sánh tìm kiếm chữ hoa/chữ thường | Hai truy vấn đều có kết quả; số lượng kết quả bằng nhau theo tiêu chí hiện tại | P2 |
| SP07 | Tìm `iPhone 15` có khoảng trắng đầu/cuối | Hệ thống xử lý khoảng trắng và vẫn trả kết quả | P2 |
| SP08 | Tìm với nhiều khoảng trắng giữa các từ | Kết quả vẫn được xử lý hợp lý | P2 |
| SP09 | Tìm `MacBook Air M2` | Có sản phẩm liên quan MacBook | P1 |
| SP10 | Tìm từ khóa một phần `ipho` | Có kết quả phù hợp với từ khóa một phần | P2 |
| SP13 | Tìm chuỗi không tồn tại `asdkjh123xyz` | Không có sản phẩm và có thông báo không tìm thấy | P1 |
| SP14 | Để trống từ khóa | Không có alert/trang lỗi ngoài dự kiến; vẫn ở website | P1 |
| SP15 | Chỉ nhập khoảng trắng | Không có lỗi hệ thống hoặc điều hướng ngoài website | P1 |
| SP16 | Nhập ký tự đặc biệt | Trang xử lý an toàn, không lỗi | P2 |
| SP17 | Nhập chuỗi giống thẻ script | Không xuất hiện alert ngoài dự kiến, không lỗi/trật domain | P2 |
| SP18 | Nhập chuỗi giống SQL injection | Không có lỗi/trật domain; ghi nhận giới hạn là kiểm tra UI | P2 |
| SP19 | Tìm từ khóa rất ngắn `a` | Trang phản hồi hợp lệ theo hành vi hiện tại | P2 |
| SP20 | Nhập từ khóa dài 255 ký tự | Không treo hoặc hiển thị trang lỗi | P2 |
| SP22 | Mở sản phẩm đầu tiên từ kết quả | URL đổi sang trang chi tiết và trang không lỗi | P1 |
| SP23 | Bấm “Xem thêm” | Số sản phẩm tăng; nếu site không có nút thì ghi warning để xem lại | P2 |
| SP24 | Kiểm tra từ khóa sau khi tìm | Từ khóa còn trong ô tìm kiếm hoặc trên trang | P2 |
| SP25 | Tìm kiếm tiếp từ trang chi tiết | Tìm được kết quả Samsung từ trang chi tiết | P2 |
| SP27 | Dùng nút Back của browser | Quay lại trang chủ, không có lỗi | P2 |
| SP28 | Tìm lần lượt nhiều từ khóa | Mỗi truy vấn có sản phẩm và token tương ứng | P2 |

**Dữ liệu chính:** từ khóa hợp lệ như `iPhone 15`, `Samsung`, `laptop`, `MacBook Air M2`; từ khóa không tồn tại; chuỗi rỗng/khoảng trắng; ký tự đặc biệt; chuỗi thử nghiệm an toàn cho robustness; từ khóa dài. Cột `token` chứa chữ cần xác nhận trong trang kết quả.

### 5.2 Trade-in — Thu cũ đổi mới

| ID | Test case/ý tưởng kiểm thử | Kỳ vọng chính | Ưu tiên |
|---|---|---|---|
| TI01 | Mở trang Thu cũ đổi mới | URL hợp lệ, có nội dung thu cũ/đổi mới/quy trình, không lỗi hệ thống | P1 |
| TI02 | Kiểm tra danh mục thiết bị | Có các nhóm iPhone, Samsung, MacBook, Xiaomi, laptop, iPad, đồng hồ, màn hình | P1 |
| TI03 | Mở trang thu cũ iPhone | URL và nội dung trang nhóm iPhone đúng | P1 |
| TI04 | Mở trang thu cũ Samsung | URL và nội dung trang nhóm Samsung đúng | P1 |
| TI05 | Mở trang thu cũ laptop | Điều hướng đến trang laptop, không lỗi | P1 |
| TI06 | Kiểm tra hotline | Hiển thị số 1800 2097 | P1 |
| TI07 | Kiểm tra ghi chú giá | Có ghi chú giá thu chỉ mang tính tham khảo | P2 |
| TI08 | Kiểm tra bảng giá iPhone mẫu | Có dữ liệu iPhone 15 và tối thiểu ba chuỗi giá theo format dự kiến | P2 |
| TI09 | Mở hướng dẫn kiểm tra IMEI | Có liên kết IMEI, trang đích tải được và có nội dung IMEI | P2 |
| TI10 | Truy cập slug nhóm không tồn tại | Không lộ lỗi hệ thống, không ra ngoài domain, trang không trống | P2 |
| TI11 | Truy cập ID không hợp lệ (`abc`, ID lớn) | Xử lý an toàn, không lộ lỗi hệ thống/trang trống | P2 |
| TI12 | Back từ trang iPhone | Quay lại trang Thu cũ đổi mới | P2 |
| TI13 | Kiểm tra liên kết Trade-in | Không có liên kết cùng domain trả 404/410/5xx trong phạm vi kiểm tra | P2 |
| TI14 | Kiểm tra title tab | Title có nội dung thu cũ/trade-in | P3 |
| TI15 | Refresh trang | URL và nội dung chính còn hợp lệ | P2 |
| TI16 | Bấm logo về trang chủ | Quay về URL trang chủ CellphoneS | P2 |
| TI17 | Kiểm tra footer | Có hotline và liên kết/chủ đề chính sách | P3 |
| TI18 | Kiểm tra viewport điện thoại | 375 × 812 không tràn ngang, nội dung thu cũ vẫn hiển thị | P2 |

**Dữ liệu chính:** path trang tổng quan và trang nhóm; tên danh mục; hotline kỳ vọng `18002097`; token `tham khảo`; token IMEI; các URL bất thường; viewport 375 × 812; regex/format giá. Việc đếm chuỗi giá chỉ xác nhận trang có dữ liệu mang dạng giá, không xác nhận giá tiền thực tế đúng.

### 5.3 Support — Hỗ trợ khách hàng

| ID | Test case/ý tưởng kiểm thử | Kỳ vọng chính | Ưu tiên |
|---|---|---|---|
| CS01 | Mở trang Liên hệ | Trang tải được và có nội dung liên hệ/hotline/hỗ trợ | P1 |
| CS02 | Hotline mua hàng, bảo hành, kỹ thuật | Có 1800 2097, giờ 7:30–22:00 và nội dung nhóm dịch vụ | P1 |
| CS03 | Hotline khiếu nại | Có 1800 2063, giờ 8:00–21:30 và nội dung khiếu nại | P1 |
| CS04 | Email CSKH | Có `cskh@cellphones.com.vn` | P1 |
| CS05 | Form Hỏi và đáp | Có nút/nội dung gửi câu hỏi và thông tin phản hồi; không gửi thật | P2 |
| CS06 | Mở trang chính sách hủy/đổi trả | Trang có nội dung hủy giao dịch và đổi trả | P1 |
| CS07 | Bảng thời hạn đổi trả | Có đủ nhóm điện thoại, Apple Watch, Samsung Watch, laptop, phụ kiện, BHMR | P2 |
| CS08 | Thời gian hoàn tiền | Nội dung có mốc 24 giờ, 7 ngày, 14 ngày và ZaloPay | P2 |
| CS09 | Hotline giữa các trang | Hai hotline kỳ vọng có mặt trên trang Liên hệ, chính sách và bảo hành | P2 |
| CS10 | Trang bảo hành mở rộng | Trang không lỗi và có nội dung gói/điều kiện bảo hành | P1 |
| CS11 | Dữ liệu bảng phí bảo hành | Tìm được tối thiểu 30 chuỗi mức phí theo format kiểm tra | P2 |
| CS12 | Trang danh sách cửa hàng | Có nội dung cửa hàng và giờ mở cửa 8:00–22:00 | P1 |
| CS13 | Số lượng cửa hàng nhất quán | Hai đoạn mô tả số lượng cửa hàng khớp nhau; không đọc được thì ghi warning để kiểm tra | P3 |
| CS14 | Link “Cửa hàng gần bạn” | Điều hướng đến trang địa chỉ cửa hàng | P2 |
| CS15 | URL liên hệ không tồn tại | Không lộ lỗi hệ thống, không chuyển khỏi domain, trang không trống | P2 |
| CS16 | Back từ trang cửa hàng | Quay lại trang Liên hệ | P2 |
| CS17 | Link trong trang Liên hệ | Không có liên kết lỗi trong phạm vi 25 link kiểm tra | P2 |
| CS18 | Title trang Liên hệ | Title tab có cụm Liên hệ | P3 |
| CS19 | Refresh trang Liên hệ | Trang vẫn tải, hotline vẫn xuất hiện | P2 |
| CS20 | Trang Liên hệ trên điện thoại | Không tràn ngang và vẫn thấy hotline ở 375 × 812 | P2 |
| CS21 | Link trang chính sách | Không có link lỗi trong phạm vi 25 link kiểm tra | P2 |
| CS22 | Trang cửa hàng trên điện thoại | Không tràn ngang và vẫn có nội dung cửa hàng ở 375 × 812 | P2 |

**Dữ liệu chính:** URL Liên hệ/chính sách/bảo hành/cửa hàng; hai hotline `18002097`, `18002063`; email CSKH; giờ làm việc; các mốc hoàn tiền; nhóm sản phẩm trong bảng đổi trả; từ khóa bảng phí; URL lỗi; viewport 375 × 812. Không dùng thông tin cá nhân thật.

## 6. Test Data và quản lý dữ liệu

| Chức năng | Cách lưu/nguồn hiện tại | Quy tắc quản lý đề xuất |
|---|---|---|
| Search | `Data Files/search_data.csv` có `tcId, keyword, token, mode`; các test case riêng cũng truyền tham số trực tiếp trong script. `TestData_Search_Cellphones.xlsx` có trong project. | Chọn CSV hoặc Katalon Test Data làm nguồn chuẩn; mã hóa chuỗi rỗng rõ ràng; dữ liệu injection chỉ dùng chuỗi vô hại, không gửi dữ liệu thật. |
| Trade-in | Nhiều URL, hotline, token và ngưỡng giá đang khai báo trực tiếp trong `TradeInRunner`. Comment tham chiếu sheet Trade-in trong workbook thiết kế. | Tách URL, expected text, hotline, viewport và ngưỡng vào file dữ liệu cấu hình; không lưu thông tin khách hàng/giao dịch thật. |
| Support | URL và expected text/hotline/giờ làm việc phần lớn khai báo trong `SupportRunner`; comment tham chiếu sheet Customer Support trong workbook thiết kế. | Tách expected values thành dữ liệu có tên rõ ràng để cập nhật chính sách/hotline một nơi; dùng dữ liệu giả nếu sau này có test form. |

**Quy tắc dữ liệu:** phân biệt dữ liệu đầu vào và expected result; có thể dùng cột `mode` để chọn scenario; không ghi mật khẩu/token/PII vào log hoặc screenshot; version-control các file test data không nhạy cảm; cập nhật expected values khi website thay đổi chính sách.

## 7. Cách chạy bộ kiểm thử

### Điều kiện trước khi chạy

1. Mở project Katalon từ file `.prj` trong thư mục project.
2. Chọn Chrome và xác nhận WebDriver hoạt động.
3. Có kết nối Internet tới `https://cellphones.com.vn/`.
4. Chạy khi website truy cập được; kiểm tra popup/captcha hoặc thông báo bảo trì nếu suite gặp lỗi hàng loạt.
5. Chạy tuần tự từng suite, tránh chạy song song nhiều phiên trên cùng website để giảm nhiễu do rate limit hoặc nội dung động.

### Trình tự chạy

1. Chạy một test case khói cho mỗi chức năng: `SP01`, `TI01`, `CS01`.
2. Nếu khói pass, chạy lần lượt `TS_Search`, `TS_TradeIn`, `TS_Support`.
3. Khi một case fail, chạy lại riêng case đó để phân biệt lỗi ứng dụng với lỗi mạng/popup/website tạm thời.
4. Nếu test có warning như không tìm thấy “Xem thêm” hoặc không đọc được số lượng cửa hàng, kiểm tra thủ công và ghi chú nguyên nhân; không tự đổi warning thành pass.
5. Lưu nguyên thư mục report của mỗi suite trước khi chạy lại suite cùng tên.

Trong project, ba file suite `.ts` hiện liệt kê lần lượt 23, 18 và 22 test case. Có thể chạy suite độc lập để biết chức năng nào gây lỗi mà không phải chạy toàn bộ project.

## 8. Kiểm tra và đánh giá kết quả

### Tiêu chí pass/fail

- **PASS:** toàn bộ điều kiện kỳ vọng của case được đáp ứng: URL, text, số lượng, liên kết, hotline, viewport hoặc hành vi điều hướng.
- **FAIL:** assertion không đạt, trang lỗi, sai nội dung quan trọng, điều hướng sai hoặc browser không thực hiện được luồng.
- **WARNING:** hệ thống không cung cấp phần tử/dữ liệu mà test cần để kết luận (ví dụ nút “Xem thêm” không có hoặc mẫu câu đếm số cửa hàng đã đổi). Warning cần được xem lại, không tính là xác nhận chức năng đã pass.
- **ERROR/Blocked:** môi trường không chạy được, website không truy cập, driver/browser lỗi hoặc bị chặn bởi captcha; ghi rõ đây là lỗi môi trường nếu chưa có bằng chứng lỗi ứng dụng.

### Chỉ số báo cáo

- Tổng số case dự kiến và đã chạy theo chức năng.
- Số lượng PASS, FAIL, WARNING, ERROR/Blocked.
- Tỷ lệ pass = `PASS / số case đã chạy × 100%`; báo riêng case bị bỏ qua/blocked.
- Thời gian chạy suite và case fail.
- Danh sách lỗi có bước tái hiện, expected/actual, URL, ảnh màn hình và log liên quan.

### Điều kiện hoàn tất đợt kiểm thử

- Đã chạy đủ 63 case hoặc ghi rõ case nào không chạy được và lý do.
- Các case ưu tiên P1 pass; mọi fail P1 có ticket/ghi nhận và người phụ trách.
- Tất cả warning/error đã được phân loại và có kết luận sau khi kiểm tra.
- Có đầy đủ report, log và screenshot để người khác tái hiện kết quả.

## 9. Thu thập Screenshot, Logs và Test Report

| Bằng chứng | Cách thu thập | Vị trí/đề xuất đặt tên |
|---|---|---|
| Screenshot | Gọi `PageKeywords.snap(tcId)` trong `finally`, hoặc chụp thêm ngay khi fail để giữ trạng thái lỗi trước cleanup | Code hiện tại lưu `Evidence/<TCID>.png`. Nên chuyển sang `Evidence/<run-id>/<TCID>_<status>.png` để không ghi đè ảnh từ lần chạy trước. |
| Log từng bước | Dùng `KeywordUtil.logInfo()` ghi mã case, mode, URL, dữ liệu an toàn và điểm kiểm tra; để Katalon ghi log WebUI | Katalon lưu dưới `Reports/<timestamp>/<suite>/<execution>/`, gồm `execution0.log` và `console0.log` trong các run hiện có. |
| Test report | Lưu báo cáo Katalon sau mỗi suite; giữ file tổng quan HTML/CSV và JUnit XML nếu cấu hình sinh ra | Lưu nguyên thư mục execution dưới `Reports/<timestamp>/`; không chỉ giữ ảnh hoặc copy riêng dòng fail. |
| Tổng hợp kết quả | Tạo bảng theo suite gồm ID, status, thời gian, lỗi chính, đường dẫn screenshot/report | `Reports/<timestamp>/summary.md` hoặc bảng tổng hợp của nhóm. |

**Lưu ý với cấu hình hiện tại:** ảnh được đặt tên theo `tcId`, nên lần chạy sau có thể ghi đè ảnh cũ. Kế hoạch khuyến nghị thêm mã lần chạy hoặc timestamp. Screenshot chụp trong `finally` đảm bảo có ảnh cuối case; để phân tích lỗi rõ hơn, nên chụp thêm tại thời điểm assertion thất bại.

## 10. Rủi ro và biện pháp

| Rủi ro | Ảnh hưởng | Biện pháp |
|---|---|---|
| Website đổi text/selector | Case fail dù luồng chính vẫn dùng được | Gom selector/expected text vào helper hoặc data file; cập nhật sau khi xác nhận giao diện mới |
| Popup, banner, captcha hoặc tải chậm | Browser bị che hoặc assertion chạy sớm | Dùng wait có điều kiện, đóng popup trước thao tác và lưu screenshot/log khi fail |
| Website thật thay đổi dữ liệu | Số lượng sản phẩm/giá/cửa hàng không cố định | Tránh assertion quá cứng; kiểm tra điều kiện ổn định; ghi ngày và URL khi đánh giá |
| Link check bị chặn 403/429 | Kết quả không phản ánh link hỏng | Phân loại response riêng; chạy lại có kiểm soát; không kết luận 403/429 là 404 |
| Form gửi dữ liệu thật | Tạo yêu cầu/giao dịch không mong muốn | Giữ test submit ở manual hoặc dùng môi trường test/API giả lập có dữ liệu được kiểm soát |
| Screenshot/log chứa dữ liệu nhạy cảm | Lộ thông tin khách hàng | Chỉ dùng dữ liệu giả, che dữ liệu trước khi lưu và không log nội dung nhạy cảm |

## 11. Kết luận

Kế hoạch đề xuất dùng Katalon Studio/Groovy để tự động hóa các luồng UI an toàn và có thể lặp lại. Ba suite tách biệt quản lý 63 test case; Search dùng dữ liệu từ khóa/mode, còn Trade-in và Support kiểm tra nội dung, điều hướng và khả năng hiển thị. Các thao tác có khả năng gửi thông tin hoặc tạo yêu cầu thật tiếp tục được kiểm thử thủ công. Mỗi lần chạy cần lưu status, log, screenshot và report để nhóm có thể xác minh, tái hiện và theo dõi lỗi.
