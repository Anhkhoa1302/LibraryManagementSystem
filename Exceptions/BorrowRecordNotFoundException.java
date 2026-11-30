package Exceptions;

public class BorrowRecordNotFoundException extends LibraryBusinessException {
    public BorrowRecordNotFoundException(String loanId) {
        super("Không tìm thấy phiếu mượn có id = " + loanId);
    }
}
