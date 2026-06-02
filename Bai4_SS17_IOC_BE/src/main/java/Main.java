import java.util.Scanner;

public class Main {
    private static final Scanner scanner = new Scanner(System.in);
    private static final OrderManager manager = new OrderManager();

    public static void main(String[] args) {
        while (true) {
            System.out.println("1. Them san pham moi");
            System.out.println("2. Them khach hang moi");
            System.out.println("3. Cap nhat thong tin khach hang");
            System.out.println("4. Tao don hang moi (Mua hang)");
            System.out.println("5. Hien thi danh sach toan bo don hang");
            System.out.println("6. Tim kiem don hang theo ID khach");
            System.out.println("0. Thoat");
            System.out.print("Nhap lua chon cua ban: ");

            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1": handleAddProduct(); break;
                case "2": handleAddCustomer(); break;
                case "3": handleUpdateCustomer(); break;
                case "4": handleCreateOrder(); break;
                case "5": manager.listAllOrders(); break;
                case "6": handleSearchOrders(); break;
                case "0": System.out.println("Tam biet!"); scanner.close(); return;
                default: System.out.println("Loi: Lua chon khong hop le!");
            }
        }
    }

    private static void handleAddProduct() {
        try {
            System.out.print("Nhap ten san pham: ");
            String name = scanner.nextLine().trim();
            if (name.isEmpty()) throw new Exception("Ten khong duoc de trong!");

            System.out.print("Nhap gia san pham (VND): ");
            double price = Double.parseDouble(scanner.nextLine().trim());

            manager.addProduct(new Product(name, price));
        } catch (NumberFormatException e) { System.out.println("Loi: Gia phai la so!");
        } catch (Exception e) { System.out.println(e.getMessage()); }
    }

    private static void handleAddCustomer() {
        try {
            System.out.print("Nhap ten khach hang: ");
            String name = scanner.nextLine().trim();
            System.out.print("Nhap email: ");
            String email = scanner.nextLine().trim();
            if (name.isEmpty() || email.isEmpty()) throw new Exception("Thong tin khong duoc de trong!");

            manager.addCustomer(new Customer(name, email));
        } catch (Exception e) { System.out.println(e.getMessage()); }
    }

    private static void handleUpdateCustomer() {
        try {
            System.out.print("Nhap ID khach can sua: ");
            int id = Integer.parseInt(scanner.nextLine().trim());
            System.out.print("Nhap ten moi: ");
            String name = scanner.nextLine().trim();
            System.out.print("Nhap email moi: ");
            String email = scanner.nextLine().trim();

            manager.updateCustomer(id, new Customer(name, email));
        } catch (Exception e) { System.out.println("Loi nhap lieu!"); }
    }

    private static void handleCreateOrder() {
        try {
            System.out.print("Nhap ID khach hang mua: ");
            int customerId = Integer.parseInt(scanner.nextLine().trim());

            System.out.print("Nhap ID san pham muon mua: ");
            int productId = Integer.parseInt(scanner.nextLine().trim());

            double price = manager.getProductPrice(productId);
            if (price <= 0) {
                System.out.println("Loi: Khong tim thay san pham hoac san pham chua co gia!");
                return;
            }

            System.out.print("Nhap so luong muon mua: ");
            int quantity = Integer.parseInt(scanner.nextLine().trim());
            if (quantity <= 0) throw new Exception("So luong phai lon hon 0!");

            double totalAmount = price * quantity;

            java.sql.Date currentDate = new java.sql.Date(System.currentTimeMillis());

            manager.createOrder(new Order(customerId, currentDate, totalAmount));

        } catch (NumberFormatException e) { System.out.println("Loi: ID va So luong phai la so!");
        } catch (Exception e) { System.out.println(e.getMessage()); }
    }

    private static void handleSearchOrders() {
        try {
            System.out.print("Nhap ID khach hang de tim don: ");
            int customerId = Integer.parseInt(scanner.nextLine().trim());
            manager.getOrdersByCustomer(customerId);
        } catch (Exception e) { System.out.println("Loi: ID phai la so!"); }
    }
}