package model;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class SupplierManager {
    private List<Supplier> suppliers = new ArrayList<>();
    private int nextId = 1;

    public SupplierManager() {
        // Add sample suppliers
        addSupplier("ABC Electronics", "John Smith", "john@abc-electronics.com", "555-0001");
        addSupplier("Office Supplies Inc", "Jane Doe", "jane@officesupplies.com", "555-0002");
        addSupplier("Furniture World", "Bob Johnson", "bob@furnitureworld.com", "555-0003");
    }

    public List<Supplier> getAllSuppliers() {
        return new ArrayList<>(suppliers);
    }

    public List<Supplier> getActiveSuppliers() {
        return suppliers.stream()
                .filter(Supplier::isActive)
                .collect(ArrayList::new, ArrayList::add, ArrayList::addAll);
    }

    public Optional<Supplier> findSupplierById(int id) {
        return suppliers.stream()
                .filter(supplier -> supplier.getId() == id)
                .findFirst();
    }

    public boolean addSupplier(String name, String contact, String email, String phone) {
        Supplier supplier = new Supplier(nextId++, name, contact, email, phone);
        suppliers.add(supplier);
        return true;
    }

    public boolean updateSupplier(int id, String name, String contact, String email, String phone) {
        Optional<Supplier> supplier = findSupplierById(id);
        if (supplier.isPresent()) {
            Supplier s = supplier.get();
            s.setName(name);
            s.setContact(contact);
            s.setEmail(email);
            s.setPhone(phone);
            return true;
        }
        return false;
    }

    public boolean deactivateSupplier(int id) {
        Optional<Supplier> supplier = findSupplierById(id);
        if (supplier.isPresent()) {
            supplier.get().setActive(false);
            return true;
        }
        return false;
    }

    public List<Supplier> searchSuppliers(String searchTerm) {
        if (searchTerm == null || searchTerm.trim().isEmpty()) {
            return suppliers;
        }
        return suppliers.stream()
                .filter(supplier -> 
                    supplier.getName().toLowerCase().contains(searchTerm.toLowerCase()) ||
                    supplier.getContact().toLowerCase().contains(searchTerm.toLowerCase()) ||
                    supplier.getEmail().toLowerCase().contains(searchTerm.toLowerCase()) ||
                    supplier.getPhone().contains(searchTerm))
                .collect(ArrayList::new, ArrayList::add, ArrayList::addAll);
    }
}