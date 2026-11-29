# Group14-CellphoneS-Testing

Repo đồ án Kiểm thử phần mềm của Nhóm 14 trên website [cellphones.com.vn](https://cellphones.com.vn/) và cổng thành viên [smember.com.vn](https://smember.com.vn/).

## Thành viên nhóm

| Thành viên | MSSV | Chức năng phụ trách |
|---|---|---|
| Lê Thanh Trường | 231303565 | Trang chủ & Điều hướng, Chi tiết sản phẩm, Đăng nhập Smember |
| Văn Võ Chí Đạt | 23130058 | Tìm kiếm sản phẩm |
| Nguyễn Trần Xuân Đào | 23130044 | Danh sách sản phẩm (Lọc, sắp xếp) |
| Nguyễn Hữu Huy | 23130136 | Danh sách sản phẩm (Lọc, sắp xếp) |
| Nguyễn Thanh Tu | 23130362 | Giỏ hàng |

## Cấu trúc repo

```text
Group14-CellphoneS-Testing/
├── Automation Testing Project - Group 14/   # Project Katalon Studio đã tích hợp
│   ├── Data Files/                          # Dữ liệu test (Excel, CSV)
│   ├── Keywords/com/cellphones/             # Custom keywords (Search, Cart, ProductList)
│   ├── Profiles/                            # default.glbl
│   ├── Scripts/                             # Code Groovy của các test case
│   ├── Test Cases/                          # Test case chia theo module (Cart, Login, ProductList, Search)
│   ├── Test Suites/                         # TS_Group14_Full, TS_Cart, TS_Login, TS_Search, TS_ProductList_*
│   └── _NeedsFix/                           # Phần chưa chạy ổn hoặc đang lưu bản cũ
├── automation-plan/                         # Kế hoạch automation
├── evidence/                                # Ảnh/log minh chứng chạy test
├── script/                                  # Bài nộp script riêng của từng thành viên (ASM7)
└── testcases/                               # File Excel Test Design, Test Case, Test Report
```

## Cách chạy bằng Katalon Studio

1. Mở Katalon Studio -> **File -> Open Project** -> chọn thư mục `Automation Testing Project - Group 14`.
2. Mở `Test Suites/TS_Group14_Full` để chạy bộ tích hợp (62 test case gồm Search, Login và ProductList), hoặc chạy riêng từng suite:
   - `TS_Search`
   - `TS_Login`
   - `TS_Cart` (`Cart-01` đến `Cart-04`)
   - `TS_ProductList_Dao`
   - `TS_ProductList_Huy`
3. Chọn trình duyệt Chrome hoặc Edge rồi bấm **Run**.

## Tài liệu test (thư mục `testcases/`)

- `AB-SD-Test+Case_Test+Design_Test+Report_Sample.xlsx`: file tổng hợp Test Design, Test Case và Test Report (gồm `Smember_account`, `Homepage_Navigation`, `Product_Detail`).
- `Group14_<MSSV>_<HoTen>.xlsx`: file test case riêng của từng thành viên.

## Lưu ý hiện tại

- `TS_Cart` đang để suite riêng, chưa gộp vào `TS_Group14_Full`.
- Thư mục `_NeedsFix/` vẫn còn giữ `Homepage_LeThanhTruong/TC_Homepage_Navigation.tc` (file `.tc` trống chưa có script) và `CartKeywords.groovy.BROKEN` (bản cũ bị lỗi của Tu, bản mới đã chuyển vào `Keywords/com/cellphones/cart/`).
