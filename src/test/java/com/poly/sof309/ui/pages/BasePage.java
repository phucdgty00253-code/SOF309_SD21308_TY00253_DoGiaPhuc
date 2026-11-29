package com.poly.sof309.ui.pages;

import org.openqa.selenium.Alert;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

/**
 * Lớp cha của mọi Page Object (Page Object Model - POM).
 *
 * <p>Quy ước của khung kiểm thử:
 * <ul>
 *   <li>Mọi {@code By locator} nằm trong các Page Class, Test Class KHÔNG chứa locator.</li>
 *   <li>Mọi thao tác với DOM đều đi qua {@link WebDriverWait}, tuyệt đối không dùng {@code Thread.sleep()}.</li>
 * </ul>
 */
public abstract class BasePage {

    /** Thời gian chờ tối đa cho một phần tử / điều kiện (giây). */
    private static final Duration TIMEOUT = Duration.ofSeconds(10);

    // Thông báo của hệ thống (_header.jspf): thành công dùng role="status", lỗi dùng role="alert"
    private static final By SUCCESS_ALERT = By.cssSelector("p.alert.success");
    private static final By ERROR_ALERT = By.cssSelector("p.alert.error");

    protected final WebDriver driver;
    protected final WebDriverWait wait;
    private final String baseUrl;

    protected BasePage(WebDriver driver, String baseUrl) {
        this.driver = driver;
        this.baseUrl = baseUrl;
        this.wait = new WebDriverWait(driver, TIMEOUT);
    }

    /** Mở một đường dẫn của web (ví dụ "/auth/login") rồi chờ trang tải xong. */
    protected void open(String path) {
        driver.get(baseUrl + path);
        waitForPageLoaded();
    }

    /** Chờ trình duyệt báo document.readyState = complete. */
    protected void waitForPageLoaded() {
        wait.until(d -> "complete".equals(((JavascriptExecutor) d).executeScript("return document.readyState")));
    }

    /** Chờ phần tử hiển thị rồi trả về. */
    protected WebElement waitVisible(By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    /** Chờ phần tử bấm được rồi click. */
    protected void click(By locator) {
        wait.until(ExpectedConditions.elementToBeClickable(locator)).click();
    }

    /** Chờ ô nhập hiển thị, xóa nội dung cũ rồi gõ nội dung mới. */
    protected void type(By locator, String text) {
        WebElement element = waitVisible(locator);
        element.clear();
        if (text != null && !text.isEmpty()) {
            element.sendKeys(text);
        }
    }

    /** Lấy nội dung chữ của phần tử (sau khi đã hiển thị). */
    protected String textOf(By locator) {
        return waitVisible(locator).getText().trim();
    }

    /** Phần tử có đang hiển thị không (không chờ, không ném lỗi nếu không thấy). */
    protected boolean isDisplayed(By locator) {
        return !driver.findElements(locator).isEmpty() && driver.findElement(locator).isDisplayed();
    }

    /** Chờ hộp thoại confirm() của trình duyệt xuất hiện rồi bấm OK. */
    protected void acceptConfirmDialog() {
        Alert alert = wait.until(ExpectedConditions.alertIsPresent());
        alert.accept();
    }

    /** Chờ URL hiện tại chứa một đoạn đường dẫn. Trả về true nếu đạt, false nếu hết thời gian chờ. */
    public boolean waitForUrlContains(String fragment) {
        try {
            return wait.until(ExpectedConditions.urlContains(fragment));
        } catch (TimeoutException e) {
            return false;
        }
    }

    /** URL hiện tại của trình duyệt. */
    public String currentUrl() {
        return driver.getCurrentUrl();
    }

    /** Ô nhập có thỏa ràng buộc HTML5 (required, pattern, min, max...) không. */
    protected boolean isFieldValid(By locator) {
        Object valid = ((JavascriptExecutor) driver).executeScript("return arguments[0].checkValidity();",
                waitVisible(locator));
        return Boolean.TRUE.equals(valid);
    }

    /** Thông báo kiểm tra hợp lệ HTML5 mà trình duyệt hiển thị cho ô nhập (rỗng nếu hợp lệ). */
    protected String validationMessageOf(By locator) {
        Object message = ((JavascriptExecutor) driver).executeScript("return arguments[0].validationMessage;",
                waitVisible(locator));
        return message == null ? "" : message.toString();
    }

    /** Nội dung thông báo thành công (flash) hiển thị trên đầu trang. */
    public String getSuccessMessage() {
        return textOf(SUCCESS_ALERT);
    }

    /** Nội dung thông báo lỗi hiển thị trên đầu trang. */
    public String getErrorMessage() {
        return textOf(ERROR_ALERT);
    }

    /** Trang có thông báo lỗi không (không chờ). */
    public boolean hasErrorMessage() {
        return isDisplayed(ERROR_ALERT);
    }
}
