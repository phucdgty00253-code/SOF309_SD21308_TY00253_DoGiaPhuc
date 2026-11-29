package com.poly.sof309.ui.tests;

import com.poly.sof309.ui.pages.LoginPage;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

import java.net.HttpURLConnection;
import java.net.URI;
import java.time.Duration;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Lớp nền cho mọi kịch bản Selenium: mở / đóng Chrome và cung cấp cấu hình chung.
 *
 * <p>Không cần cài chromedriver thủ công: Selenium 4 có sẵn Selenium Manager, tự tải đúng driver
 * theo phiên bản Chrome đang cài (lần chạy đầu cần Internet).
 *
 * <p>Cấu hình (truyền bằng -D khi chạy Maven, hoặc biến môi trường):
 * <ul>
 *   <li>{@code -Dbase.url=...}  địa chỉ web, mặc định http://localhost:8080/polycoffee (env BASE_URL)</li>
 *   <li>{@code -Dheadless=true} chạy Chrome ẩn (mặc định false: Chrome bật lên cho thầy xem; tự bật khi có env CI)</li>
 * </ul>
 * Nếu web chưa chạy (Tomcat + SQL Server), các test UI được BỎ QUA kèm thông báo rõ ràng thay vì báo lỗi,
 * để lệnh {@code mvn test} của các tuần khác không bị hỏng.
 */
@Tag("ui")
public abstract class BaseUiTest {

    protected static final String BASE_URL = stripTrailingSlash(
            setting("base.url", "BASE_URL", "http://localhost:8080/polycoffee"));

    // Dữ liệu mẫu trong database/polycoffee.sql (mật khẩu chung 123456)
    protected static final String MANAGER_EMAIL = "admin@polycoffee.vn";
    protected static final String STAFF_EMAIL = "nhanvien@polycoffee.vn";
    protected static final String LOCKED_EMAIL = "khoa@polycoffee.vn";
    protected static final String PASSWORD = "123456";

    /** Bộ đếm tăng dần, khởi đầu bằng thời gian hiện tại: không bao giờ trả về hai giá trị giống nhau. */
    private static final AtomicLong SEQUENCE = new AtomicLong(System.currentTimeMillis());

    protected WebDriver driver;

    /** Bỏ qua cả lớp test nếu web chưa chạy ở BASE_URL. */
    @BeforeAll
    static void requireRunningApp() {
        Assumptions.assumeTrue(isAppRunning(),
                "Bỏ qua test UI: không mở được " + BASE_URL + "/auth/login. "
                        + "Hãy chạy web (Tomcat + SQL Server) rồi chạy lại, hoặc đặt -Dbase.url=<địa chỉ web>.");
    }

    /** Mở một cửa sổ Chrome mới (phiên làm việc sạch) cho mỗi test. */
    @BeforeEach
    void openBrowser() {
        driver = new ChromeDriver(chromeOptions());
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(30));
        driver.manage().window().maximize();
    }

    /** Đóng Chrome sau mỗi test, kể cả khi test lỗi. */
    @AfterEach
    void closeBrowser() {
        if (driver != null) {
            driver.quit();
        }
    }

    /** Đăng nhập bằng tài khoản quản lý, dùng cho các test cần quyền /manager/*. */
    protected void loginAsManager() {
        LoginPage loginPage = new LoginPage(driver, BASE_URL).open();
        loginPage.login(MANAGER_EMAIL, PASSWORD);
        // Chờ đăng nhập xong rồi mới đi tiếp, tránh mở trang quản lý khi phiên chưa được tạo
        Assertions.assertTrue(loginPage.waitForUrlContains("/employee/pos"),
                "Không đăng nhập được bằng tài khoản quản lý, đang ở: " + loginPage.currentUrl());
    }

    /** Chuỗi số duy nhất để dữ liệu test không đụng dữ liệu cũ (kể cả khi chạy lại nhiều lần). */
    protected static String unique() {
        return Long.toString(SEQUENCE.incrementAndGet());
    }

    private static ChromeOptions chromeOptions() {
        ChromeOptions options = new ChromeOptions();
        boolean headless = Boolean.parseBoolean(setting("headless", "HEADLESS",
                String.valueOf(System.getenv("CI") != null)));
        if (headless) {
            options.addArguments("--headless=new", "--window-size=1920,1080");
        }
        options.addArguments("--disable-notifications", "--disable-search-engine-choice-screen",
                "--no-first-run", "--no-default-browser-check");
        // Tắt bong bóng "Lưu mật khẩu" / cảnh báo mật khẩu bị lộ của Chrome, vì nó che mất giao diện web
        options.setExperimentalOption("prefs", Map.of(
                "credentials_enable_service", false,
                "profile.password_manager_enabled", false,
                "profile.password_manager_leak_detection", false));
        return options;
    }

    private static boolean isAppRunning() {
        try {
            HttpURLConnection connection = (HttpURLConnection) URI.create(BASE_URL + "/auth/login")
                    .toURL().openConnection();
            connection.setConnectTimeout(3000);
            connection.setReadTimeout(5000);
            return connection.getResponseCode() == 200;
        } catch (Exception e) {
            return false;
        }
    }

    private static String setting(String property, String env, String fallback) {
        String value = System.getProperty(property);
        if (value == null || value.isBlank()) {
            value = System.getenv(env);
        }
        return value == null || value.isBlank() ? fallback : value;
    }

    private static String stripTrailingSlash(String url) {
        return url.endsWith("/") ? url.substring(0, url.length() - 1) : url;
    }
}
