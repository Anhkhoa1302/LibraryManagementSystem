package Exceptions;

public class ReaderBlockedException extends LibraryBusinessException {
    public ReaderBlockedException(String readerId) {
        super("Độc giả " + readerId + " đang bị khóa chức năng mượn sách.");
    }
}
