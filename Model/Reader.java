package Model;

import java.time.LocalDate;

public class Reader {
    private String readerId;
    private String userId;
    private LocalDate registeredAt;
    private boolean borrowingBlocked;

    public String getReaderId() { return readerId; }
    public void setReaderId(String readerId) { this.readerId = readerId; }
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    public LocalDate getRegisteredAt() { return registeredAt; }
    public void setRegisteredAt(LocalDate registeredAt) { this.registeredAt = registeredAt; }
    public boolean isBorrowingBlocked() { return borrowingBlocked; }
    public void setBorrowingBlocked(boolean borrowingBlocked) { this.borrowingBlocked = borrowingBlocked; }
}