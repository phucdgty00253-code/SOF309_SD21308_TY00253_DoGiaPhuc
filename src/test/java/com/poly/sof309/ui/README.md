# Selenium UI Test - Page Object Model (Tuần 3)

```text
ui/
├── pages/                  # Page Object: CHỈ nơi chứa By locator + thao tác với trang
│   ├── BasePage.java       # WebDriverWait, click/type/chờ alert... (không dùng Thread.sleep)
│   ├── LoginPage.java      # /auth/login
│   ├── RegisterPage.java   # đăng ký tài khoản nhân viên: /manager/staff/form
│   └── CrudPage.java       # CRUD đồ uống: /manager/drinks
└── tests/                  # Kịch bản test: KHÔNG chứa locator, chỉ gọi Page và assert
    ├── BaseUiTest.java     # mở/đóng Chrome, cấu hình chung
    ├── LoginTest.java      # 9 test: đăng nhập, sai mật khẩu, khóa, đăng xuất, phân quyền
    ├── RegisterTest.java   # 7 test: đăng ký hợp lệ, trùng email, sai định dạng, đăng nhập bằng tài khoản mới
    └── CrudTest.java       # 11 test: thêm, tìm, sửa, xóa, kiểm tra biên giá / tên / trùng tên
```

PolyCoffee không có trang tự đăng ký công khai, nên `RegisterPage` là form quản lý tạo tài khoản nhân viên.

## Chạy test

1. Chạy web (Tomcat + SQL Server theo `database/polycoffee.sql`), mặc định `http://localhost:8080/polycoffee`.
2. Chạy:

```bash
mvn test -Dtest="com.poly.sof309.ui.tests.*Test"
```

Chrome tự bật lên, tự gõ phím, tự click. Không cần cài driver hay thư viện thủ công: `mvn` tự tải Selenium,
JUnit 5 và Selenium Manager tự tải chromedriver đúng bản Chrome (lần đầu cần Internet).

| Tùy chọn | Ý nghĩa |
| :--- | :--- |
| `-Dbase.url=http://localhost:8081/polycoffee` | web chạy ở địa chỉ/cổng khác (hoặc biến môi trường `BASE_URL`) |
| `-Dheadless=true` | chạy Chrome ẩn (tự bật khi có biến môi trường `CI`) |

Nếu web chưa chạy, test UI được **bỏ qua** kèm thông báo (không báo lỗi) nên `mvn test` chung vẫn xanh.

Dữ liệu test dùng tên/email duy nhất theo thời gian và tự dọn: đồ uống test bị xóa; tài khoản nhân viên test được
khóa lại (web không có chức năng xóa nhân viên).
