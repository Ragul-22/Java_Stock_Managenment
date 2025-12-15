package model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

public class ReportGenerator {
    private final StockManager stockManager;
    private final TransactionManager transactionManager;
    private final SupplierManager supplierManager;
    private final UserManager userManager;

    public ReportGenerator(StockManager stockManager, TransactionManager transactionManager, 
                         SupplierManager supplierManager, UserManager userManager) {
        this.stockManager = stockManager;
        this.transactionManager = transactionManager;
        this.supplierManager = supplierManager;
        this.userManager = userManager;
    }

    // Sales Analytics
    public SalesAnalytics generateSalesAnalytics(LocalDate startDate, LocalDate endDate) {
        List<Transaction> salesTransactions = transactionManager.getTransactionsByDateRange(startDate, endDate)
            .stream()
            .filter(t -> t.getType() == Transaction.Type.SALE)
            .collect(Collectors.toList());

        double totalSales = salesTransactions.stream().mapToDouble(Transaction::getTotalAmount).sum();
        double avgTransactionValue = salesTransactions.isEmpty() ? 0 : 
            totalSales / salesTransactions.size();
        
        Map<Integer, Double> productSales = new HashMap<>();
        for (Transaction t : salesTransactions) {
            for (TransactionItem item : t.getItems()) {
                productSales.merge(item.getStockId(), 
                    item.getQuantity() * item.getPrice(), Double::sum);
            }
        }

        return new SalesAnalytics(totalSales, avgTransactionValue, 
            salesTransactions.size(), productSales);
    }

    // Inventory Analytics
    public InventoryAnalytics generateInventoryAnalytics() {
        List<Stock> stocks = stockManager.getStocks();
        Map<String, Double> valueByCategory = new HashMap<>();
        Map<String, Integer> countByCategory = new HashMap<>();
        
        for (Stock stock : stocks) {
            valueByCategory.merge(stock.getCategory(), stock.getTotalValue(), Double::sum);
            countByCategory.merge(stock.getCategory(), 1, Integer::sum);
        }

        List<Stock> lowStockItems = stockManager.getLowStockItems();
        double totalValue = stocks.stream().mapToDouble(Stock::getTotalValue).sum();

        return new InventoryAnalytics(valueByCategory, countByCategory, 
            lowStockItems.size(), totalValue);
    }

    // Supplier Performance Report
    public SupplierPerformance generateSupplierPerformance(LocalDate startDate, LocalDate endDate) {
        Map<Integer, Double> purchasesBySupplier = new HashMap<>();
        Map<Integer, Integer> transactionCountBySupplier = new HashMap<>();

        List<Transaction> purchaseTransactions = transactionManager
            .getTransactionsByDateRange(startDate, endDate)
            .stream()
            .filter(t -> t.getType() == Transaction.Type.PURCHASE)
            .collect(Collectors.toList());

        for (Transaction t : purchaseTransactions) {
            purchasesBySupplier.merge(t.getUserId(), t.getTotalAmount(), Double::sum);
            transactionCountBySupplier.merge(t.getUserId(), 1, Integer::sum);
        }

        return new SupplierPerformance(purchasesBySupplier, transactionCountBySupplier);
    }

    // User Activity Report
    public UserActivityReport generateUserActivityReport(LocalDate startDate, LocalDate endDate) {
        Map<Integer, Integer> transactionsByUser = new HashMap<>();
        Map<Integer, Double> valueByUser = new HashMap<>();

        List<Transaction> transactions = transactionManager
            .getTransactionsByDateRange(startDate, endDate);

        for (Transaction t : transactions) {
            transactionsByUser.merge(t.getUserId(), 1, Integer::sum);
            valueByUser.merge(t.getUserId(), t.getTotalAmount(), Double::sum);
        }

        return new UserActivityReport(transactionsByUser, valueByUser);
    }

    // Inner classes for report data
    public static class SalesAnalytics {
        private final double totalSales;
        private final double avgTransactionValue;
        private final int transactionCount;
        private final Map<Integer, Double> productSales;

        public SalesAnalytics(double totalSales, double avgTransactionValue, 
                            int transactionCount, Map<Integer, Double> productSales) {
            this.totalSales = totalSales;
            this.avgTransactionValue = avgTransactionValue;
            this.transactionCount = transactionCount;
            this.productSales = productSales;
        }

        public double getTotalSales() { return totalSales; }
        public double getAvgTransactionValue() { return avgTransactionValue; }
        public int getTransactionCount() { return transactionCount; }
        public Map<Integer, Double> getProductSales() { return productSales; }
    }

    public static class InventoryAnalytics {
        private final Map<String, Double> valueByCategory;
        private final Map<String, Integer> countByCategory;
        private final int lowStockCount;
        private final double totalValue;

        public InventoryAnalytics(Map<String, Double> valueByCategory, 
                                Map<String, Integer> countByCategory,
                                int lowStockCount, double totalValue) {
            this.valueByCategory = valueByCategory;
            this.countByCategory = countByCategory;
            this.lowStockCount = lowStockCount;
            this.totalValue = totalValue;
        }

        public Map<String, Double> getValueByCategory() { return valueByCategory; }
        public Map<String, Integer> getCountByCategory() { return countByCategory; }
        public int getLowStockCount() { return lowStockCount; }
        public double getTotalValue() { return totalValue; }
    }

    public static class SupplierPerformance {
        private final Map<Integer, Double> purchasesBySupplier;
        private final Map<Integer, Integer> transactionCountBySupplier;

        public SupplierPerformance(Map<Integer, Double> purchasesBySupplier,
                                 Map<Integer, Integer> transactionCountBySupplier) {
            this.purchasesBySupplier = purchasesBySupplier;
            this.transactionCountBySupplier = transactionCountBySupplier;
        }

        public Map<Integer, Double> getPurchasesBySupplier() { return purchasesBySupplier; }
        public Map<Integer, Integer> getTransactionCountBySupplier() { return transactionCountBySupplier; }
    }

    public static class UserActivityReport {
        private final Map<Integer, Integer> transactionsByUser;
        private final Map<Integer, Double> valueByUser;

        public UserActivityReport(Map<Integer, Integer> transactionsByUser,
                                Map<Integer, Double> valueByUser) {
            this.transactionsByUser = transactionsByUser;
            this.valueByUser = valueByUser;
        }

        public Map<Integer, Integer> getTransactionsByUser() { return transactionsByUser; }
        public Map<Integer, Double> getValueByUser() { return valueByUser; }
    }

    // CSV Export Methods
    public String generateInventoryCSV() {
        StringBuilder csv = new StringBuilder();
        csv.append("ID,Name,Category,Quantity,Price,Reorder Level,Total Value\n");
        
        for (Stock stock : stockManager.getStocks()) {
            csv.append(stock.getId()).append(",");
            csv.append("\"").append(stock.getName()).append("\",");
            csv.append("\"").append(stock.getCategory()).append("\",");
            csv.append(stock.getQuantity()).append(",");
            csv.append(String.format("%.2f", stock.getPrice())).append(",");
            csv.append(stock.getReorderLevel()).append(",");
            csv.append(String.format("%.2f", stock.getTotalValue())).append("\n");
        }
        
        return csv.toString();
    }

    public String generateSalesAnalyticsCSV(LocalDate startDate, LocalDate endDate) {
        SalesAnalytics analytics = generateSalesAnalytics(startDate, endDate);
        StringBuilder csv = new StringBuilder();
        
        csv.append("Sales Analytics Report\n");
        csv.append("Period,").append(startDate).append(" to ").append(endDate).append("\n\n");
        
        csv.append("Metric,Value\n");
        csv.append("Total Sales,").append(String.format("%.2f", analytics.getTotalSales())).append("\n");
        csv.append("Average Transaction Value,").append(String.format("%.2f", analytics.getAvgTransactionValue())).append("\n");
        csv.append("Transaction Count,").append(analytics.getTransactionCount()).append("\n\n");
        
        csv.append("Product ID,Sales Amount\n");
        for (Map.Entry<Integer, Double> entry : analytics.getProductSales().entrySet()) {
            csv.append(entry.getKey()).append(",");
            csv.append(String.format("%.2f", entry.getValue())).append("\n");
        }
        
        return csv.toString();
    }

    public String generateInventoryAnalyticsCSV() {
        InventoryAnalytics analytics = generateInventoryAnalytics();
        StringBuilder csv = new StringBuilder();
        
        csv.append("Inventory Analytics Report\n\n");
        
        csv.append("Summary\n");
        csv.append("Total Inventory Value,").append(String.format("%.2f", analytics.getTotalValue())).append("\n");
        csv.append("Low Stock Items,").append(analytics.getLowStockCount()).append("\n\n");
        
        csv.append("Category,Item Count,Total Value\n");
        for (Map.Entry<String, Integer> entry : analytics.getCountByCategory().entrySet()) {
            String category = entry.getKey();
            csv.append("\"").append(category).append("\",");
            csv.append(entry.getValue()).append(",");
            csv.append(String.format("%.2f", analytics.getValueByCategory().getOrDefault(category, 0.0))).append("\n");
        }
        
        return csv.toString();
    }
}