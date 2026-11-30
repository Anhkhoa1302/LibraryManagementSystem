package Model;

import java.time.LocalDateTime;

public class BorrowRequest { // 
    private String requestId;
    private String readerId;
    private String copyId;
    private LocalDateTime requestedAt;
    private String status;
    private String reviewedByUserId;
    private LocalDateTime approvedDate;
    private String decisionNote;

    public String getRequestId() { return requestId; }
    public void setRequestId(String requestId) { this.requestId = requestId; }
    public String getReaderId() { return readerId; }
    public void setReaderId(String readerId) { this.readerId = readerId; }
    public String getCopyId() { return copyId; }
    public void setCopyId(String copyId) { this.copyId = copyId; }
    public LocalDateTime getRequestedAt() { return requestedAt; }
    public void setRequestedAt(LocalDateTime requestedAt) { this.requestedAt = requestedAt; }
    public LocalDateTime getRequestDate() { return requestedAt; }
    public void setRequestDate(LocalDateTime requestDate) { this.requestedAt = requestDate; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getReviewedByUserId() { return reviewedByUserId; }
    public void setReviewedByUserId(String reviewedByUserId) { this.reviewedByUserId = reviewedByUserId; }
    public String getApprovedBy() { return reviewedByUserId; }
    public void setApprovedBy(String approvedBy) { this.reviewedByUserId = approvedBy; }
    public LocalDateTime getApprovedDate() { return approvedDate; }
    public void setApprovedDate(LocalDateTime approvedDate) { this.approvedDate = approvedDate; }
    public String getDecisionNote() { return decisionNote; }
    public void setDecisionNote(String decisionNote) { this.decisionNote = decisionNote; }
    public String getNote() { return decisionNote; }
    public void setNote(String note) { this.decisionNote = note; }
}