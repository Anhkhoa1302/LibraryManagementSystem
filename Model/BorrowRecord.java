package Model;

import java.time.LocalDate;

public class BorrowRecord { // 
    private String loanId;
    private String requestId;
    private String readerId;
    private String copyId;
    private LocalDate borrowedAt;
    private LocalDate dueAt;
    private LocalDate returnedAt;
    private String returnCondition;
    private String status;

    public String getLoanId() { return loanId; }
    public void setLoanId(String loanId) { this.loanId = loanId; }
    public String getBorrowId() { return loanId; }
    public void setBorrowId(String borrowId) { this.loanId = borrowId; }
    public String getRequestId() { return requestId; }
    public void setRequestId(String requestId) { this.requestId = requestId; }
    public String getReaderId() { return readerId; }
    public void setReaderId(String readerId) { this.readerId = readerId; }
    public String getCopyId() { return copyId; }
    public void setCopyId(String copyId) { this.copyId = copyId; }
    public LocalDate getBorrowedAt() { return borrowedAt; }
    public void setBorrowedAt(LocalDate borrowedAt) { this.borrowedAt = borrowedAt; }
    public LocalDate getBorrowDate() { return borrowedAt; }
    public void setBorrowDate(LocalDate borrowDate) { this.borrowedAt = borrowDate; }
    public LocalDate getDueAt() { return dueAt; }
    public void setDueAt(LocalDate dueAt) { this.dueAt = dueAt; }
    public LocalDate getDueDate() { return dueAt; }
    public void setDueDate(LocalDate dueDate) { this.dueAt = dueDate; }
    public LocalDate getReturnedAt() { return returnedAt; }
    public void setReturnedAt(LocalDate returnedAt) { this.returnedAt = returnedAt; }
    public LocalDate getReturnDate() { return returnedAt; }
    public void setReturnDate(LocalDate returnDate) { this.returnedAt = returnDate; }
    public String getReturnCondition() { return returnCondition; }
    public void setReturnCondition(String returnCondition) { this.returnCondition = returnCondition; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}