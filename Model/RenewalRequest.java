package Model;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class RenewalRequest {
    public enum RequestStatus { PENDING, APPROVED, REJECTED }

    private String renewalRequestId;
    private String loanId;
    private LocalDateTime requestedAt;
    private LocalDate proposedDueAt;
    private RequestStatus status;
    private String reviewedByUserId;

    public String getRenewalRequestId() { return renewalRequestId; }
    public void setRenewalRequestId(String renewalRequestId) { this.renewalRequestId = renewalRequestId; }
    public String getRenewalId() { return renewalRequestId; }
    public void setRenewalId(String renewalId) { this.renewalRequestId = renewalId; }
    public String getLoanId() { return loanId; }
    public void setLoanId(String loanId) { this.loanId = loanId; }
    public String getBorrowId() { return loanId; }
    public void setBorrowId(String borrowId) { this.loanId = borrowId; }
    public LocalDateTime getRequestedAt() { return requestedAt; }
    public void setRequestedAt(LocalDateTime requestedAt) { this.requestedAt = requestedAt; }
    public LocalDateTime getRequestDate() { return requestedAt; }
    public void setRequestDate(LocalDateTime requestDate) { this.requestedAt = requestDate; }
    public LocalDate getProposedDueAt() { return proposedDueAt; }
    public void setProposedDueAt(LocalDate proposedDueAt) { this.proposedDueAt = proposedDueAt; }
    public LocalDate getNewDueDate() { return proposedDueAt; }
    public void setNewDueDate(LocalDate newDueDate) { this.proposedDueAt = newDueDate; }
    public RequestStatus getStatus() { return status; }
    public void setStatus(RequestStatus status) { this.status = status; }
    public String getReviewedByUserId() { return reviewedByUserId; }
    public void setReviewedByUserId(String reviewedByUserId) { this.reviewedByUserId = reviewedByUserId; }
    public String getApprovedBy() { return reviewedByUserId; }
    public void setApprovedBy(String approvedBy) { this.reviewedByUserId = approvedBy; }
}