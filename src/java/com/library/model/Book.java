package com.library.model;

public class Book {
    private int bookId;
    private int categoryId;
    private String categoryName;
    private String title;
    private String author;
    private String description;
    private String imageUrl;     // Đường dẫn ảnh bìa (tương đối với context path) hoặc URL đầy đủ

    // Derived counts (not stored in DB)
    private int totalCopies;     // Status <> 'LOST'
    private int availableCopies; // Status = 'AVAILABLE'
    private int lostCopies;      // Status = 'LOST'
    private int pendingCopies;   // BORROW Status = 'PENDING'
    private int borrowedCopies;  // Status = 'BORROWED'

    public Book() {
    }

    public int getBookId() {
        return bookId;
    }

    public void setBookId(int bookId) {
        this.bookId = bookId;
    }

    public int getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(int categoryId) {
        this.categoryId = categoryId;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    /** true nếu ImageUrl là URL đầy đủ (http/https), ngược lại là đường dẫn trong ứng dụng. */
    public boolean isExternalImage() {
        return imageUrl != null && (imageUrl.startsWith("http://") || imageUrl.startsWith("https://"));
    }

    public int getTotalCopies() {
        return totalCopies;
    }

    public void setTotalCopies(int totalCopies) {
        this.totalCopies = totalCopies;
    }

    public int getAvailableCopies() {
        return availableCopies;
    }

    public void setAvailableCopies(int availableCopies) {
        this.availableCopies = availableCopies;
    }

    public int getLostCopies() {
        return lostCopies;
    }

    public void setLostCopies(int lostCopies) {
        this.lostCopies = lostCopies;
    }

    /** Số bản sao đang được độc giả mượn (Status = BORROWED). */
    public int getBorrowedCopies() {
        return borrowedCopies;
    }

    public void setBorrowedCopies(int borrowedCopies) {
        this.borrowedCopies = borrowedCopies;
    }

    public int getPendingCopies() {
        return pendingCopies;
    }

    public void setPendingCopies(int pendingCopies) {
        this.pendingCopies = pendingCopies;
    }

    /** Số bản còn lại có thể cho mượn (đã trừ các phiếu đang chờ duyệt). */
    public int getRemainingCopies() {
        return Math.max(0, availableCopies - pendingCopies);
    }

    /** true nếu kho sách không còn bản nào khả dụng để mượn. */
    public boolean isOutOfStock() {
        return getRemainingCopies() <= 0;
    }
}

