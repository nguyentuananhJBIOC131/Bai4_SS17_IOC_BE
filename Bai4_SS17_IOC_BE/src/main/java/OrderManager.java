import java.sql.*;

public class OrderManager {
    private static final String URL = "jdbc:postgresql://localhost:5432/Bai4_SS17_IOC_BE";
    private static final String USER = "postgres";
    private static final String PASS = "oigioioi123";

    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASS);
    }

    public void addProduct(Product p) {
        String sql = "SELECT add_product_func(?, ?::DECIMAL)";
        try (Connection conn = getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, p.getName());
            pstmt.setDouble(2, p.getPrice());
            ResultSet rs = pstmt.executeQuery();
            if (rs.next() && rs.getBoolean(1)) System.out.println(">>> Them san pham thanh cong!");
            else System.out.println("Loi: San pham nay da ton tai!");
        } catch (SQLException e) { System.out.println("Loi: " + e.getMessage()); }
    }

    public void addCustomer(Customer c) {
        String sql = "SELECT add_customer_func(?, ?)";
        try (Connection conn = getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, c.getName());
            pstmt.setString(2, c.getEmail());
            ResultSet rs = pstmt.executeQuery();
            if (rs.next() && rs.getBoolean(1)) System.out.println(">>> Them khach hang thanh cong!");
            else System.out.println("Loi: Email khach hang da ton tai!");
        } catch (SQLException e) { System.out.println("Loi: " + e.getMessage()); }
    }

    public void updateCustomer(int id, Customer c) {
        String sql = "SELECT update_customer_func(?, ?, ?)";
        try (Connection conn = getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            pstmt.setString(2, c.getName());
            pstmt.setString(3, c.getEmail());
            ResultSet rs = pstmt.executeQuery();
            if (rs.next() && rs.getBoolean(1)) System.out.println(">>> Cap nhat thanh cong!");
            else System.out.println("Loi: Khong tim thay khach hang co ID: " + id);
        } catch (SQLException e) { System.out.println("Loi: " + e.getMessage()); }
    }

    public double getProductPrice(int productId) {
        String sql = "SELECT get_product_price(?)";
        try (Connection conn = getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, productId);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) return rs.getDouble(1);
        } catch (SQLException e) { System.out.println("Loi: " + e.getMessage()); }
        return -1; // Trả về -1 nếu lỗi hoặc không tồn tại
    }

    public void createOrder(Order o) {
        String sql = "SELECT create_order_func(?, ?, ?::DECIMAL)";
        try (Connection conn = getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, o.getCustomerId());
            pstmt.setDate(2, o.getOrderDate());
            pstmt.setDouble(3, o.getTotalAmount());
            ResultSet rs = pstmt.executeQuery();
            if (rs.next() && rs.getBoolean(1)) System.out.println(">>> Tao don hang thanh cong! Tong tien: " + o.getTotalAmount() + " VND");
            else System.out.println("Loi: Khong the tao don, ma Khach hang khong hop le!");
        } catch (SQLException e) { System.out.println("Loi: " + e.getMessage()); }
    }

    public void listAllOrders() {
        String sql = "SELECT * FROM list_all_orders()";
        executeOrderSelect(sql, -1);
    }

    public void getOrdersByCustomer(int customerId) {
        String sql = "SELECT * FROM get_orders_by_customer(?)";
        executeOrderSelect(sql, customerId);
    }

    private void executeOrderSelect(String sql, int param) {
        try (Connection conn = getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            if (param != -1) pstmt.setInt(1, param);
            ResultSet rs = pstmt.executeQuery();

            System.out.println("DANH SACH DON HANG");
            boolean found = false;
            while (rs.next()) {
                found = true;
                System.out.printf("Ma Don: %d | Khach Hang: %s | Ngay dat: %s | Tong tien: %.2f VND%n",
                        rs.getInt("order_id"), rs.getString("customer_name"),
                        rs.getDate("order_date"), rs.getDouble("total_amount"));
            }
            if (!found) System.out.println("Khong co du lieu don hang!");
        } catch (SQLException e) { System.out.println("Loi: " + e.getMessage()); }
    }
}