package model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Transaction {
    public enum Type { PURCHASE, SALE, ADJUSTMENT, RETURN_INBOUND, RETURN_OUTBOUND }

    private int id;
    private Type type;
    private int userId;
    private LocalDateTime date;
    private String reference;
    private double totalAmount;
    private List<TransactionItem> items = new ArrayList<>();

    public Transaction(int id, Type type, int userId, String reference) {
        this.id = id;
        this.type = type;
        this.userId = userId;
        this.date = LocalDateTime.now();
        this.reference = reference;
    }

    public int getId() { return id; }
    public Type getType() { return type; }
    public int getUserId() { return userId; }
    public LocalDateTime getDate() { return date; }
    public String getReference() { return reference; }
    public double getTotalAmount() { return totalAmount; }
    public List<TransactionItem> getItems() { return items; }

    public void addItem(TransactionItem item) { items.add(item); recalc(); }
    public void removeItem(TransactionItem item) { items.remove(item); recalc(); }

    private void recalc() {
        totalAmount = items.stream().mapToDouble(i -> i.getPrice() * i.getQuantity()).sum();
    }

    @Override
    public String toString() {
        return type + " #" + id + " - " + date.toLocalDate() + " - $" + String.format("%.2f", totalAmount);
    }
}