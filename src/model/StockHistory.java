package model;

import java.time.LocalDateTime;

public class StockHistory {
    private int id;
    private int stockId;
    private int userId;
    private ChangeType changeType;
    private int quantityChange;
    private double oldPrice;
    private double newPrice;
    private String reason;
    private LocalDateTime timestamp;

    public enum ChangeType {
        PURCHASE("Purchase"),
        SALE("Sale"),
        ADJUSTMENT("Manual Adjustment"),
        STOCK_COUNT("Inventory Count"),
        RETURN("Return"),
        DAMAGED("Damaged/Lost");

        private final String displayName;

        ChangeType(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() { return displayName; }
    }

    public StockHistory(int id, int stockId, int userId, ChangeType changeType, 
                      int quantityChange, double oldPrice, double newPrice, String reason) {
        this.id = id;
        this.stockId = stockId;
        this.userId = userId;
        this.changeType = changeType;
        this.quantityChange = quantityChange;
        this.oldPrice = oldPrice;
        this.newPrice = newPrice;
        this.reason = reason;
        this.timestamp = LocalDateTime.now();
    }

    // Getters
    public int getId() { return id; }
    public int getStockId() { return stockId; }
    public int getUserId() { return userId; }
    public ChangeType getChangeType() { return changeType; }
    public int getQuantityChange() { return quantityChange; }
    public double getOldPrice() { return oldPrice; }
    public double getNewPrice() { return newPrice; }
    public String getReason() { return reason; }
    public LocalDateTime getTimestamp() { return timestamp; }
}