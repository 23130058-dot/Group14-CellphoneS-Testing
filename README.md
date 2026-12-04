# Group14-CellphoneS-Testing

## 1. Project Overview
Repo lưu trữ tài liệu thiết kế kiểm thử (Test Design, Test Cases, Test Report) và bộ kịch bản kiểm thử tự động (Automation Testing) cho website bán lẻ CellphoneS do Nhóm 14 thực hiện.

## 2. Website được kiểm thử
- Trang bán hàng chính: https://cellphones.com.vn/
- Cổng tài khoản thành viên Smember: https://smember.com.vn/

## 3. Danh sách thành viên

| STT | Họ và tên | MSSV | Chức năng phụ trách |
| :---: | :--- | :---: | :--- |
| 1 | Lê Thanh Trường | 23130356 | Trang chủ & Điều hướng, Chi tiết sản phẩm, Đăng nhập Smember |
| 2 | Văn Võ Chí Đạt | 23130058 | Tìm kiếm sản phẩm, Hỗ trợ khách hàng, Thu cũ đổi mới |
| 3 | Nguyễn Trần Xuân Đào | 23130044 | | 
| 4 | Nguyễn Hữu Huy | 23130136 | |
| 5 | Nguyễn Thanh Tu | 23130362 | | Giỏ hàng, Diễn đàn tin tức SForum, So sánh sản phẩm |

## 4. Công nghệ và công cụ sử dụng
- **Công cụ Automation chính:** Katalon Studio (v11.7.0)
- **Ngôn ngữ viết script:** Groovy / Java (trên nền Selenium WebDriver tích hợp sẵn của Katalon)
- **Hỗ trợ ghi script ban đầu:** Katalon Recorder / Selenium IDE
- **Kiểm thử hướng dữ liệu (Data-Driven):** Excel (`.xlsx`), CSV (`.csv`), Katalon Data File (`.dat`)
- **Trình duyệt chạy test:** Google Chrome, Microsoft Edge
- **Quản lý tài liệu & source code:** Microsoft Excel, Git / GitHub

## 5. Cấu trúc thư mục

```text
Group14-CellphoneS-Testing/
├── Automation Testing Project - Group 14/   # Project Katalon Studio của cả nhóm
│   ├── Data Files/                          # Dữ liệu test (TestData_Login_Smember.dat, TestData_Search_Cellphones.xlsx, search_data.csv)
│   ├── Keywords/com/cellphones/             # Custom Keywords dùng chung (PageKeywords, SearchRunner, SupportRunner, TradeInRunner, cart/*, productlist/*)
│   ├── Profiles/                            # Cấu hình biến môi trường (default.glbl)
│   ├── Reports/                             # Kết quả chạy test, log và ảnh chụp màn hình do Katalon xuất ra
│   ├── Scripts/                             # Mã nguồn Groovy của các Test Case
│   ├── Test Cases/                          # Test Case chia theo phân hệ
│   │   ├── Cart/                            # 26 TC_Cart_xx
│   │   ├── Compare/                         # 10 Test Cases (id: 02, 03, 04, 06, 10, 14, 15, 16, 20, 24)
│   │   ├── Forum/                           # 13 Test Cases (id: 01, 02, 03, 04, 05, 06, 07, 08, 09, 13, 14, 24, 294)
│   │   ├── HomePage/                        # TC_HomePgage
│   │   ├── Login/                           # TC_Login, TC_Logic
│   │   ├── Product/                         # TC_Product
│   │   ├── ProductList/                     # Dao_23130044/ & Huy_23130136/ (mỗi thư mục 19 TC_DSSP_xx)
│   │   ├── Search/                          # TC_Search & 23 TC_Search_SPxx
│   │   ├── Support/                         # 22 TC_Support_CSxx
│   │   └── TradeIn/                         # 18 TC_TradeIn_TIxx  
│   ├── Test Suites/                         # Bộ chạy theo nhóm (TS_Group14_Full, TS_Cart, TS_Login, TS_Search, TS_Support, TS_TradeIn, TS_ProductList_*)
│   └── _NeedsFix/                           # Các bản nháp cũ hoặc phần đang lưu để chỉnh sửa lại
├── automation-plan/                         # Kế hoạch kiểm thử tự động
├── evidence/                                # Thư mục lưu minh chứng kiểm thử bổ sung
├── script/                                  # Bài script gốc nộp riêng của từng thành viên (ASM7)
└── testcases/                               # File Excel Test Design, Test Case, Test Report của nhóm và cá nhân
```

## 6. Hướng dẫn cài đặt và cấu hình
1. Clone repository về máy:
   ```bash
   git clone <url-repo-cua-nhom>
   ```
2. Cài đặt **Katalon Studio** (phiên bản 11.x trở lên).
3. Mở Katalon Studio -> chọn **File -> Open Project** -> trỏ đến thư mục `Automation Testing Project - Group 14` (file `Automation Testing Project - Group 14.prj`).
4. Cập nhật WebDriver nếu phiên bản Chrome/Edge trên máy khác với mặc định: vào **Tools -> Update WebDrivers -> Chrome** (hoặc **Edge Chromium**).
5. Kiểm tra lại đường dẫn dữ liệu trong `Data Files/` (`TestData_Login_Smember.dat`, `TestData_Search_Cellphones.xlsx`, `search_data.csv`) và cấu hình trong `Profiles/default` trước khi chạy.

## 7. Hướng dẫn chạy Test Scripts của từng thành viên
Trong cửa sổ **Tests Explorer** của Katalon Studio, mở đúng Test Suite hoặc thư mục Test Case của từng thành viên, chọn trình duyệt (Chrome/Edge) rồi bấm **Run**:

- **Lê Thanh Trường (Trang chủ, Chi tiết sản phẩm, Đăng nhập):**
  - Chạy từng Test Case trong:
    - `Test Cases/HomePage/TC_HomePgage`
    - `Test Cases/Product/TC_Product`
    - `Test Cases/Login/TC_Login`
  - *(Lưu ý: `Test Suites/TS_Login` hiện đang trỏ tới `TC_Login_Smember`, nếu chạy trực tiếp nên chọn file trong `Test Cases/Login/`).*
- **Văn Võ Chí Đạt (Tìm kiếm, Hỗ trợ khách hàng, Thu cũ đổi mới):**
  - Chạy qua Test Suite: `Test Suites/TS_Search`, `Test Suites/TS_Support`, `Test Suites/TS_TradeIn`.
  - Hoặc chạy lẻ từng test case trong `Test Cases/Search/`, `Test Cases/Support/`, `Test Cases/TradeIn/`.
- **Nguyễn Trần Xuân Đào (Danh sách sản phẩm):**
  - Chạy qua Test Suite: `Test Suites/TS_ProductList_Dao` hoặc từng case trong `Test Cases/ProductList/Dao_23130044/`.
- **Nguyễn Hữu Huy (Danh sách sản phẩm):**
  - Chạy qua Test Suite: `Test Suites/TS_ProductList_Huy` hoặc từng case trong `Test Cases/ProductList/Huy_23130136/`.
- **Nguyễn Thanh Tu (Giỏ hàng):**
  - Chạy qua Test Suite: `Test Suites/TS_Cart` hoặc chạy lẻ `Cart-01` đến `Cart-04` trong `Test Cases/Cart/`.

## 8. Hướng dẫn chạy toàn bộ Test Suite
1. Trong Katalon Studio, mở `Test Suites/TS_Group14_Full` (hiện đang tổng hợp 62 test case gồm `Search`, `Login` và `ProductList`).
2. Trên thanh công cụ, chọn trình duyệt mục tiêu (**Chrome** hoặc **Edge Chromium**) rồi bấm **Run**.
3. Với các suite tách riêng (`TS_Cart`, `TS_Support`, `TS_TradeIn`) và 2 script ở `HomePage/`, `Product/`, có thể mở chạy lần lượt tương tự hoặc add thêm vào `TS_Group14_Full` nếu cần gom chạy 1 lần.

*(Trường hợp chạy bằng Katalon Runtime Engine qua CLI, thay đường dẫn project và chạy lệnh tương ứng với `-testSuitePath="Test Suites/TS_Group14_Full"` - `-browserType="Chrome"`).*

## 9. Hướng dẫn xem Test Reports và Screenshots
- **Xem trực tiếp trong Katalon Studio:**
  - Sau khi chạy xong, mở tab **Log Viewer** bên dưới để xem từng step Pass/Fail hoặc mở lại lịch sử chạy ở mục **Reports** trong Tests Explorer.
- **Xem file báo cáo xuất ra:**
  - Truy cập thư mục `Automation Testing Project - Group 14/Reports/<thoi_gian_chay>/<Ten_Suite>/<thoi_gian_chay>/`.
  - Mở file `<thoi_gian_chay>.html` bằng trình duyệt để xem báo cáo chi tiết tỷ lệ Pass/Fail, thời gian chạy và lỗi từng bước.
  - Ngoài ra còn có file `.csv`, `JUnit_Report.xml` và log chạy `execution0.log` / `console0.log` trong cùng thư mục.
- **Xem Screenshots (ảnh chụp màn hình):**
  - Ảnh chụp màn hình khi test fail hoặc khi script gọi `WebUI.takeScreenshot()` được lưu trực tiếp dạng `.png` ngay trong thư mục báo cáo tương ứng của lần chạy đó trong `Reports/`.
  - Các ảnh minh chứng kiểm thử thủ công bổ sung của nhóm được lưu tại thư mục `evidence/` ở gốc repo.
