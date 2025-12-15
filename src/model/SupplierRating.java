package model;

import java.time.LocalDateTime;

public class SupplierRating {
    private int id;
    private int supplierId;
    private int userId;
    private int rating;  // 1-5 scale
    private String comment;
    private RatingCategory category;
    private LocalDateTime createdDate;

    public enum RatingCategory {
        QUALITY("Product Quality"),
        DELIVERY("Delivery Time"),
        COMMUNICATION("Communication"),
        PRICING("Pricing"),
        SUPPORT("Support");

        private final String displayName;

        RatingCategory(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() { return displayName; }
    }

    public SupplierRating(int id, int supplierId, int userId, int rating, 
                         String comment, RatingCategory category) {
        this.id = id;
        this.supplierId = supplierId;
        this.userId = userId;
        this.setRating(rating);  // Use setter for validation
        this.comment = comment;
        this.category = category;
        this.createdDate = LocalDateTime.now();
    }

    // Getters
    public int getId() { return id; }
    public int getSupplierId() { return supplierId; }
    public int getUserId() { return userId; }
    public int getRating() { return rating; }
    public String getComment() { return comment; }
    public RatingCategory getCategory() { return category; }
    public LocalDateTime getCreatedDate() { return createdDate; }

    // Setters with validation
    public void setRating(int rating) {
        if (rating < 1 || rating > 5) {
            throw new IllegalArgumentException("Rating must be between 1 and 5");
        }
        this.rating = rating;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }
}