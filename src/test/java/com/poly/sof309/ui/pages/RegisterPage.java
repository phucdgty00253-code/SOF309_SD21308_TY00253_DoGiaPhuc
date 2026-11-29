package com.poly.sof309.ui.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

/**
 * Page Object của chức năng "Đăng ký" tài khoản.
 *
 * <p>PolyCoffee là web nội bộ nên KHÔNG có trang tự đăng ký công khai: tài khoản mới được quản lý tạo tại
 * form "Thêm nhân viên" (/manager/staff/form, xem manager/staff/form.jsp). Vì vậy RegisterPage chính là
 * form đăng ký tài khoản nhân viên (họ tên, email, số điện thoại, mật khẩu) và danh sách nhân viên đi kèm.
 * Cần đăng nhập bằng tài khoản quản lý trước khi mở trang này.
 */
public class RegisterPage extends BasePage {

    private static final String FORM_PATH = "/manager/staff/form";
    private static final String LIST_PATH = "/manager/staff";

    // --- Locator form đăng ký ---
    private static final By FULL_NAME = By.id("fullName");
    private static final By EMAIL = By.id("email");
    private static final By PHONE = By.id("phone");
    private static final By PASSWORD = By.id("password");
    private static final By ACTIVE = By.name("active");
    // Nút Lưu nằm trong khung nội dung; nút Đăng xuất trên menu không có type="submit" nên không bị nhầm
    private static final By BTN_SAVE = By.xpath("//section[contains(@class,'panel')]//button[@type='submit']");

    // --- Locator danh sách nhân viên ---
    private static final By SEARCH_EMAIL = By.name("email");
    private static final By BTN_SEARCH = By.xpath("//form[contains(@class,'inline')]//button[@type='submit']");
    private static final By TABLE = By.cssSelector("div.table-wrap table");

    public RegisterPage(WebDriver driver, String baseUrl) {
        super(driver, baseUrl);
    }

    /** Mở form đăng ký tài khoản nhân viên. */
    public RegisterPage open() {
        open(FORM_PATH);
        waitVisible(FULL_NAME);
        return this;
    }

    /** Điền đủ các trường đăng ký rồi bấm Lưu. */
    public void register(String fullName, String email, String phone, String password) {
        fillForm(fullName, email, phone, password);
        click(BTN_SAVE);
    }

    /** Chỉ điền form, chưa bấm Lưu. */
    public void fillForm(String fullName, String email, String phone, String password) {
        type(FULL_NAME, fullName);
        type(EMAIL, email);
        type(PHONE, phone);
        type(PASSWORD, password);
    }

    /** Bấm Lưu (không chờ, dùng khi muốn kiểm tra ràng buộc HTML5 của form). */
    public void clickSave() {
        click(BTN_SAVE);
    }

    /** Bỏ chọn ô "Hoạt động" để tạo tài khoản ở trạng thái khóa. */
    public void setActive(boolean active) {
        WebElement checkbox = waitVisible(ACTIVE);
        if (checkbox.isSelected() != active) {
            checkbox.click();
        }
    }

    public boolean isPhoneValid() {
        return isFieldValid(PHONE);
    }

    public boolean isPasswordValid() {
        return isFieldValid(PASSWORD);
    }

    public boolean isEmailValid() {
        return isFieldValid(EMAIL);
    }

    public boolean isFullNameValid() {
        return isFieldValid(FULL_NAME);
    }

    /** Đang đứng ở form đăng ký (còn ô họ tên trên trang). */
    public boolean isFormDisplayed() {
        return isDisplayed(FULL_NAME);
    }

    // --- Danh sách nhân viên (kiểm tra kết quả sau khi đăng ký) ---

    /** Mở danh sách nhân viên đã lọc theo email, chờ bảng hiển thị. */
    public RegisterPage searchStaffByEmail(String email) {
        open(LIST_PATH);
        WebElement oldTable = waitVisible(TABLE);
        type(SEARCH_EMAIL, email);
        click(BTN_SEARCH);
        wait.until(ExpectedConditions.stalenessOf(oldTable)); // trang được tải lại với kết quả lọc
        waitVisible(TABLE);
        return this;
    }

    /** Email có xuất hiện trong bảng nhân viên hiện tại không. */
    public boolean isStaffListed(String email) {
        return !driver.findElements(rowOf(email)).isEmpty();
    }

    /** Trạng thái ("Hoạt động" / "Đã khóa") của nhân viên trong bảng. */
    public String getStaffStatus(String email) {
        return driver.findElement(rowOf(email)).findElement(By.xpath("./td[4]")).getText().trim();
    }

    /** Khóa tài khoản nhân viên ngay trong bảng (dọn dữ liệu test sau khi đăng ký). */
    public void lockStaff(String email) {
        WebElement lockButton = waitVisible(
                By.xpath("//tr[td[2][normalize-space()='" + email + "']]//form[contains(@action,'/status')]//button"));
        lockButton.click();
        // Chờ trang danh sách được tải lại sau khi khóa
        wait.until(ExpectedConditions.stalenessOf(lockButton));
    }

    private By rowOf(String email) {
        return By.xpath("//div[contains(@class,'table-wrap')]//tr[td[2][normalize-space()='" + email + "']]");
    }
}
