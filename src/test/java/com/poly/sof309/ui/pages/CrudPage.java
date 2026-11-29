package com.poly.sof309.ui.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;

/**
 * Page Object của chức năng CRUD "Quản lý đồ uống" (/manager/drinks).
 * Gồm danh sách + tìm kiếm (manager/drink/list.jsp) và form thêm / sửa (manager/drink/form.jsp).
 * Cần đăng nhập bằng tài khoản quản lý trước khi dùng.
 */
public class CrudPage extends BasePage {

    private static final String LIST_PATH = "/manager/drinks";

    // --- Locator danh sách ---
    private static final By SEARCH_KEYWORD = By.name("keyword");
    private static final By BTN_SEARCH = By.xpath("//form[contains(@class,'inline')]//button[@type='submit']");
    private static final By LINK_ADD = By.linkText("Thêm đồ uống");
    private static final By TABLE = By.cssSelector("div.table-wrap table");

    // --- Locator form thêm / sửa ---
    private static final By NAME = By.id("name");
    private static final By CATEGORY = By.id("categoryId");
    private static final By PRICE = By.id("price");
    private static final By DESCRIPTION = By.id("description");
    private static final By ACTIVE = By.name("active");
    private static final By BTN_SAVE = By.xpath("//section[contains(@class,'panel')]//button[@type='submit']");

    public CrudPage(WebDriver driver, String baseUrl) {
        super(driver, baseUrl);
    }

    // ================= READ: danh sách + tìm kiếm =================

    /** Mở danh sách đồ uống. */
    public CrudPage openList() {
        open(LIST_PATH);
        waitVisible(TABLE);
        return this;
    }

    /** Tìm đồ uống theo từ khóa tên; chờ trang tải lại với kết quả lọc. */
    public CrudPage search(String keyword) {
        WebElement oldTable = waitVisible(TABLE);
        type(SEARCH_KEYWORD, keyword);
        click(BTN_SEARCH);
        wait.until(ExpectedConditions.stalenessOf(oldTable));
        waitVisible(TABLE);
        return this;
    }

    /** Đồ uống có nằm trong bảng hiện tại không. */
    public boolean isDrinkListed(String name) {
        return !driver.findElements(rowOf(name)).isEmpty();
    }

    /** Số dòng dữ liệu đang có trong bảng. */
    public int countRows() {
        return driver.findElements(By.cssSelector("div.table-wrap tbody tr")).size();
    }

    /** Giá (đồng) của đồ uống trong bảng. Chỉ lấy chữ số vì dấu phân cách nghìn phụ thuộc ngôn ngữ trình duyệt. */
    public int getPriceOf(String name) {
        String text = driver.findElement(rowOf(name)).findElement(By.xpath("./td[4]")).getText();
        return Integer.parseInt(text.replaceAll("\\D", ""));
    }

    /** Tên loại của đồ uống trong bảng. */
    public String getCategoryOf(String name) {
        return driver.findElement(rowOf(name)).findElement(By.xpath("./td[3]")).getText().trim();
    }

    /** Trạng thái ("Đang bán" / "Ngừng bán") của đồ uống trong bảng. */
    public String getStatusOf(String name) {
        return driver.findElement(rowOf(name)).findElement(By.xpath("./td[5]")).getText().trim();
    }

    // ================= CREATE: thêm mới =================

    /** Từ danh sách, bấm "Thêm đồ uống" để mở form trống. */
    public CrudPage openAddForm() {
        click(LINK_ADD);
        waitVisible(NAME);
        return this;
    }

    /** Điền form (dùng cho cả thêm và sửa), chưa bấm Lưu. */
    public CrudPage fillForm(String name, String category, String price, String description) {
        type(NAME, name);
        if (category != null) {
            new Select(waitVisible(CATEGORY)).selectByVisibleText(category);
        }
        type(PRICE, price);
        type(DESCRIPTION, description);
        return this;
    }

    /** Bấm Lưu. Hệ thống chuyển về danh sách kèm thông báo thành công, hoặc ở lại form kèm thông báo lỗi. */
    public void save() {
        click(BTN_SAVE);
    }

    /** Luồng thêm đồ uống hoàn chỉnh: mở danh sách, mở form, điền, Lưu. */
    public void addDrink(String name, String category, String price, String description) {
        openList();
        openAddForm();
        fillForm(name, category, price, description);
        save();
    }

    // ================= UPDATE: sửa =================

    /** Tìm đồ uống theo tên rồi bấm "Sửa" để mở form cập nhật. */
    public CrudPage openEditForm(String name) {
        openList();
        search(name);
        click(By.xpath(rowXpath(name) + "//a[normalize-space()='Sửa']"));
        waitVisible(NAME);
        return this;
    }

    /** Luồng sửa hoàn chỉnh: đổi tên, giá (mô tả giữ nguyên) rồi Lưu. */
    public void editDrink(String currentName, String newName, String newPrice) {
        openEditForm(currentName);
        type(NAME, newName);
        type(PRICE, newPrice);
        save();
    }

    /** Bật / tắt ô "Đang bán" trong form. */
    public CrudPage setActive(boolean active) {
        WebElement checkbox = waitVisible(ACTIVE);
        if (checkbox.isSelected() != active) {
            checkbox.click();
        }
        return this;
    }

    // ================= DELETE: xóa =================

    /** Luồng xóa hoàn chỉnh: tìm theo tên, bấm Xóa, chấp nhận hộp thoại xác nhận. */
    public void deleteDrink(String name) {
        openList();
        search(name);
        WebElement deleteButton = waitVisible(By.xpath(rowXpath(name) + "//button[contains(@class,'danger')]"));
        deleteButton.click();
        acceptConfirmDialog();
        // Chờ trang danh sách được tải lại sau khi xóa (nút cũ không còn trên trang)
        wait.until(ExpectedConditions.stalenessOf(deleteButton));
    }

    // ================= Ràng buộc form (HTML5) =================

    public boolean isNameValid() {
        return isFieldValid(NAME);
    }

    public boolean isPriceValid() {
        return isFieldValid(PRICE);
    }

    /** Đang ở form thêm / sửa (còn ô tên trên trang). */
    public boolean isFormDisplayed() {
        return isDisplayed(NAME);
    }

    // ================= Locator động =================

    private By rowOf(String name) {
        return By.xpath(rowXpath(name));
    }

    /** XPath tương đối tới dòng của đồ uống: cột 2 (Tên) khớp đúng tên. */
    private String rowXpath(String name) {
        return "//div[contains(@class,'table-wrap')]//tr[td[2][normalize-space()='" + name + "']]";
    }
}
