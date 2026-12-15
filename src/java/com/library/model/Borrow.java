package com.library.model;

import java.sql.Date;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class Borrow {
    private int borrowId;
    private int userId;
    private int bookId;
    private Integer copyId;
    private Date requestDate;
    private Date borrowDate;
    private Date dueDate;
    private Date returnDate;
    private int renewCount;
    private String status; // PENDING, BORROWING, RETURNED, REJECTED, CANCELLED, LOST

    // Joined display fields
    private String userFullName;
    private String userPhone;
    private String bookTitle;
    private String bookAuthor;
    private String barcode;
    private int bookAvailableCopies;
    private int bookBorrowedCopies;

    public Borrow() {
    }

    public long getDaysRemaining() {
        if (dueDate == null) {
            return 0;
        }
        return ChronoUnit.DAYS.between(LocalDate.now(), dueDate.toLocalDate());
    }

    public boolean isOverdue() {
        return "BORROWING".equals(status) && dueDate != null
                && dueDate.toLocalDate().isBefore(LocalDate.now());
    }

    public boolean isDueToday() {
        return "BORROWING".equals(status) && dueDate != null
                && dueDate.toLocalDate().isEqual(LocalDate.now());
    }

    /**
     * Sắp đến hạn: còn từ 0 đến 2 ngày (bao gồm đúng ngày cuối).
     */
    public boolean isDueSoon() {
        if (!"BORROWING".equals(status) || dueDate == null) {
            return false;
        }
        long days = getDaysRemaining();
        return days >= 0 && days <= 2;
    }

    /**
     * Chỉ gia hạn được vào đúng ngày cuối của hạn hiện tại và chưa quá hạn.
     */
    public boolean isCanRenew() {
        return isDueToday();
    }

    public int getBorrowId() {
        return borrowId;
    }

    public void setBorrowId(int borrowId) {
        this.borrowId = borrowId;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public int getBookId() {
        return bookId;
    }

    public void setBookId(int bookId) {
        this.bookId = bookId;
    }

    public Integer getCopyId() {
        return copyId;
    }

    public void setCopyId(Integer copyId) {
        this.copyId = copyId;
    }

    public Date getRequestDate() {
        return requestDate;
    }

    public void setRequestDate(Date requestDate) {
        this.requestDate = requestDate;
    }

    public Date getBorrowDate() {
        return borrowDate;
    }

    public void setBorrowDate(Date borrowDate) {
        this.borrowDate = borrowDate;
    }

    public Date getDueDate() {
        return dueDate;
    }

    public void setDueDate(Date dueDate) {
        this.dueDate = dueDate;
    }

    public Date getReturnDate() {
        return returnDate;
    }

    public void setReturnDate(Date returnDate) {
        this.returnDate = returnDate;
    }

    public int getRenewCount() {
        return renewCount;
    }

    public void setRenewCount(int renewCount) {
        this.renewCount = renewCount;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getUserFullName() {
        return userFullName;
    }

    public void setUserFullName(String userFullName) {
        this.userFullName = userFullName;
    }

    public String getUserPhone() {
        return userPhone;
    }

    public void setUserPhone(String userPhone) {
        this.userPhone = userPhone;
    }

    public String getBookTitle() {
        return bookTitle;
    }

    public void setBookTitle(String bookTitle) {
        this.bookTitle = bookTitle;
    }

    public String getBookAuthor() {
        return bookAuthor;
    }

    public void setBookAuthor(String bookAuthor) {
        this.bookAuthor = bookAuthor;
    }

    public String getBarcode() {
        return barcode;
    }

    public void setBarcode(String barcode) {
        this.barcode = barcode;
    }

    public int getBookAvailableCopies() {
        return bookAvailableCopies;
    }

    public void setBookAvailableCopies(int bookAvailableCopies) {
        this.bookAvailableCopies = bookAvailableCopies;
    }

    public int getBookBorrowedCopies() {
        return bookBorrowedCopies;
    }

    public void setBookBorrowedCopies(int bookBorrowedCopies) {
        this.bookBorrowedCopies = bookBorrowedCopies;
    }
}

