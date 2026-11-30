package Model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class Fine {
    private String fineId;
    private String loanId;
    private String readerId;
    private BigDecimal amount;
    private String reason;
    private LocalDate issuedAt;
    private LocalDateTime createdAt;
    private LocalDate paidAt;
    private String paymentStatus;

    public String getFineId() { return fineId; }
    public void setFineId(String fineId) { this.fineId = fineId; }
    public String getLoanId() { return loanId; }
    public void setLoanId(String loanId) { this.loanId = loanId; }
    public String getBorrowId() { return loanId; }
    public void setBorrowId(String borrowId) { this.loanId = borrowId; }
    public String getReaderId() { return readerId; }
    public void setReaderId(String readerId) { this.readerId = readerId; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
    public LocalDate getIssuedAt() { return issuedAt; }
    public void setIssuedAt(LocalDate issuedAt) { this.issuedAt = issuedAt; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDate getPaidAt() { return paidAt; }
    public void setPaidAt(LocalDate paidAt) { this.paidAt = paidAt; }
    public String getPaymentStatus() { return paymentStatus; }
    public void setPaymentStatus(String paymentStatus) { this.paymentStatus = paymentStatus; }
    public String getStatus() { return paymentStatus; }
    public void setStatus(String status) { this.paymentStatus = status; }
}