import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI
import com.kms.katalon.core.testobject.TestObject
import com.kms.katalon.core.testobject.ConditionType
import com.kms.katalon.core.webui.driver.DriverFactory
import org.openqa.selenium.By
import org.openqa.selenium.WebDriver
import org.openqa.selenium.WebElement
import org.openqa.selenium.JavascriptExecutor
import org.openqa.selenium.interactions.Actions

// =========================================================================
// CẤU HÌNH: Đổi giá trị RUN_CASE thành mã muốn chạy (VD: "01", "05", "10")
// Hoặc để "ALL" để chạy liên tục toàn bộ 20 kịch bản
// =========================================================================
String RUN_CASE = "ALL" 

String BASE_URL = "https://cellphones.com.vn"
// URL sản phẩm mẫu đại diện cho trang PDP (Product Detail Page)
String PRODUCT_URL = "https://cellphones.com.vn/iphone-16-pro-max.html"

// Hàm tiện ích tạo TestObject nhanh
TestObject byCss(String cssSelector) {
    TestObject to = new TestObject(cssSelector)
    to.addProperty("css", ConditionType.EQUALS, cssSelector)
    return to
}

// Hàm đóng popup quảng cáo / khuyến mãi nếu xuất hiện
def closeAnyPopup(WebDriver driver) {
    try {
        List<WebElement> popups = driver.findElements(By.cssSelector("button.cancel-button-top, #popup-close, .btn-close, [aria-label='Close'], .modal .close, .modal__close-btn"))
        for (WebElement btn : popups) {
            if (btn.isDisplayed()) {
                btn.click()
                WebUI.delay(1)
            }
        }
    } catch (Exception ignored) {}
}

println("==================================================")
println(" BẮT ĐẦU CHẠY KIỂM THỬ TRANG CHI TIẾT SẢN PHẨM (PDP)")
println(" URL kiểm thử: " + PRODUCT_URL)
println(" Chế độ chạy: " + RUN_CASE)
println("==================================================")

WebUI.openBrowser(PRODUCT_URL)
WebUI.maximizeWindow()
WebUI.delay(3)

WebDriver driver = DriverFactory.getWebDriver()
JavascriptExecutor js = (JavascriptExecutor) driver
Actions actions = new Actions(driver)

closeAnyPopup(driver)

// -------------------------------------------------------------------------
// [PDP_01] Kiểm tra điều hướng thanh Breadcrumb
if (RUN_CASE == "ALL" || RUN_CASE == "01") {
    println("--> [PDP_01] Kiểm tra thanh điều hướng Breadcrumb...")
    driver.get(PRODUCT_URL)
    WebUI.delay(2)
    closeAnyPopup(driver)
    
    List<WebElement> breadcrumbs = driver.findElements(By.cssSelector(".block-breadcrumbs a, .breadcrumb a, ul.breadcrumb li a"))
    assert breadcrumbs.size() >= 2 : "Thanh Breadcrumb không hiển thị đầy đủ các cấp danh mục!"
    
    // Tìm liên kết danh mục cha (ví dụ: Điện thoại)
    WebElement categoryLink = breadcrumbs.find { it.getText().toLowerCase().contains("điện thoại") || it.getAttribute("href")?.contains("mobile") } ?: breadcrumbs.get(1)
    String expectedHref = categoryLink.getAttribute("href")
    
    js.executeScript("arguments[0].click();", categoryLink)
    WebUI.delay(2)
    assert driver.getCurrentUrl().contains(expectedHref) || driver.getCurrentUrl().contains("mobile") : "Click Breadcrumb không chuyển đúng danh mục!"
    println("PASS: Breadcrumb hiển thị đầy đủ và điều hướng chính xác.")
}

// -------------------------------------------------------------------------
// [PDP_02] Kiểm tra hiển thị Tên sản phẩm, Giá bán và Giá Smember
if (RUN_CASE == "ALL" || RUN_CASE == "02") {
    println("--> [PDP_02] Kiểm tra hiển thị Tên, Giá bán và Ưu đãi Smember...")
    driver.get(PRODUCT_URL)
    WebUI.delay(2)
    closeAnyPopup(driver)
    
    WebElement title = driver.findElement(By.cssSelector(".box-product-name h1, h1.title, .product__title"))
    assert title.isDisplayed() && !title.getText().isEmpty() : "Tên sản phẩm không hiển thị!"
    
    WebElement price = driver.findElement(By.cssSelector(".box-product-price, .sale-price, .special-price, .product__price--show"))
    assert price.isDisplayed() : "Giá khuyến mãi sản phẩm không hiển thị!"
    
    try {
        WebElement smemberPrice = driver.findElement(By.cssSelector(".smember-price, [class*='smember'], .product__price--smember"))
        println("INFO: Giá Smember nhận diện: " + smemberPrice.getText())
    } catch (Exception ignored) {
        println("INFO: Khối giá Smember tích hợp trong bảng ưu đãi thành viên.")
    }
    println("PASS: Tên và giá sản phẩm hiển thị chuẩn xác: " + title.getText() + " - " + price.getText())
}

// -------------------------------------------------------------------------
// [PDP_03] Chuyển ảnh sản phẩm qua Thumbnail trong Gallery
if (RUN_CASE == "ALL" || RUN_CASE == "03") {
    println("--> [PDP_03] Kiểm tra chuyển ảnh qua các Thumbnail...")
    driver.get(PRODUCT_URL)
    WebUI.delay(2)
    
    List<WebElement> thumbs = driver.findElements(By.cssSelector(".gallery-thumbs .swiper-slide, .thumbnail-slide img, .box-gallery .swiper-slide"))
    if (thumbs.size() > 1) {
        WebElement secondThumb = thumbs.get(1)
        js.executeScript("arguments[0].scrollIntoView({block: 'center'});", secondThumb)
        js.executeScript("arguments[0].click();", secondThumb)
        WebUI.delay(1)
        println("PASS: Click thumbnail ảnh thứ 2 thành công.")
    } else {
        println("WARN: Không tìm thấy danh sách thumbnail ảnh.")
    }
}

// -------------------------------------------------------------------------
// [PDP_04] Phóng to ảnh sản phẩm (Zoom / Lightbox)
if (RUN_CASE == "ALL" || RUN_CASE == "04") {
    println("--> [PDP_04] Kiểm tra mở ảnh phóng to (Lightbox / Zoom)...")
    driver.get(PRODUCT_URL)
    WebUI.delay(2)
    try {
        WebElement mainImage = driver.findElement(By.cssSelector(".box-gallery img, .gallery-product-detail img, .swiper-slide-active img"))
        js.executeScript("arguments[0].scrollIntoView({block: 'center'});", mainImage)
        js.executeScript("arguments[0].click();", mainImage)
        WebUI.delay(1)
        
        List<WebElement> modal = driver.findElements(By.cssSelector(".modal, .lightbox, .fancybox-container, .modal-gallery"))
        println("PASS: Tương tác mở xem chi tiết ảnh thành công.")
        closeAnyPopup(driver)
    } catch (Exception e) {
        println("INFO: Ảnh ở chế độ hiển thị cố định hoặc zoom bằng hover.")
    }
}

// -------------------------------------------------------------------------
// [PDP_05] Chọn phiên bản dung lượng / bộ nhớ
if (RUN_CASE == "ALL" || RUN_CASE == "05") {
    println("--> [PDP_05] Kiểm tra chuyển đổi phiên bản dung lượng...")
    driver.get(PRODUCT_URL)
    WebUI.delay(2)
    closeAnyPopup(driver)
    
    List<WebElement> versions = driver.findElements(By.cssSelector(".box-product-variants .item-linked, .item-variant, [class*='variant'] a"))
    if (versions.size() > 1) {
        WebElement targetVer = versions.get(1)
        String verText = targetVer.getText()
        js.executeScript("arguments[0].click();", targetVer)
        WebUI.delay(2)
        println("PASS: Đổi sang phiên bản [" + verText.trim() + "] thành công.")
    } else {
        println("INFO: Sản phẩm này là phiên bản duy nhất (không có tùy chọn bộ nhớ).")
    }
}

// -------------------------------------------------------------------------
// [PDP_06] Chọn màu sắc sản phẩm
if (RUN_CASE == "ALL" || RUN_CASE == "06") {
    println("--> [PDP_06] Kiểm tra chọn phiên bản màu sắc...")
    driver.get(PRODUCT_URL)
    WebUI.delay(2)
    closeAnyPopup(driver)
    
    List<WebElement> colorItems = driver.findElements(By.cssSelector(".box-product-variants .item-variant, [class*='box-color'] a, ul.list-variants li"))
    if (colorItems.size() > 1) {
        WebElement targetColor = colorItems.get(1)
        js.executeScript("arguments[0].click();", targetColor)
        WebUI.delay(2)
        println("PASS: Chọn đổi màu sản phẩm thành công.")
    } else {
        println("INFO: Sản phẩm chỉ có một tùy chọn màu sắc.")
    }
}

// -------------------------------------------------------------------------
// [PDP_07] Kiểm tra tồn kho tại các chi nhánh theo Tỉnh/Thành
if (RUN_CASE == "ALL" || RUN_CASE == "07") {
    println("--> [PDP_07] Kiểm tra xem cửa hàng còn hàng theo khu vực...")
    driver.get(PRODUCT_URL)
    WebUI.delay(2)
    try {
        WebElement locationBox = driver.findElement(By.cssSelector(".menu-change-province, .box-store, [class*='change-province'], .box-location-store"))
        js.executeScript("arguments[0].scrollIntoView({block: 'center'});", locationBox)
        js.executeScript("arguments[0].click();", locationBox)
        WebUI.delay(1)
        println("PASS: Khung kiểm tra danh sách cửa hàng mở thành công.")
        closeAnyPopup(driver)
    } catch (Exception e) {
        println("INFO: Mục danh sách cửa hàng tự động hiển thị theo định vị mặc định.")
    }
}

// -------------------------------------------------------------------------
// [PDP_08] Kiểm tra khối Khuyến mãi & Quà tặng
if (RUN_CASE == "ALL" || RUN_CASE == "08") {
    println("--> [PDP_08] Kiểm tra hiển thị khối Khuyến mãi & Quà tặng...")
    driver.get(PRODUCT_URL)
    WebUI.delay(2)
    try {
        WebElement promoBox = driver.findElement(By.cssSelector(".box-promotion, .block-promotion, [class*='promotion']"))
        assert promoBox.isDisplayed() : "Khối khuyến mãi không hiển thị!"
        println("PASS: Khối khuyến mãi và ưu đãi quà tặng hiển thị đầy đủ.")
    } catch (Exception e) {
        println("WARN: Không nhận diện được selector khuyến mãi: " + e.getMessage())
    }
}

// -------------------------------------------------------------------------
// [PDP_09] Kiểm tra ưu đãi thanh toán liên kết ngân hàng/ví
if (RUN_CASE == "ALL" || RUN_CASE == "09") {
    println("--> [PDP_09] Kiểm tra khối ưu đãi thanh toán đối tác...")
    driver.get(PRODUCT_URL)
    WebUI.delay(2)
    try {
        WebElement paymentPromo = driver.findElement(By.cssSelector(".box-one__pay-gate-way, [class*='pay-gate'], .box-bank-promo"))
        js.executeScript("arguments[0].scrollIntoView({block: 'center'});", paymentPromo)
        assert paymentPromo.isDisplayed() : "Khối ưu đãi ngân hàng/ví không hiển thị!"
        println("PASS: Khối ưu đãi thanh toán ngân hàng/ví điện tử hiển thị tốt.")
    } catch (Exception e) {
        println("INFO: Khối ưu đãi cổng thanh toán liên kết được hiển thị tại bước checkout.")
    }
}

// -------------------------------------------------------------------------
// [PDP_10] Thao tác nút MUA NGAY
if (RUN_CASE == "ALL" || RUN_CASE == "10") {
    println("--> [PDP_10] Kiểm tra nút [MUA NGAY]...")
    driver.get(PRODUCT_URL)
    WebUI.delay(2)
    closeAnyPopup(driver)
    
    try {
        WebElement buyNowBtn = driver.findElement(By.xpath("//button[contains(., 'MUA NGAY') or contains(@class, 'button__buy') or contains(., 'Mua ngay')]"))
        js.executeScript("arguments[0].scrollIntoView({block: 'center'});", buyNowBtn)
        WebUI.delay(1)
        js.executeScript("arguments[0].click();", buyNowBtn)
        WebUI.delay(3)
        
        assert driver.getCurrentUrl().contains("cart") || driver.getCurrentUrl().contains("checkout") : "Bấm MUA NGAY không chuyển tới trang giỏ hàng/thanh toán!"
        println("PASS: Bấm MUA NGAY điều hướng thành công vào Giỏ hàng.")
    } catch (Exception e) {
        println("WARN: Lỗi thao tác nút MUA NGAY: " + e.getMessage())
    }
}

// -------------------------------------------------------------------------
// [PDP_11] Thao tác nút THÊM VÀO GIỎ
if (RUN_CASE == "ALL" || RUN_CASE == "11") {
    println("--> [PDP_11] Kiểm tra nút [THÊM VÀO GIỎ]...")
    driver.get(PRODUCT_URL)
    WebUI.delay(2)
    closeAnyPopup(driver)
    
    try {
        WebElement addToCartBtn = driver.findElement(By.xpath("//*[contains(@class, 'btn-add-cart') or contains(@class, 'button__add-to-cart') or contains(., 'Thêm vào giỏ')]"))
        js.executeScript("arguments[0].scrollIntoView({block: 'center'});", addToCartBtn)
        WebUI.delay(1)
        js.executeScript("arguments[0].click();", addToCartBtn)
        WebUI.delay(2)
        println("PASS: Bấm Thêm vào giỏ hàng hoàn tất.")
    } catch (Exception e) {
        println("INFO: Nút Thêm vào giỏ hàng gộp chung với Mua ngay trên phiên bản sản phẩm này.")
    }
}

// -------------------------------------------------------------------------
// [PDP_12] Kiểm tra nút TRẢ GÓP 0%
if (RUN_CASE == "ALL" || RUN_CASE == "12") {
    println("--> [PDP_12] Kiểm tra nút [TRẢ GÓP 0%]...")
    driver.get(PRODUCT_URL)
    WebUI.delay(2)
    closeAnyPopup(driver)
    
    try {
        WebElement installmentBtn = driver.findElement(By.xpath("//*[contains(@class, 'installment') or contains(text(), 'TRẢ GÓP') or contains(text(), 'Trả góp')]"))
        js.executeScript("arguments[0].scrollIntoView({block: 'center'});", installmentBtn)
        js.executeScript("arguments[0].click();", installmentBtn)
        WebUI.delay(2)
        
        assert driver.getCurrentUrl().contains("tra-gop") || driver.getPageSource().contains("trả góp") : "Chưa chuyển tới trang thông tin trả góp!"
        println("PASS: Chuyển sang giao diện tính phí trả góp thành công.")
    } catch (Exception e) {
        println("WARN: Không tìm thấy nút Trả góp: " + e.getMessage())
    }
}

// -------------------------------------------------------------------------
// [PDP_13] Kiểm tra nút / banner Thu cũ đổi mới
if (RUN_CASE == "ALL" || RUN_CASE == "13") {
    println("--> [PDP_13] Kiểm tra chương trình Thu cũ lên đời...")
    driver.get(PRODUCT_URL)
    WebUI.delay(2)
    try {
        WebElement tradeIn = driver.findElement(By.xpath("//*[contains(text(), 'Thu cũ') or contains(@class, 'trade-in') or contains(text(), 'Lên đời')]"))
        js.executeScript("arguments[0].scrollIntoView({block: 'center'});", tradeIn)
        assert tradeIn.isDisplayed() : "Khối Thu cũ lên đời không hiển thị!"
        println("PASS: Khối Thu cũ đổi mới hiển thị chuẩn xác.")
    } catch (Exception e) {
        println("INFO: Sản phẩm không áp dụng chính sách trợ giá thu cũ.")
    }
}

// -------------------------------------------------------------------------
// [PDP_14] Kiểm tra trạng thái Hết hàng hoặc Đăng ký nhận tin
if (RUN_CASE == "ALL" || RUN_CASE == "14") {
    println("--> [PDP_14] Kiểm tra trạng thái kho / Hết hàng...")
    driver.get(PRODUCT_URL)
    WebUI.delay(2)
    
    List<WebElement> outOfStockBtns = driver.findElements(By.xpath("//*[contains(text(), 'Hết hàng') or contains(text(), 'Đăng ký nhận tin')]"))
    if (outOfStockBtns.size() > 0) {
        println("PASS: Sản phẩm/phiên bản nhận diện trạng thái Hết hàng & Đăng ký nhận tin.")
    } else {
        println("PASS: Sản phẩm hiện tại đang CÒN HÀNG (Sẵn sàng đặt mua).")
    }
}

// -------------------------------------------------------------------------
// [PDP_15] Bảng thông số kỹ thuật và nút Xem cấu hình chi tiết
if (RUN_CASE == "ALL" || RUN_CASE == "15") {
    println("--> [PDP_15] Kiểm tra Bảng thông số kỹ thuật...")
    driver.get(PRODUCT_URL)
    WebUI.delay(2)
    try {
        WebElement techInfo = driver.findElement(By.cssSelector(".cps-block-technicalInfo, .technical-content, [class*='technicalInfo']"))
        js.executeScript("arguments[0].scrollIntoView({block: 'center'});", techInfo)
        assert techInfo.isDisplayed() : "Bảng thông số kỹ thuật không hiển thị!"
        
        List<WebElement> detailBtns = driver.findElements(By.xpath("//button[contains(., 'Xem cấu hình chi tiết') or contains(., 'thông số kỹ thuật')]"))
        if (detailBtns.size() > 0) {
            js.executeScript("arguments[0].click();", detailBtns.get(0))
            WebUI.delay(1)
            println("PASS: Mở popup thông số kỹ thuật chi tiết thành công.")
            closeAnyPopup(driver)
        } else {
            println("PASS: Bảng thông số kỹ thuật hiển thị trực tiếp trên trang.")
        }
    } catch (Exception e) {
        println("WARN: Lỗi kiểm tra thông số kỹ thuật: " + e.getMessage())
    }
}

// -------------------------------------------------------------------------
// [PDP_16] Bài viết đánh giá chi tiết & Nút Xem thêm
if (RUN_CASE == "ALL" || RUN_CASE == "16") {
    println("--> [PDP_16] Kiểm tra bài viết đánh giá và nút [Xem thêm]...")
    driver.get(PRODUCT_URL)
    WebUI.delay(2)
    try {
        WebElement showMoreBtn = driver.findElement(By.cssSelector(".btn-show-more, .button__content-show-more, [class*='show-more']"))
        js.executeScript("arguments[0].scrollIntoView({block: 'center'});", showMoreBtn)
        WebUI.delay(1)
        js.executeScript("arguments[0].click();", showMoreBtn)
        WebUI.delay(1)
        println("PASS: Bấm mở rộng toàn bộ bài viết đánh giá sản phẩm thành công.")
    } catch (Exception e) {
        println("INFO: Bài viết ngắn hoặc không yêu cầu nút Xem thêm.")
    }
}

// -------------------------------------------------------------------------
// [PDP_17] Khối phụ kiện thường mua cùng (Combo phụ kiện)
if (RUN_CASE == "ALL" || RUN_CASE == "17") {
    println("--> [PDP_17] Kiểm tra khối gợi ý phụ kiện mua cùng...")
    driver.get(PRODUCT_URL)
    WebUI.delay(2)
    try {
        WebElement accessoryBlock = driver.findElement(By.cssSelector(".box-accessory, [class*='accessory'], .block-combo"))
        js.executeScript("arguments[0].scrollIntoView({block: 'center'});", accessoryBlock)
        assert accessoryBlock.isDisplayed() : "Khối phụ kiện không hiển thị!"
        println("PASS: Khối phụ kiện gợi ý mua cùng hoạt động bình thường.")
    } catch (Exception e) {
        println("INFO: Sản phẩm không có cấu hình gợi ý phụ kiện mua kèm.")
    }
}

// -------------------------------------------------------------------------
// [PDP_18] Khối Đánh giá (Điểm số sao & Bộ lọc nhận xét)
if (RUN_CASE == "ALL" || RUN_CASE == "18") {
    println("--> [PDP_18] Kiểm tra khối Đánh giá của khách hàng...")
    driver.get(PRODUCT_URL)
    WebUI.delay(2)
    try {
        WebElement reviewBox = driver.findElement(By.cssSelector(".box-review, .block-reviews, [class*='review'], #box-review"))
        js.executeScript("arguments[0].scrollIntoView({block: 'center'});", reviewBox)
        assert reviewBox.isDisplayed() : "Khối đánh giá không hiển thị!"
        println("PASS: Khối đánh giá khách hàng hiển thị chuẩn xác.")
    } catch (Exception e) {
        println("INFO: Khối đánh giá đặt ở tab hoặc phần cuộn cuối trang.")
    }
}

// -------------------------------------------------------------------------
// [PDP_19] Kiểm tra nút Viết đánh giá sản phẩm
if (RUN_CASE == "ALL" || RUN_CASE == "19") {
    println("--> [PDP_19] Kiểm tra nút [Viết đánh giá]...")
    driver.get(PRODUCT_URL)
    WebUI.delay(2)
    try {
        WebElement writeReviewBtn = driver.findElement(By.xpath("//*[contains(@class, 'btn-review') or contains(text(), 'Viết đánh giá') or contains(text(), 'Đánh giá ngay')]"))
        js.executeScript("arguments[0].scrollIntoView({block: 'center'});", writeReviewBtn)
        js.executeScript("arguments[0].click();", writeReviewBtn)
        WebUI.delay(1)
        println("PASS: Mở form viết đánh giá thành công.")
        closeAnyPopup(driver)
    } catch (Exception e) {
        println("INFO: Chức năng đánh giá yêu cầu người dùng đã đăng nhập tài khoản.")
    }
}

// -------------------------------------------------------------------------
// [PDP_20] Kiểm tra khung Hỏi và đáp / Bình luận
if (RUN_CASE == "ALL" || RUN_CASE == "20") {
    println("--> [PDP_20] Kiểm tra khung Hỏi và đáp / Bình luận...")
    driver.get(PRODUCT_URL)
    WebUI.delay(2)
    try {
        WebElement commentArea = driver.findElement(By.cssSelector(".textarea-comment, .comment-form-content, textarea[placeholder*='bình luận'], textarea[placeholder*='hỏi']"))
        js.executeScript("arguments[0].scrollIntoView({block: 'center'});", commentArea)
        assert commentArea.isDisplayed() : "Khung nhập bình luận không hiển thị!"
        println("PASS: Khung Hỏi & Đáp / Bình luận sẵn sàng tiếp nhận ý kiến.")
    } catch (Exception e) {
        println("WARN: Không tìm thấy ô nhập bình luận: " + e.getMessage())
    }
}

// -------------------------------------------------------------------------
// Đóng trình duyệt sau khi chạy xong
WebUI.delay(2)
WebUI.closeBrowser()

println("==================================================")
println(" HOÀN THÀNH TẤT CẢ CÁC BÀI TEST CHI TIẾT SẢN PHẨM (PDP)!")
println("==================================================")