public class ContactModel {
    private String name, role, phone, imageRes; // imageRes yahan drawable name hoga

    public ContactModel(String name, String role, String phone) {
        this.name = name;
        this.role = role;
        this.phone = phone;
    }
    // Getters
    public String getName() { return name; }
    public String getRole() { return role; }
    public String getPhone() { return phone; }
}