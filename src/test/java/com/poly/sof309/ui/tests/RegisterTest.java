package com.poly.sof309.ui.tests;

import com.poly.sof309.ui.pages.LoginPage;
import com.poly.sof309.ui.pages.RegisterPage;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Kịch bản Selenium cho chức năng Đăng ký tài khoản (dùng RegisterPage).
 * Web chỉ cho quản lý tạo tài khoản nhân viên mới, nên mỗi test đăng nhập quản lý trước.
 */
class RegisterTest extends BaseUiTest {

    private RegisterPage registerPage;
    /** Email các tài khoản test đã tạo, sẽ được khóa lại sau mỗi test để không dùng được nữa. */
    private final List<String> createdEmails = new ArrayList<>();

    /** Đăng nhập quản lý rồi mở form đăng ký tài khoản nhân viên. */
    @BeforeEach
    void openRegisterForm() {
        loginAsManager();
        registerPage = new RegisterPage(driver, BASE_URL).open();
    }

    /** Dọn dữ liệu: khóa các tài khoản do test tạo ra (web không có chức năng xóa nhân viên). */
    @AfterEach
    void lockCreatedAccounts() {
        if (createdEmails.isEmpty()) {
            return;
        }
        loginAsManager(); // phiên hiện tại có thể đang là tài khoản vừa tạo
        for (String email : createdEmails) {
            try {
                registerPage.searchStaffByEmail(email).lockStaff(email);
            } catch (RuntimeException e) {
                System.err.println("Không khóa được tài khoản test " + email + ": " + e.getMessage());
            }
        }
    }

    /**
     * Đăng ký thành công với dữ liệu hợp lệ.
     * Các bước: điền họ tên, email mới, số điện thoại 10 số, mật khẩu 6 ký tự trở lên, bấm Lưu.
     * Mong đợi: hiện "Đã thêm nhân viên." và tài khoản mới xuất hiện trong danh sách, trạng thái Hoạt động.
     */
    @Test
    @DisplayName("Đăng ký dữ liệu hợp lệ -> thành công, có trong danh sách")
    void registerWithValidDataSucceeds() {
        String email = newCreatedEmail();

        registerPage.register("Nhân Viên Selenium", email, newPhone(), "abc123");

        assertEquals("Đã thêm nhân viên.", registerPage.getSuccessMessage());
        registerPage.searchStaffByEmail(email);
        assertTrue(registerPage.isStaffListed(email), "Tài khoản mới phải nằm trong danh sách nhân viên");
        assertEquals("Hoạt động", registerPage.getStaffStatus(email));
    }

    /**
     * Tài khoản vừa đăng ký dùng được thật.
     * Các bước: đăng ký tài khoản mới, đăng xuất khỏi quản lý, đăng nhập bằng chính tài khoản đó.
     * Mong đợi: đăng nhập thành công và vào trang bán hàng /employee/pos.
     */
    @Test
    @DisplayName("Tài khoản vừa đăng ký đăng nhập được")
    void registeredAccountCanLogIn() {
        String email = newCreatedEmail();
        registerPage.register("Nhân Viên Mới", email, newPhone(), "matkhau1");
        assertEquals("Đã thêm nhân viên.", registerPage.getSuccessMessage());

        LoginPage loginPage = new LoginPage(driver, BASE_URL);
        loginPage.logout();
        loginPage.login(email, "matkhau1");

        assertTrue(loginPage.waitForUrlContains("/employee/pos"), "Tài khoản mới phải đăng nhập được");
        assertTrue(loginPage.isLoggedIn());
    }

    /**
     * Đăng ký trùng email.
     * Các bước: điền form với email đã tồn tại (tài khoản quản lý mẫu), bấm Lưu.
     * Mong đợi: hệ thống báo "Email đã được sử dụng." và ở lại form, không tạo thêm tài khoản.
     */
    @Test
    @DisplayName("Email đã tồn tại -> báo lỗi trùng")
    void registerWithDuplicateEmailShowsError() {
        registerPage.register("Người Trùng Email", MANAGER_EMAIL, newPhone(), "abc123");

        assertEquals("Email đã được sử dụng.", registerPage.getErrorMessage());
        assertTrue(registerPage.isFormDisplayed(), "Phải ở lại form khi đăng ký lỗi");
    }

    /**
     * Số điện thoại sai định dạng.
     * Các bước: nhập số điện thoại chỉ có 5 chữ số, bấm Lưu.
     * Mong đợi: trình duyệt chặn gửi form vì không đúng mẫu 10 số bắt đầu bằng 0, vẫn ở form.
     */
    @Test
    @DisplayName("Số điện thoại sai định dạng -> form bị chặn")
    void registerWithInvalidPhoneIsBlocked() {
        registerPage.fillForm("Sai Số Điện Thoại", newEmail(), "12345", "abc123");
        registerPage.clickSave();

        assertFalse(registerPage.isPhoneValid(), "Số điện thoại 5 chữ số phải không hợp lệ");
        assertTrue(registerPage.isFormDisplayed());
    }

    /**
     * Mật khẩu quá ngắn.
     * Các bước: nhập mật khẩu 3 ký tự (tối thiểu 6), bấm Lưu.
     * Mong đợi: trình duyệt chặn gửi form, vẫn ở form đăng ký.
     */
    @Test
    @DisplayName("Mật khẩu ngắn hơn 6 ký tự -> form bị chặn")
    void registerWithShortPasswordIsBlocked() {
        registerPage.fillForm("Mật Khẩu Ngắn", newEmail(), newPhone(), "abc");
        registerPage.clickSave();

        assertFalse(registerPage.isPasswordValid(), "Mật khẩu 3 ký tự phải không hợp lệ");
        assertTrue(registerPage.isFormDisplayed());
    }

    /**
     * Email sai định dạng.
     * Các bước: nhập email thiếu dấu @, bấm Lưu.
     * Mong đợi: trình duyệt chặn gửi form vì ô email không hợp lệ.
     */
    @Test
    @DisplayName("Email sai định dạng -> form bị chặn")
    void registerWithInvalidEmailIsBlocked() {
        registerPage.fillForm("Sai Email", "email-khong-co-a-cong", newPhone(), "abc123");
        registerPage.clickSave();

        assertFalse(registerPage.isEmailValid(), "Email thiếu @ phải không hợp lệ");
        assertTrue(registerPage.isFormDisplayed());
    }

    /**
     * Bỏ trống toàn bộ form.
     * Các bước: không nhập gì, bấm Lưu.
     * Mong đợi: trình duyệt chặn gửi form vì họ tên bắt buộc nhập.
     */
    @Test
    @DisplayName("Bỏ trống form -> form bị chặn")
    void registerWithEmptyFormIsBlocked() {
        registerPage.fillForm("", "", "", "");
        registerPage.clickSave();

        assertFalse(registerPage.isFullNameValid(), "Họ tên rỗng phải không hợp lệ");
        assertTrue(registerPage.isFormDisplayed());
    }

    /** Sinh email mới chưa từng dùng. */
    private String newEmail() {
        return "selenium." + unique() + "@polycoffee.vn";
    }

    /** Sinh email mới cho test sẽ tạo tài khoản thật, ghi nhớ để khóa lại sau test. */
    private String newCreatedEmail() {
        String email = newEmail();
        createdEmails.add(email);
        return email;
    }

    /** Sinh số điện thoại hợp lệ (10 chữ số, bắt đầu bằng 0). */
    private String newPhone() {
        return "09" + String.format("%08d", Long.parseLong(unique()) % 100_000_000L);
    }
}
