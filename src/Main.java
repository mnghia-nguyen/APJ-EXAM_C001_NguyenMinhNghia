import java.io.PrintStream;
import java.util.Scanner;

public class Main {
    public static void main(String[] args)throws Exception {
        System.setOut(new PrintStream(System.out, true, "UTF-8"));
        Scanner scanner = new Scanner(System.in);
        ContactManager manager = new ContactManager();

        while (true) {
            System.out.println("\n--- CHƯƠNG TRÌNH QUẢN LÝ DANH BẠ ---");
            System.out.println("1. Xem danh sách");
            System.out.println("2. Thêm mới");
            System.out.println("3. Cập nhật");
            System.out.println("4. Xoá");
            System.out.println("5. Tìm kiếm");
            System.out.println("6. Đọc từ file");
            System.out.println("7. Ghi vào file");
            System.out.println("8. Thoát");
            System.out.print("Chọn chức năng: ");

            String choice = scanner.nextLine();

            switch (choice) {
                case "1": manager.displayContacts(); break;
                case "2": manager.addContact(); break;
                case "3": manager.updateContact(); break;
                case "4": manager.deleteContact(); break;
                case "5": manager.searchContact(); break;
                case "6": manager.readFromFile(); break;
                case "7": manager.writeToFile(); break;
                case "8":
                    System.out.println("Thoát chương trình.");
                    System.exit(0);
                default: System.out.println("Chức năng không hợp lệ!");
            }
        }
    }
}