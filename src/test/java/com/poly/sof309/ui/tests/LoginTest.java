package com.poly.sof309.ui.tests;

import com.poly.sof309.ui.pages.LoginPage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Kịch bản Selenium cho chức năng Đăng nhập / Đăng xuất / Phân quyền (dùng LoginPage). */
class LoginTest extends BaseUiTest {

    private LoginPage loginPage;

    /** Mỗi test bắt đầu từ trang đăng nhập của một phiên Chrome mới. */
    @BeforeEach
    void openLoginPage() {
        loginPage = new LoginPage(driver, BASE_URL).open();
    }

    /**
     * Đăng nhập thành công bằng tài khoản quản lý.
     * Các bước: mở trang đăng nhập, nhập email + mật khẩu đúng, bấm Đăng nhập.
     * Mong đợi: chuyển sang trang bán hàng /employee/pos và menu có nút Đăng xuất.
     */
    @Test
    @DisplayName("Đăng nhập quản lý đúng thông tin -> vào trang bán hàng")
    void loginAsManagerSuccess() {
        loginPage.login(MANAGER_EMAIL, PASSWORD);

        assertTrue(loginPage.waitForUrlContains("/employee/pos"), "Phải chuyển tới /employee/pos, nhưng ở: "
                + loginPage.currentUrl());
        assertTrue(loginPage.isLoggedIn(), "Menu phải có nút Đăng xuất sau khi đăng nhập");
    }

    /**
     * Đăng nhập thành công bằng tài khoản nhân viên.
     * Các bước: nhập email + mật khẩu của nhân viên, bấm Đăng nhập.
     * Mong đợi: vào trang bán hàng /employee/pos.
     */
    @Test
    @DisplayName("Đăng nhập nhân viên đúng thông tin -> vào trang bán hàng")
    void loginAsStaffSuccess() {
        loginPage.login(STAFF_EMAIL, PASSWORD);

        assertTrue(loginPage.waitForUrlContains("/employee/pos"), "Phải chuyển tới /employee/pos, nhưng ở: "
                + loginPage.currentUrl());
        assertTrue(loginPage.isLoggedIn());
    }

    /**
     * Đăng nhập sai mật khẩu.
     * Các bước: nhập email đúng, mật khẩu sai, bấm Đăng nhập.
     * Mong đợi: ở lại trang đăng nhập, hiện thông báo lỗi chung, vẫn giữ lại email đã gõ.
     */
    @Test
    @DisplayName("Sai mật khẩu -> báo lỗi, ở lại trang đăng nhập")
    void loginWithWrongPasswordShowsError() {
        loginPage.login(MANAGER_EMAIL, "sai-mat-khau");

        assertEquals("Email hoặc mật khẩu không đúng.", loginPage.getErrorMessage());
        assertTrue(loginPage.isLoginFormDisplayed(), "Phải ở lại form đăng nhập");
        assertEquals(MANAGER_EMAIL, loginPage.getEmailValue(), "Email đã gõ phải được giữ lại");
        assertFalse(loginPage.isLoggedIn());
    }

    /**
     * Đăng nhập bằng email không tồn tại.
     * Các bước: nhập email chưa đăng ký, mật khẩu bất kỳ, bấm Đăng nhập.
     * Mong đợi: cùng thông báo lỗi chung như sai mật khẩu (không lộ email nào có thật).
     */
    @Test
    @DisplayName("Email không tồn tại -> cùng thông báo lỗi chung")
    void loginWithUnknownEmailShowsError() {
        loginPage.login("khong.ton.tai@polycoffee.vn", PASSWORD);

        assertEquals("Email hoặc mật khẩu không đúng.", loginPage.getErrorMessage());
        assertTrue(loginPage.isLoginFormDisplayed());
    }

    /**
     * Đăng nhập bằng tài khoản đã bị khóa.
     * Các bước: nhập email + mật khẩu đúng của tài khoản đã khóa, bấm Đăng nhập.
     * Mong đợi: bị từ chối, hiện thông báo tài khoản bị khóa.
     */
    @Test
    @DisplayName("Tài khoản bị khóa -> không đăng nhập được")
    void loginWithLockedAccountIsRejected() {
        loginPage.login(LOCKED_EMAIL, PASSWORD);

        assertEquals("Tài khoản đã bị khóa. Vui lòng liên hệ quản lý.", loginPage.getErrorMessage());
        assertFalse(loginPage.isLoggedIn());
    }

    /**
     * Gửi form đăng nhập khi bỏ trống.
     * Các bước: không nhập gì, bấm Đăng nhập.
     * Mong đợi: trình duyệt chặn gửi form (ô email bắt buộc), vẫn ở trang đăng nhập, chưa đăng nhập.
     */
    @Test
    @DisplayName("Bỏ trống email và mật khẩu -> form bị chặn")
    void loginWithEmptyFieldsIsBlocked() {
        loginPage.submitEmpty();

        assertFalse(loginPage.isEmailValid(), "Ô email rỗng phải không hợp lệ (required)");
        assertFalse(loginPage.getEmailValidationMessage().isEmpty(), "Trình duyệt phải hiện thông báo bắt buộc nhập");
        assertTrue(loginPage.currentUrl().contains("/auth/login"));
        assertFalse(loginPage.isLoggedIn());
    }

    /**
     * Đăng xuất.
     * Các bước: đăng nhập thành công, bấm Đăng xuất trên menu.
     * Mong đợi: về lại trang đăng nhập, menu không còn nút Đăng xuất.
     */
    @Test
    @DisplayName("Đăng xuất -> về lại trang đăng nhập")
    void logoutReturnsToLoginPage() {
        loginPage.login(MANAGER_EMAIL, PASSWORD);
        assertTrue(loginPage.isLoggedIn());

        loginPage.logout();

        assertTrue(loginPage.currentUrl().contains("/auth/login"));
        assertTrue(loginPage.isLoginFormDisplayed());
        assertFalse(loginPage.isLoggedIn());
    }

    /**
     * Truy cập trang quản lý khi chưa đăng nhập, sau đó đăng nhập.
     * Các bước: mở thẳng /manager/drinks khi chưa đăng nhập, rồi đăng nhập bằng quản lý.
     * Mong đợi: bị chuyển về trang đăng nhập; đăng nhập xong được đưa lại đúng trang /manager/drinks.
     */
    @Test
    @DisplayName("Chưa đăng nhập vào trang quản lý -> về đăng nhập, xong quay lại đúng trang")
    void anonymousIsRedirectedToLoginThenBackToRequestedPage() {
        loginPage.openPage("/manager/drinks");
        assertTrue(loginPage.waitForUrlContains("/auth/login"), "Chưa đăng nhập phải bị chuyển về /auth/login");

        loginPage.login(MANAGER_EMAIL, PASSWORD);

        assertTrue(loginPage.waitForUrlContains("/manager/drinks"),
                "Sau khi đăng nhập phải quay lại /manager/drinks, nhưng ở: " + loginPage.currentUrl());
    }

    /**
     * Phân quyền: nhân viên không được vào trang của quản lý.
     * Các bước: đăng nhập bằng nhân viên, mở thẳng /manager/drinks.
     * Mong đợi: bị đẩy về trang đăng nhập kèm thông báo "chỉ dành cho quản lý".
     */
    @Test
    @DisplayName("Nhân viên vào trang quản lý -> bị chặn")
    void staffCannotOpenManagerPage() {
        loginPage.login(STAFF_EMAIL, PASSWORD);
        assertTrue(loginPage.waitForUrlContains("/employee/pos"));

        loginPage.openPage("/manager/drinks");

        assertTrue(loginPage.waitForUrlContains("/auth/login"), "Nhân viên phải bị chuyển khỏi /manager/drinks");
        assertEquals("Chức năng này chỉ dành cho quản lý.", loginPage.getErrorMessage());
    }
}
