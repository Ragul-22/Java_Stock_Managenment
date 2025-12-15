package model;

public class Supplier {
    private int id;
    private String name;
    private String contact;
    private String email;
    private String phone;
    private boolean active = true;

    public Supplier(int id, String name, String contact, String email, String phone) {
        this.id = id;
        this.name = name;
        this.contact = contact;
        this.email = email;
        this.phone = phone;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getContact() { return contact; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public boolean isActive() { return active; }

    public void setName(String name) { this.name = name; }
    public void setContact(String contact) { this.contact = contact; }
    public void setEmail(String email) { this.email = email; }
    public void setPhone(String phone) { this.phone = phone; }
    public void setActive(boolean active) { this.active = active; }

    @Override
    public String toString() {
        return name + " (" + contact + ")";
    }
}