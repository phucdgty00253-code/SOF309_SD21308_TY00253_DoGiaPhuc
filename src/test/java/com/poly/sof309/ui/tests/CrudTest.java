package com.poly.sof309.ui.tests;

import com.poly.sof309.ui.pages.CrudPage;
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
 * Kịch bản Selenium cho chức năng CRUD "Quản lý đồ uống" (dùng CrudPage):
 * Create (thêm), Read (danh sách + tìm kiếm), Update (sửa), Delete (xóa).
 * Mỗi test đăng nhập quản lý, tự tạo dữ liệu riêng (tên duy nhất theo thời gian) và dọn lại sau khi chạy.
 */
class CrudTest extends BaseUiTest {

    private CrudPage crudPage;
    /** Tên các đồ uống test đã tạo, sẽ bị xóa sau mỗi test nếu còn sót lại. */
    private final List<String> createdDrinks = new ArrayList<>();

    /** Đăng nhập quản lý rồi mở danh sách đồ uống. */
    @BeforeEach
    void openDrinkList() {
        loginAsManager();
        crudPage = new CrudPage(driver, BASE_URL).openList();
    }

    /** Dọn dữ liệu: xóa các đồ uống do test tạo ra mà test chưa tự xóa. */
    @AfterEach
    void deleteLeftoverDrinks() {
        for (String name : createdDrinks) {
            try {
                crudPage.openList().search(name);
                if (crudPage.isDrinkListed(name)) {
                    crudPage.deleteDrink(name);
                }
            } catch (RuntimeException e) {
                System.err.println("Không dọn được đồ uống test '" + name + "': " + e.getMessage());
            }
        }
    }

    // ===================== CREATE =====================

    /**
     * Thêm mới đồ uống với dữ liệu hợp lệ.
     * Các bước: mở danh sách, bấm "Thêm đồ uống", điền tên / loại / giá / mô tả, bấm Lưu.
     * Mong đợi: hiện "Đã thêm đồ uống." và đồ uống mới có trong danh sách đúng giá, đúng loại, đang bán.
     */
    @Test
    @DisplayName("CREATE: thêm đồ uống hợp lệ -> có trong danh sách")
    void createDrinkSucceeds() {
        String name = newDrinkName("Tạo");

        crudPage.addDrink(name, "Cà phê", "35000", "Đồ uống do Selenium tạo");

        assertEquals("Đã thêm đồ uống.", crudPage.getSuccessMessage());
        crudPage.search(name);
        assertTrue(crudPage.isDrinkListed(name), "Đồ uống mới phải nằm trong danh sách");
        assertEquals(35000, crudPage.getPriceOf(name));
        assertEquals("Cà phê", crudPage.getCategoryOf(name));
        assertEquals("Đang bán", crudPage.getStatusOf(name));
    }

    /**
     * Thêm đồ uống trùng tên.
     * Các bước: thêm một đồ uống, rồi thêm tiếp đồ uống thứ hai cùng tên.
     * Mong đợi: lần hai bị từ chối với "Tên đồ uống đã tồn tại." và ở lại form.
     */
    @Test
    @DisplayName("CREATE: trùng tên đồ uống -> báo lỗi")
    void createDuplicateNameShowsError() {
        String name = newDrinkName("Trùng");
        crudPage.addDrink(name, "Trà", "30000", "Bản gốc");
        assertEquals("Đã thêm đồ uống.", crudPage.getSuccessMessage());

        crudPage.addDrink(name, "Trà", "31000", "Bản trùng tên");

        assertEquals("Tên đồ uống đã tồn tại.", crudPage.getErrorMessage());
        assertTrue(crudPage.isFormDisplayed(), "Phải ở lại form khi lưu lỗi");
    }

    /**
     * Thêm đồ uống với giá dưới mức tối thiểu.
     * Các bước: nhập giá 500 (cho phép 1.000 - 1.000.000), bấm Lưu.
     * Mong đợi: trình duyệt chặn gửi form vì giá sai, vẫn ở form.
     */
    @Test
    @DisplayName("CREATE: giá dưới 1.000 -> form bị chặn")
    void createWithPriceBelowMinimumIsBlocked() {
        crudPage.openAddForm().fillForm(newDrinkName("Giá thấp"), "Cà phê", "500", "Giá không hợp lệ");
        crudPage.save();

        assertFalse(crudPage.isPriceValid(), "Giá 500 phải không hợp lệ (min 1000)");
        assertTrue(crudPage.isFormDisplayed());
    }

    /**
     * Thêm đồ uống với giá vượt mức tối đa.
     * Các bước: nhập giá 1.000.001, bấm Lưu.
     * Mong đợi: trình duyệt chặn gửi form, vẫn ở form.
     */
    @Test
    @DisplayName("CREATE: giá trên 1.000.000 -> form bị chặn")
    void createWithPriceAboveMaximumIsBlocked() {
        crudPage.openAddForm().fillForm(newDrinkName("Giá cao"), "Cà phê", "1000001", "Giá không hợp lệ");
        crudPage.save();

        assertFalse(crudPage.isPriceValid(), "Giá 1.000.001 phải không hợp lệ (max 1000000)");
        assertTrue(crudPage.isFormDisplayed());
    }

    /**
     * Thêm đồ uống bỏ trống tên.
     * Các bước: để trống tên, điền các trường khác, bấm Lưu.
     * Mong đợi: trình duyệt chặn gửi form vì tên bắt buộc.
     */
    @Test
    @DisplayName("CREATE: bỏ trống tên -> form bị chặn")
    void createWithEmptyNameIsBlocked() {
        crudPage.openAddForm().fillForm("", "Cà phê", "30000", "Thiếu tên");
        crudPage.save();

        assertFalse(crudPage.isNameValid(), "Tên rỗng phải không hợp lệ");
        assertTrue(crudPage.isFormDisplayed());
    }

    // ===================== READ =====================

    /**
     * Tìm kiếm theo từ khóa có kết quả.
     * Các bước: thêm một đồ uống có tên duy nhất, nhập tên đó vào ô tìm kiếm, bấm Tìm.
     * Mong đợi: bảng chỉ còn đúng đồ uống vừa thêm.
     */
    @Test
    @DisplayName("READ: tìm theo tên có kết quả -> hiện đúng đồ uống")
    void searchFindsExistingDrink() {
        String name = newDrinkName("Tìm");
        crudPage.addDrink(name, "Nước ép", "28000", "Để tìm kiếm");
        assertEquals("Đã thêm đồ uống.", crudPage.getSuccessMessage());

        crudPage.search(name);

        assertTrue(crudPage.isDrinkListed(name));
        assertEquals(1, crudPage.countRows(), "Chỉ có đúng 1 đồ uống khớp tên duy nhất");
    }

    /**
     * Tìm kiếm theo từ khóa không có kết quả.
     * Các bước: nhập một từ khóa không đồ uống nào có, bấm Tìm.
     * Mong đợi: bảng không có dòng nào.
     */
    @Test
    @DisplayName("READ: tìm từ khóa không tồn tại -> bảng rỗng")
    void searchWithNoMatchShowsEmptyTable() {
        crudPage.search("khong-co-do-uong-nay-" + unique());

        assertEquals(0, crudPage.countRows());
    }

    // ===================== UPDATE =====================

    /**
     * Sửa đồ uống.
     * Các bước: thêm đồ uống, tìm theo tên, bấm "Sửa", đổi tên và giá, bấm Lưu.
     * Mong đợi: hiện "Đã cập nhật đồ uống."; danh sách có tên mới với giá mới, không còn tên cũ.
     */
    @Test
    @DisplayName("UPDATE: sửa tên và giá -> danh sách cập nhật")
    void updateDrinkSucceeds() {
        String oldName = newDrinkName("Cũ");
        String newName = newDrinkName("Mới");
        crudPage.addDrink(oldName, "Đá xay", "40000", "Sẽ được sửa");
        assertEquals("Đã thêm đồ uống.", crudPage.getSuccessMessage());
        createdDrinks.add(newName); // sau khi sửa, tên mới mới là tên cần dọn

        crudPage.editDrink(oldName, newName, "55000");

        assertEquals("Đã cập nhật đồ uống.", crudPage.getSuccessMessage());
        crudPage.search(newName);
        assertTrue(crudPage.isDrinkListed(newName), "Tên mới phải có trong danh sách");
        assertEquals(55000, crudPage.getPriceOf(newName));
        crudPage.search(oldName);
        assertFalse(crudPage.isDrinkListed(oldName), "Tên cũ không còn trong danh sách");
    }

    /**
     * Chuyển đồ uống sang ngừng bán.
     * Các bước: thêm đồ uống (mặc định đang bán), mở form sửa, bỏ chọn "Đang bán", bấm Lưu.
     * Mong đợi: trạng thái của đồ uống trong danh sách là "Ngừng bán".
     */
    @Test
    @DisplayName("UPDATE: bỏ chọn Đang bán -> trạng thái Ngừng bán")
    void updateDrinkToInactive() {
        String name = newDrinkName("Ngừng bán");
        crudPage.addDrink(name, "Trà", "33000", "Sẽ ngừng bán");
        assertEquals("Đã thêm đồ uống.", crudPage.getSuccessMessage());

        crudPage.openEditForm(name).setActive(false).save();

        assertEquals("Đã cập nhật đồ uống.", crudPage.getSuccessMessage());
        crudPage.search(name);
        assertEquals("Ngừng bán", crudPage.getStatusOf(name));
    }

    // ===================== DELETE =====================

    /**
     * Xóa đồ uống chưa từng bán.
     * Các bước: thêm đồ uống, tìm theo tên, bấm Xóa, xác nhận hộp thoại "Xóa đồ uống này?".
     * Mong đợi: hiện "Đã xóa đồ uống." và đồ uống không còn trong danh sách.
     */
    @Test
    @DisplayName("DELETE: xóa đồ uống chưa bán -> biến mất khỏi danh sách")
    void deleteDrinkSucceeds() {
        String name = newDrinkName("Xóa");
        crudPage.addDrink(name, "Cà phê", "26000", "Sẽ bị xóa");
        assertEquals("Đã thêm đồ uống.", crudPage.getSuccessMessage());

        crudPage.deleteDrink(name);

        assertEquals("Đã xóa đồ uống.", crudPage.getSuccessMessage());
        crudPage.search(name);
        assertFalse(crudPage.isDrinkListed(name), "Đồ uống đã xóa không còn trong danh sách");
    }

    /**
     * Không xóa được đồ uống đã được bán.
     * Các bước: tìm "Cà phê đen đá" (dữ liệu mẫu đã nằm trong hóa đơn), bấm Xóa, xác nhận.
     * Mong đợi: hệ thống từ chối bằng thông báo lỗi và đồ uống vẫn còn trong danh sách.
     */
    @Test
    @DisplayName("DELETE: đồ uống đã bán -> không xóa được")
    void deleteSoldDrinkIsRejected() {
        String soldDrink = "Cà phê đen đá";

        crudPage.deleteDrink(soldDrink);

        assertEquals("Không thể xóa đồ uống đã được bán. Hãy chuyển sang ngừng bán.", crudPage.getErrorMessage());
        crudPage.search(soldDrink);
        assertTrue(crudPage.isDrinkListed(soldDrink), "Đồ uống đã bán phải vẫn còn");
    }

    /** Sinh tên đồ uống duy nhất và ghi nhớ để dọn sau test. */
    private String newDrinkName(String label) {
        String name = "Selenium " + label + " " + unique();
        createdDrinks.add(name);
        return name;
    }
}
