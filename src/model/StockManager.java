package model;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.stream.Collectors;
import java.util.Set;
import java.util.HashSet;

public class StockManager {
    private List<Stock> stocks = new ArrayList<>();
    private int nextId = 1;

    public List<Stock> getStocks() {
        return stocks;
    }

    // Enhanced add stock with category and reorder level
    public void addStock(String name, String category, int quantity, double price, int reorderLevel) {
        stocks.add(new Stock(nextId++, name, category, quantity, price, reorderLevel));
    }

    // Backward compatibility - add stock without category
    public void addStock(String name, int quantity, double price) {
        stocks.add(new Stock(nextId++, name, "General", quantity, price, 5));
    }

    public void removeStock(int id) {
        stocks.removeIf(stock -> stock.getId() == id);
    }

    // Update stock quantity
    public boolean updateStockQuantity(int id, int newQuantity) {
        Stock stock = findStockById(id);
        if (stock != null) {
            stock.setQuantity(newQuantity);
            return true;
        }
        return false;
    }

    // Update stock price
    public boolean updateStockPrice(int id, double newPrice) {
        Stock stock = findStockById(id);
        if (stock != null) {
            stock.setPrice(newPrice);
            return true;
        }
        return false;
    }

    // Find stock by ID
    public Stock findStockById(int id) {
        return stocks.stream()
                .filter(stock -> stock.getId() == id)
                .findFirst()
                .orElse(null);
    }

    // Search stocks by name (case-insensitive)
    public List<Stock> searchStocksByName(String searchTerm) {
        if (searchTerm == null || searchTerm.trim().isEmpty()) {
            return stocks;
        }
        return stocks.stream()
                .filter(stock -> stock.getName().toLowerCase().contains(searchTerm.toLowerCase()))
                .collect(Collectors.toList());
    }

    // Batch operations
    public void batchUpdateQuantities(Map<Integer, Integer> updates, int userId, String reason) {
        for (Map.Entry<Integer, Integer> entry : updates.entrySet()) {
            Stock stock = findStockById(entry.getKey());
            if (stock != null) {
                int oldQuantity = stock.getQuantity();
                stock.setQuantity(entry.getValue());
                
                // Record history
                new StockHistory(nextHistoryId++, stock.getId(), userId, 
                    StockHistory.ChangeType.ADJUSTMENT,
                    entry.getValue() - oldQuantity, 
                    stock.getPrice(), stock.getPrice(), reason);
            }
        }
    }

    public void batchUpdatePrices(Map<Integer, Double> updates, int userId, String reason) {
        for (Map.Entry<Integer, Double> entry : updates.entrySet()) {
            Stock stock = findStockById(entry.getKey());
            if (stock != null) {
                double oldPrice = stock.getPrice();
                stock.setPrice(entry.getValue());
                
                // Record history
                new StockHistory(nextHistoryId++, stock.getId(), userId,
                    StockHistory.ChangeType.ADJUSTMENT,
                    0, oldPrice, entry.getValue(), reason);
            }
        }
    }

    public void importStocks(List<Stock> importedStocks, int userId) {
        for (Stock newStock : importedStocks) {
            Stock existing = findStockByName(newStock.getName());
            if (existing != null) {
                // Update existing stock
                int oldQuantity = existing.getQuantity();
                existing.setQuantity(existing.getQuantity() + newStock.getQuantity());
                
                new StockHistory(nextHistoryId++, existing.getId(), userId,
                    StockHistory.ChangeType.PURCHASE,
                    newStock.getQuantity(), existing.getPrice(), 
                    existing.getPrice(), "Bulk import");
            } else {
                // Add new stock
                newStock.setId(nextId++);
                stocks.add(newStock);
                
                new StockHistory(nextHistoryId++, newStock.getId(), userId,
                    StockHistory.ChangeType.PURCHASE,
                    newStock.getQuantity(), newStock.getPrice(), 
                    newStock.getPrice(), "New stock import");
            }
        }
    }

    public void stockTake(Map<Integer, Integer> actualQuantities, int userId) {
        for (Map.Entry<Integer, Integer> entry : actualQuantities.entrySet()) {
            Stock stock = findStockById(entry.getKey());
            if (stock != null) {
                int difference = entry.getValue() - stock.getQuantity();
                if (difference != 0) {
                    new StockHistory(nextHistoryId++, stock.getId(), userId,
                        StockHistory.ChangeType.STOCK_COUNT,
                        difference, stock.getPrice(), 
                        stock.getPrice(), "Stock take adjustment");
                    stock.setQuantity(entry.getValue());
                }
            }
        }
    }

    private Stock findStockByName(String name) {
        return stocks.stream()
                .filter(s -> s.getName().equalsIgnoreCase(name))
                .findFirst()
                .orElse(null);
    }

    private int nextHistoryId = 1;

    // Filter stocks by category
    public List<Stock> getStocksByCategory(String category) {
        if (category == null || category.trim().isEmpty() || "All".equals(category)) {
            return stocks;
        }
        return stocks.stream()
                .filter(stock -> stock.getCategory().equals(category))
                .collect(Collectors.toList());
    }

    // Get all unique categories
    public Set<String> getAllCategories() {
        Set<String> categories = new HashSet<>();
        categories.add("All");
        stocks.stream()
                .map(Stock::getCategory)
                .forEach(categories::add);
        return categories;
    }

    // Get low stock items
    public List<Stock> getLowStockItems() {
        return stocks.stream()
                .filter(Stock::isLowStock)
                .collect(Collectors.toList());
    }

    // Get total inventory value
    public double getTotalInventoryValue() {
        return stocks.stream()
                .mapToDouble(Stock::getTotalValue)
                .sum();
    }

    // Get inventory statistics
    public InventoryStats getInventoryStats() {
        int totalItems = stocks.size();
        int lowStockItems = getLowStockItems().size();
        double totalValue = getTotalInventoryValue();
        int totalQuantity = stocks.stream().mapToInt(Stock::getQuantity).sum();
        
        return new InventoryStats(totalItems, lowStockItems, totalValue, totalQuantity);
    }

    // Inner class for inventory statistics
    public static class InventoryStats {
        private final int totalItems;
        private final int lowStockItems;
        private final double totalValue;
        private final int totalQuantity;

        public InventoryStats(int totalItems, int lowStockItems, double totalValue, int totalQuantity) {
            this.totalItems = totalItems;
            this.lowStockItems = lowStockItems;
            this.totalValue = totalValue;
            this.totalQuantity = totalQuantity;
        }

        public int getTotalItems() { return totalItems; }
        public int getLowStockItems() { return lowStockItems; }
        public double getTotalValue() { return totalValue; }
        public int getTotalQuantity() { return totalQuantity; }
    }
}
