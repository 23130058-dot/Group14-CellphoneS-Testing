import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI
import com.kms.katalon.core.webui.driver.DriverFactory as DriverFactory
import org.openqa.selenium.By as By
import org.openqa.selenium.WebDriver as WebDriver
import static com.kms.katalon.core.testdata.TestDataFactory.findTestData

// 1. Mở trang đăng nhập Smember
WebUI.openBrowser('https://smember.com.vn/login')

WebUI.maximizeWindow()

WebUI.delay(2)

WebDriver driver = DriverFactory.getWebDriver()

// 2. Đọc file dữ liệu từ Data Files (Tự động nhận diện cả 2 tên)
def data_0 = null

try {
    data_0 = findTestData('Data Files/TestData_Login_Smember')
}
catch (Exception e1) {
    try {
        data_0 = findTestData('TestData_Login_Smember')
    }
    catch (Exception e2) {
        data_0 = findTestData('Data Files/New Test Data')
    } 
} 

int totalRows = data_0.getRowNumbers()

println('>>> TỔNG SỐ DÒNG TEST DATA: ' + totalRows)

for (int row = 1; row <= totalRows; row++) {
    def Data_ID = data_0.getValue('Data_ID', row)

    def Test_Description = data_0.getValue('Test_Description', row)

    def Phone_Number = data_0.getValue('Phone_Number', row)

    def Password = data_0.getValue('Password', row)

    println('==================================================')

    println((((((('>>> Đang chạy [Dòng ' + row) + '/') + totalRows) + ']: ') + Data_ID) + ' - ') + Test_Description)

    println(((('    SĐT: \'' + Phone_Number) + '\' | Mật khẩu: \'') + Password) + '\'')

    driver.get('https://smember.com.vn/login')

    Thread.sleep(2000)

    // Xử lý ô Số điện thoại
    def phoneInput = driver.findElement(By.xpath('//input[@placeholder=\'Nhập số điện thoại của bạn\']'))

    phoneInput.click()

    phoneInput.clear()

    if (((Phone_Number != null) && (Phone_Number.toString() != 'null')) && !(Phone_Number.toString().trim().isEmpty())) {
        phoneInput.sendKeys(Phone_Number.toString())
    }
    
    // Xử lý ô Mật khẩu
    def passInput = driver.findElement(By.xpath('//input[@placeholder=\'Nhập mật khẩu của bạn\']'))

    passInput.click()

    passInput.clear()

    if (((Password != null) && (Password.toString() != 'null')) && !(Password.toString().trim().isEmpty())) {
        passInput.sendKeys(Password.toString())
    }
    
    // Bấm nút Đăng nhập
    driver.findElement(By.xpath('//button[@type=\'submit\']')).click()

    Thread.sleep(2000)
}

println('>>> HOÀN THÀNH TOÀN BỘ KỊCH BẢN KIỂM THỬ ĐĂNG NHẬP!')

WebUI.closeBrowser()

