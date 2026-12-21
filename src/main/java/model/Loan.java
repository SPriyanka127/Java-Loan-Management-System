package model;

import java.time.LocalDate;

public class Loan {
    private int loanId;
    private String ownerUsername;
    private String itemCode;
    private String itemName;
    private String borrowerName;
    private String category;
    private LocalDate loanDate;
    private LocalDate dueDate;
    private LocalDate returnDate;
    private String note;

    public Loan() {
    }

    public Loan(int loanId, String ownerUsername, String itemCode,
                String itemName, String borrowerName, String category,
                LocalDate loanDate, LocalDate dueDate,
                LocalDate returnDate, String note) {

        this.loanId = loanId;
        this.ownerUsername = ownerUsername;
        this.itemCode = itemCode;
        this.itemName = itemName;
        this.borrowerName = borrowerName;
        this.category = category;
        this.loanDate = loanDate;
        this.dueDate = dueDate;
        this.returnDate = returnDate;
        this.note = note;
    }

    public int getLoanId() {
        return loanId;
    }

    public String getOwnerUsername() {
        return ownerUsername;
    }

    public String getItemCode() {
        return itemCode;
    }

    public String getItemName() {
        return itemName;
    }

    public String getBorrowerName() {
        return borrowerName;
    }

    public String getCategory() {
        return category;
    }

    public LocalDate getLoanDate() {
        return loanDate;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public LocalDate getReturnDate() {
        return returnDate;
    }

    public String getNote() {
        return note;
    }

    public void setLoanId(int loanId) {
        this.loanId = loanId;
    }

    public void setOwnerUsername(String ownerUsername) {
        this.ownerUsername = ownerUsername;
    }

    public void setItemCode(String itemCode) {
        this.itemCode = itemCode;
    }

    public void setItemName(String itemName) {
        this.itemName = itemName;
    }

    public void setBorrowerName(String borrowerName) {
        this.borrowerName = borrowerName;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public void setLoanDate(LocalDate loanDate) {
        this.loanDate = loanDate;
    }

    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }

    public void setReturnDate(LocalDate returnDate) {
        this.returnDate = returnDate;
    }

    public void setNote(String note) {
        this.note = note;
    }
}