import java.io.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.util.regex.Pattern;

public class ContactManager {
    private List<Contact> contacts = new ArrayList<>();
    private final String FILE_PATH = "data/contacts.csv";
    private final Scanner scanner = new Scanner(System.in);

    private final String PHONE_REGEX = "^0\\d{9}$";
    private final String EMAIL_REGEX = "^[A-Za-z0-9+_.-]+@(.+)$";

    public void displayContacts() {
        if (contacts.isEmpty()) {
            System.out.println("Danh sách trống!");
            return;
        }
        int count = 0;
        for (Contact c : contacts) {
            System.out.println(c);
            count++;
            if (count % 5 == 0 && count < contacts.size()) {
                System.out.println("--- Nhấn Enter để xem tiếp ---");
                scanner.nextLine();
            }
        }
    }

    public void addContact() {
        String phone = inputPhone(false);
        System.out.print("Nhập nhóm: ");
        String group = scanner.nextLine();
        System.out.print("Nhập họ tên: ");
        String name = scanner.nextLine();
        System.out.print("Nhập giới tính: ");
        String gender = scanner.nextLine();
        System.out.print("Nhập địa chỉ: ");
        String address = scanner.nextLine();
        System.out.print("Nhập ngày sinh: ");
        String dob = scanner.nextLine();
        String email = inputEmail();

        if (group.isEmpty() || name.isEmpty() || gender.isEmpty() || address.isEmpty() || dob.isEmpty()) {
            System.out.println("Lỗi: Các trường không được để trống!");
            return;
        }

        contacts.add(new Contact(phone, group, name, gender, address, dob, email));
        System.out.println("Thêm mới thành công!");
    }

    public void updateContact() {
        System.out.print("Nhập SĐT cần sửa: ");
        String phone = scanner.nextLine();
        if (phone.isEmpty()) return;

        Contact contact = findContactByPhone(phone);
        if (contact == null) {
            System.out.println("Không tìm được danh bạ với số điện thoại trên.");
            return;
        }

        System.out.println("Nhập thông tin mới (Nhấn Enter để giữ nguyên):");

        System.out.print("Nhóm (" + contact.getGroup() + "): ");
        String group = scanner.nextLine();
        if (!group.isEmpty()) contact.setGroup(group);

        System.out.print("Họ tên (" + contact.getFullName() + "): ");
        String name = scanner.nextLine();
        if (!name.isEmpty()) contact.setFullName(name);

        System.out.print("Giới tính (" + contact.getGender() + "): ");
        String gender = scanner.nextLine();
        if (!gender.isEmpty()) contact.setGender(gender);

        System.out.print("Địa chỉ (" + contact.getAddress() + "): ");
        String address = scanner.nextLine();
        if (!address.isEmpty()) contact.setAddress(address);

        System.out.print("Ngày sinh (" + contact.getDob() + "): ");
        String dob = scanner.nextLine();
        if (!dob.isEmpty()) contact.setDob(dob);

        System.out.print("Email (" + contact.getEmail() + "): ");
        String email = inputEmailOptional(contact.getEmail());
        if (!email.isEmpty()) contact.setEmail(email);

        System.out.println("Cập nhật thành công!");
    }

    public void deleteContact() {
        System.out.print("Nhập SĐT muốn xóa: ");
        String phone = scanner.nextLine();
        if (phone.isEmpty()) return;

        Contact contact = findContactByPhone(phone);
        if (contact == null) {
            System.out.println("Không tìm được danh bạ với số điện thoại trên.");
            return;
        }

        System.out.print("Bạn có chắc muốn xóa? (Y/N): ");
        String confirm = scanner.nextLine();
        if (confirm.equalsIgnoreCase("Y")) {
            contacts.remove(contact);
            System.out.println("Đã xóa thành công!");
            displayContacts();
        } else {
            System.out.println("Hủy thao tác xóa.");
        }
    }

    public void searchContact() {
        System.out.print("Nhập SĐT hoặc Họ tên để tìm: ");
        String keyword = scanner.nextLine().toLowerCase();
        boolean found = false;
        for (Contact c : contacts) {
            if (c.getPhoneNumber().contains(keyword) || c.getFullName().toLowerCase().contains(keyword)) {
                System.out.println(c);
                found = true;
            }
        }
        if (!found) System.out.println("Không tìm thấy kết quả nào.");
    }

    public void readFromFile() {
        System.out.print("Cảnh báo: Dữ liệu hiện tại trong bộ nhớ sẽ bị mất. Tiếp tục? (Y/N): ");
        if (!scanner.nextLine().equalsIgnoreCase("Y")) return;

        contacts.clear();
        File file = new File(FILE_PATH);
        if (!file.exists()) {
            System.out.println("File không tồn tại! Hãy tạo thư mục 'data' và file 'contacts.csv'.");
            return;
        }

        try (BufferedReader br = new BufferedReader(new InputStreamReader(new FileInputStream(file), "UTF-8"))) {
            String line = br.readLine();
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] data = line.split(",");
                if (data.length == 7) {
                    contacts.add(new Contact(
                            data[0].trim(), data[1].trim(), data[2].trim(),
                            data[3].trim(), data[4].trim(), data[5].trim(), data[6].trim()
                    ));
                }
            }
            System.out.println("Đọc file thành công!");
        } catch (IOException e) {
            System.out.println("Lỗi đọc file: " + e.getMessage());
        }
    }

    public void writeToFile() {
        System.out.print("Cảnh báo: Dữ liệu trong file sẽ bị ghi đè. Tiếp tục? (Y/N): ");
        if (!scanner.nextLine().equalsIgnoreCase("Y")) return;

        File directory = new File("data");
        if (!directory.exists()) directory.mkdir();

        try (BufferedWriter bw = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(FILE_PATH), "UTF-8"))) {
            bw.write("Số điện thoại,Nhóm,Họ tên,Giới tính,Địa chỉ,Ngày sinh,Email");
            bw.newLine();
            for (Contact c : contacts) {
                bw.write(c.toCSV());
                bw.newLine();
            }
            System.out.println("Ghi file thành công!");
        } catch (IOException e) {
            System.out.println("Lỗi ghi file: " + e.getMessage());
        }
    }

    private Contact findContactByPhone(String phone) {
        for (Contact c : contacts) {
            if (c.getPhoneNumber().equals(phone)) return c;
        }
        return null;
    }

    private String inputPhone(boolean isUpdate) {
        while (true) {
            System.out.print("Nhập Số điện thoại (bắt buộc, 10 số): ");
            String phone = scanner.nextLine();
            if (Pattern.matches(PHONE_REGEX, phone)) {
                if (!isUpdate && findContactByPhone(phone) != null) {
                    System.out.println("SĐT đã tồn tại!");
                    continue;
                }
                return phone;
            }
            System.out.println("SĐT sai định dạng hoặc chưa nhập!");
        }
    }

    private String inputEmail() {
        while (true) {
            System.out.print("Nhập Email (bắt buộc): ");
            String email = scanner.nextLine();
            if (Pattern.matches(EMAIL_REGEX, email)) return email;
            System.out.println("Email sai định dạng!");
        }
    }

    private String inputEmailOptional(String current) {
        while (true) {
            String email = scanner.nextLine();
            if (email.isEmpty()) return "";
            if (Pattern.matches(EMAIL_REGEX, email)) return email;
            System.out.print("Email sai định dạng! Nhập lại hoặc Enter để bỏ qua: ");
        }
    }
}