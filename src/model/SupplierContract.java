package model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class SupplierContract {
    private int id;
    private int supplierId;
    private String contractNumber;
    private LocalDate startDate;
    private LocalDate endDate;
    private List<ContractItem> items;
    private ContractStatus status;
    private LocalDateTime createdDate;
    private LocalDateTime lastUpdated;
    private String terms;
    private double totalValue;

    public enum ContractStatus {
        DRAFT("Draft"),
        ACTIVE("Active"),
        EXPIRED("Expired"),
        TERMINATED("Terminated");

        private final String displayName;

        ContractStatus(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() { return displayName; }
    }

    public SupplierContract(int id, int supplierId, String contractNumber, 
                          LocalDate startDate, LocalDate endDate, String terms) {
        this.id = id;
        this.supplierId = supplierId;
        this.contractNumber = contractNumber;
        this.startDate = startDate;
        this.endDate = endDate;
        this.terms = terms;
        this.items = new ArrayList<>();
        this.status = ContractStatus.DRAFT;
        this.createdDate = LocalDateTime.now();
        this.lastUpdated = LocalDateTime.now();
    }

    // Getters
    public int getId() { return id; }
    public int getSupplierId() { return supplierId; }
    public String getContractNumber() { return contractNumber; }
    public LocalDate getStartDate() { return startDate; }
    public LocalDate getEndDate() { return endDate; }
    public List<ContractItem> getItems() { return new ArrayList<>(items); }
    public ContractStatus getStatus() { return status; }
    public LocalDateTime getCreatedDate() { return createdDate; }
    public LocalDateTime getLastUpdated() { return lastUpdated; }
    public String getTerms() { return terms; }
    public double getTotalValue() { return totalValue; }

    // Setters and business methods
    public void addItem(ContractItem item) {
        items.add(item);
        recalculateTotalValue();
        updateLastModified();
    }

    public void removeItem(ContractItem item) {
        items.remove(item);
        recalculateTotalValue();
        updateLastModified();
    }

    public void setStatus(ContractStatus status) {
        this.status = status;
        updateLastModified();
    }

    public void updateTerms(String terms) {
        this.terms = terms;
        updateLastModified();
    }

    public boolean isActive() {
        LocalDate now = LocalDate.now();
        return status == ContractStatus.ACTIVE &&
               !now.isBefore(startDate) &&
               !now.isAfter(endDate);
    }

    public boolean isExpired() {
        return LocalDate.now().isAfter(endDate);
    }

    private void recalculateTotalValue() {
        this.totalValue = items.stream()
            .mapToDouble(item -> item.getUnitPrice() * item.getQuantity())
            .sum();
    }

    private void updateLastModified() {
        this.lastUpdated = LocalDateTime.now();
    }

    public static class ContractItem {
        private int stockId;
        private int quantity;
        private double unitPrice;
        private String notes;

        public ContractItem(int stockId, int quantity, double unitPrice, String notes) {
            this.stockId = stockId;
            this.quantity = quantity;
            this.unitPrice = unitPrice;
            this.notes = notes;
        }

        public int getStockId() { return stockId; }
        public int getQuantity() { return quantity; }
        public double getUnitPrice() { return unitPrice; }
        public String getNotes() { return notes; }
        public double getTotalValue() { return quantity * unitPrice; }
    }
}