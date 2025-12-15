package model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Stock {
    private int id;
    private String name;
    private String category;
    private int quantity;
    private double price;
    private int reorderLevel;
    private LocalDateTime dateAdded;
    private LocalDateTime lastUpdated;

    public Stock(int id, String name, String category, int quantity, double price, int reorderLevel) {
        this.id = id;
        this.name = name;
        this.category = category != null ? category : "General";
        this.quantity = quantity;
        this.price = price;
        this.reorderLevel = reorderLevel;
        this.dateAdded = LocalDateTime.now();
        this.lastUpdated = LocalDateTime.now();
    }

    // Backward compatibility constructor
    public Stock(int id, String name, int quantity, double price) {
        this(id, name, "General", quantity, price, 5);
    }

    // Getters
    public int getId() { return id; }
    public String getName() { return name; }
    public String getCategory() { return category; }
    public int getQuantity() { return quantity; }
    public double getPrice() { return price; }
    public int getReorderLevel() { return reorderLevel; }
    public LocalDateTime getDateAdded() { return dateAdded; }
    public LocalDateTime getLastUpdated() { return lastUpdated; }
    
    // Package-private setter for id used during imports
    void setId(int id) { this.id = id; }

    // Setters
    public void setQuantity(int quantity) { 
        this.quantity = quantity; 
        this.lastUpdated = LocalDateTime.now();
    }
    public void setPrice(double price) { 
        this.price = price; 
        this.lastUpdated = LocalDateTime.now();
    }
    public void setCategory(String category) { 
        this.category = category; 
        this.lastUpdated = LocalDateTime.now();
    }
    public void setReorderLevel(int reorderLevel) { 
        this.reorderLevel = reorderLevel; 
        this.lastUpdated = LocalDateTime.now();
    }

    // Business logic methods
    public boolean isLowStock() {
        return quantity <= reorderLevel;
    }

    public double getTotalValue() {
        return quantity * price;
    }

    public String getFormattedDateAdded() {
        return dateAdded.format(DateTimeFormatter.ofPattern("MM/dd/yyyy HH:mm"));
    }

    public String getFormattedLastUpdated() {
        return lastUpdated.format(DateTimeFormatter.ofPattern("MM/dd/yyyy HH:mm"));
    }
}
