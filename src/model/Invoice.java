package model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Invoice {
    private int id;
    private String invoiceNumber;
    private int transactionId;
    private InvoiceType type;
    private InvoiceStatus status;
    private LocalDateTime issueDate;
    private LocalDateTime dueDate;
    private LocalDateTime paidDate;
    private double subtotal;
    private double tax;
    private double total;
    private String notes;
    private List<PaymentRecord> payments;

    public enum InvoiceType {
        SALE("Sales Invoice"),
        PURCHASE("Purchase Invoice");

        private final String displayName;

        InvoiceType(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() { return displayName; }
    }

    public enum InvoiceStatus {
        DRAFT("Draft"),
        ISSUED("Issued"),
        PARTIALLY_PAID("Partially Paid"),
        PAID("Paid"),
        OVERDUE("Overdue"),
        CANCELLED("Cancelled");

        private final String displayName;

        InvoiceStatus(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() { return displayName; }
    }

    public Invoice(int id, String invoiceNumber, int transactionId, InvoiceType type) {
        this.id = id;
        this.invoiceNumber = invoiceNumber;
        this.transactionId = transactionId;
        this.type = type;
        this.status = InvoiceStatus.DRAFT;
        this.issueDate = LocalDateTime.now();
        this.dueDate = issueDate.plusDays(30); // Default 30-day payment term
        this.payments = new ArrayList<>();
    }

    // Getters
    public int getId() { return id; }
    public String getInvoiceNumber() { return invoiceNumber; }
    public int getTransactionId() { return transactionId; }
    public InvoiceType getType() { return type; }
    public InvoiceStatus getStatus() { return status; }
    public LocalDateTime getIssueDate() { return issueDate; }
    public LocalDateTime getDueDate() { return dueDate; }
    public LocalDateTime getPaidDate() { return paidDate; }
    public double getSubtotal() { return subtotal; }
    public double getTax() { return tax; }
    public double getTotal() { return total; }
    public String getNotes() { return notes; }
    public List<PaymentRecord> getPayments() { return new ArrayList<>(payments); }

    // Business methods
    public void calculateTotals(double taxRate) {
        this.tax = subtotal * taxRate;
        this.total = subtotal + tax;
    }

    public void addPayment(PaymentRecord payment) {
        payments.add(payment);
        updateStatus();
    }

    public double getRemainingBalance() {
        double totalPaid = payments.stream()
            .mapToDouble(PaymentRecord::getAmount)
            .sum();
        return total - totalPaid;
    }

    public void updateStatus() {
        if (status == InvoiceStatus.CANCELLED) return;

        double remaining = getRemainingBalance();
        if (remaining <= 0) {
            status = InvoiceStatus.PAID;
            paidDate = LocalDateTime.now();
        } else if (remaining < total) {
            status = InvoiceStatus.PARTIALLY_PAID;
        } else if (LocalDateTime.now().isAfter(dueDate)) {
            status = InvoiceStatus.OVERDUE;
        }
    }

    public void issue() {
        if (status == InvoiceStatus.DRAFT) {
            status = InvoiceStatus.ISSUED;
        }
    }

    public void cancel(String reason) {
        status = InvoiceStatus.CANCELLED;
        notes = (notes != null ? notes + "\n" : "") + 
                "Cancelled: " + reason + " on " + LocalDateTime.now();
    }

    // Inner class for payment records
    public static class PaymentRecord {
        private int id;
        private double amount;
        private String paymentMethod;
        private String reference;
        private LocalDateTime paymentDate;
        private String notes;

        public PaymentRecord(int id, double amount, String paymentMethod, 
                           String reference, String notes) {
            this.id = id;
            this.amount = amount;
            this.paymentMethod = paymentMethod;
            this.reference = reference;
            this.notes = notes;
            this.paymentDate = LocalDateTime.now();
        }

        public int getId() { return id; }
        public double getAmount() { return amount; }
        public String getPaymentMethod() { return paymentMethod; }
        public String getReference() { return reference; }
        public LocalDateTime getPaymentDate() { return paymentDate; }
        public String getNotes() { return notes; }
    }
}