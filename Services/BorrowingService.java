package Services;

import Dto.BorrowRecordResponse;
import Repositories.BorrowingRepository;
import java.sql.SQLException;

public class BorrowingService {
    private final BorrowingRepository repository;

    public BorrowingService() {
        this(new BorrowingRepository());
    }

    public BorrowingService(BorrowingRepository repository) {
        this.repository = repository;
    }

    public BorrowRecordResponse borrow(String readerId, String copyId) throws SQLException {
        ServiceValidator.requireText(readerId, "readerId");
        ServiceValidator.requireText(copyId, "copyId");
        return BorrowRecordResponse.from(repository.borrow(readerId, copyId));
    }

    public BorrowRecordResponse returnBook(String loanId, String returnCondition) throws SQLException {
        ServiceValidator.requireText(loanId, "loanId");
        if (returnCondition == null || returnCondition.trim().isEmpty()) {
            returnCondition = "Tốt";
        }
        return BorrowRecordResponse.from(repository.returnBook(loanId, returnCondition));
    }
}
