package model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class TransactionManager {
    private List<Transaction> transactions = new ArrayList<>();
    private int nextId = 1;

    public TransactionManager() {
        // Add sample transactions for demo
        addSampleTransactions();
    }

    private void addSampleTransactions() {
        // Sample purchase transaction
        Transaction purchase = new Transaction(nextId++, Transaction.Type.PURCHASE, 1, "PO-001");
        purchase.addItem(new TransactionItem(1, purchase.getId(), 1, 5, 950.00)); // Laptops
        transactions.add(purchase);

        // Sample sale transaction
        Transaction sale = new Transaction(nextId++, Transaction.Type.SALE, 1, "INV-001");
        sale.addItem(new TransactionItem(2, sale.getId(), 2, 2, 25.99)); // Mice
        transactions.add(sale);
    }

    public List<Transaction> getAllTransactions() {
        return new ArrayList<>(transactions);
    }

    public List<Transaction> getTransactionsByType(Transaction.Type type) {
        return transactions.stream()
                .filter(transaction -> transaction.getType() == type)
                .collect(Collectors.toList());
    }

    public List<Transaction> getTransactionsByDateRange(LocalDate start, LocalDate end) {
        return transactions.stream()
                .filter(transaction -> {
                    LocalDate transDate = transaction.getDate().toLocalDate();
                    return !transDate.isBefore(start) && !transDate.isAfter(end);
                })
                .collect(Collectors.toList());
    }

    public Optional<Transaction> findTransactionById(int id) {
        return transactions.stream()
                .filter(transaction -> transaction.getId() == id)
                .findFirst();
    }

    public boolean addTransaction(Transaction.Type type, int userId, String reference, List<TransactionItem> items) {
        Transaction transaction = new Transaction(nextId++, type, userId, reference);
        for (TransactionItem item : items) {
            transaction.addItem(item);
        }
        transactions.add(transaction);
        return true;
    }

    public double getTotalSales() {
        return transactions.stream()
                .filter(t -> t.getType() == Transaction.Type.SALE)
                .mapToDouble(Transaction::getTotalAmount)
                .sum();
    }

    public double getTotalPurchases() {
        return transactions.stream()
                .filter(t -> t.getType() == Transaction.Type.PURCHASE)
                .mapToDouble(Transaction::getTotalAmount)
                .sum();
    }

    public int getTransactionCount() {
        return transactions.size();
    }

    public List<Transaction> getRecentTransactions(int limit) {
        return transactions.stream()
                .sorted((t1, t2) -> t2.getDate().compareTo(t1.getDate()))
                .limit(limit)
                .collect(Collectors.toList());
    }
}