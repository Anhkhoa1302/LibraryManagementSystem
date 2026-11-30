package Model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class BookImport { // 
    private String importId;
    private String receivedByUserId;
    private String supplier; // nhà cung cấp
    private LocalDate receivedAt;
    private BigDecimal totalAmount; //tiền
    private String status;

    public String getImportId() { return importId; }
    public void setImportId(String importId) { this.importId = importId; }
    public String getReceivedByUserId() { return receivedByUserId; }
    public void setReceivedByUserId(String receivedByUserId) { this.receivedByUserId = receivedByUserId; }
    public String getCreatedBy() { return receivedByUserId; }
    public void setCreatedBy(String createdBy) { this.receivedByUserId = createdBy; }
    public String getSupplier() { return supplier; }
    public void setSupplier(String supplier) { this.supplier = supplier; }
    public String getSupplierName() { return supplier; }
    public void setSupplierName(String supplierName) { this.supplier = supplierName; }
    public LocalDate getReceivedAt() { return receivedAt; }
    public void setReceivedAt(LocalDate receivedAt) { this.receivedAt = receivedAt; }
    public LocalDate getImportDate() { return receivedAt; }
    public void setImportDate(LocalDate importDate) { this.receivedAt = importDate; }
    public BigDecimal getTotalAmount() { return totalAmount; }
    public void setTotalAmount(BigDecimal totalAmount) { this.totalAmount = totalAmount; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}