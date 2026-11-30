package Exceptions;

public class ReaderNotFoundException extends LibraryBusinessException {
    public ReaderNotFoundException(String readerId) {
        super("Không tìm thấy độc giả có id = " + readerId);
    }
}
