package Model;

import java.math.BigDecimal;

public class BookImportItem { // 
    private String importItemId;
    private String importId;
    private String bookId;
    private int quantity;
    private BigDecimal unitCost;
    private BigDecimal subtotal;

    public String getImportItemId() { return importItemId; }
    public void setImportItemId(String importItemId) { this.importItemId = importItemId; }
    public String getImportId() { return importId; }
    public void setImportId(String importId) { this.importId = importId; }
    public String getBookId() { return bookId; }
    public void setBookId(String bookId) { this.bookId = bookId; }
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    public BigDecimal getUnitCost() { return unitCost; }
    public void setUnitCost(BigDecimal unitCost) { this.unitCost = unitCost; }
    public BigDecimal getUnitPrice() { return unitCost; }
    public void setUnitPrice(BigDecimal unitPrice) { this.unitCost = unitPrice; }
    public BigDecimal getSubtotal() { return subtotal; }
    public void setSubtotal(BigDecimal subtotal) { this.subtotal = subtotal; }
}