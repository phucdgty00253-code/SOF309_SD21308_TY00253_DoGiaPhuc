package com.poly.sof309.ui.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;

/** Page Object của trang Đăng nhập: /auth/login (xem auth/login.jsp). */
public class LoginPage extends BasePage {

    private static final String PATH = "/auth/login";

    // --- Locator: ưu tiên By.id() ---
    private static final By EMAIL = By.id("email");
    private static final By PASSWORD = By.id("password");
    private static final By BTN_LOGIN = By.id("login");
    private static final By BTN_LOGOUT = By.id("logout"); // nút Đăng xuất trên thanh menu (sau khi đã đăng nhập)
    private static final By FORGOT_LINK = By.linkText("Quên mật khẩu?");

    public LoginPage(WebDriver driver, String baseUrl) {
        super(driver, baseUrl);
    }

    /** Mở trang đăng nhập. */
    public LoginPage open() {
        open(PATH);
        waitVisible(BTN_LOGIN);
        return this;
    }

    /** Mở thẳng một đường dẫn của web mà không đăng nhập (dùng để thử trang cần đăng nhập / phân quyền). */
    public LoginPage openPage(String path) {
        open(path);
        return this;
    }

    /** Nhập email và mật khẩu rồi bấm Đăng nhập. */
    public void login(String email, String password) {
        type(EMAIL, email);
        type(PASSWORD, password);
        click(BTN_LOGIN);
    }

    /** Bấm Đăng nhập mà không nhập gì (dùng để kiểm tra ràng buộc của form). */
    public void submitEmpty() {
        type(EMAIL, "");
        type(PASSWORD, "");
        click(BTN_LOGIN);
    }

    /** Đăng xuất bằng nút trên thanh menu, chờ về lại trang đăng nhập. */
    public void logout() {
        click(BTN_LOGOUT);
        waitForUrlContains(PATH);
        waitVisible(BTN_LOGIN);
    }

    /** Đã đăng nhập khi trên menu có nút Đăng xuất. */
    public boolean isLoggedIn() {
        try {
            waitVisible(BTN_LOGOUT);
            return true;
        } catch (TimeoutException e) {
            return false;
        }
    }

    /** Đang đứng ở form đăng nhập (có nút Đăng nhập). */
    public boolean isLoginFormDisplayed() {
        return isDisplayed(BTN_LOGIN);
    }

    /** Ô email có hợp lệ theo HTML5 không (required, type=email). */
    public boolean isEmailValid() {
        return isFieldValid(EMAIL);
    }

    /** Thông báo HTML5 của ô email khi bị bỏ trống. */
    public String getEmailValidationMessage() {
        return validationMessageOf(EMAIL);
    }

    /** Giá trị đang hiển thị trong ô email (hệ thống giữ lại email sau khi đăng nhập sai). */
    public String getEmailValue() {
        return waitVisible(EMAIL).getDomProperty("value");
    }

    /** Bấm liên kết "Quên mật khẩu?". */
    public void clickForgotPassword() {
        click(FORGOT_LINK);
    }
}
