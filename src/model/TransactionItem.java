package model;

public class TransactionItem {
    private int id;
    private int transactionId;
    private int stockId;
    private int quantity;
    private double price;

    public TransactionItem(int id, int transactionId, int stockId, int quantity, double price) {
        this.id = id;
        this.transactionId = transactionId;
        this.stockId = stockId;
        this.quantity = quantity;
        this.price = price;
    }

    public int getId() { return id; }
    public int getTransactionId() { return transactionId; }
    public int getStockId() { return stockId; }
    public int getQuantity() { return quantity; }
    public double getPrice() { return price; }

    @Override
    public String toString() {
        return "Item: " + stockId + " x" + quantity + " @ $" + price;
    }
}