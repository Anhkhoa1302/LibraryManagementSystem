package Services;

import Dto.BorrowRecordResponse;
import Exceptions.BookCopyNotFoundException;
import Exceptions.BookCopyUnavailableException;
import Exceptions.BorrowLimitExceededException;
import Exceptions.BorrowRecordNotFoundException;
import Exceptions.ReaderBlockedException;
import Exceptions.ReaderNotFoundException;
import Model.BookCopy;
import Model.BorrowRecord;
import Model.Reader;
import Repositories.BorrowingRepository;
import Infrastructure.DatabaseConnection;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

public class BorrowingService {
    private static final int MAX_ACTIVE_LOANS = 5;
    private static final int LOAN_PERIOD_DAYS = 14;
    private static final BigDecimal FINE_PER_OVERDUE_DAY = new BigDecimal("5000");
    private static final String REQUEST_APPROVED = "APPROVED";
    private static final String BORROWING = "BORROWING";
    private static final String RETURNED = "RETURNED";
    private static final String COPY_AVAILABLE = "AVAILABLE";
    private static final String COPY_BORROWED = "BORROWED";
    private static final String FINE_REASON = "Trả sách quá hạn";
    private static final String FINE_UNPAID = "UNPAID";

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

        try (Connection connection = DatabaseConnection.getConnection()) {
            connection.setAutoCommit(false);
            try {
                Reader reader = repository.findReader(connection, readerId)
                        .orElseThrow(() -> new ReaderNotFoundException(readerId));
                if (reader.isBorrowingBlocked()) {
                    throw new ReaderBlockedException(readerId);
                }

                BookCopy copy = repository.findCopy(connection, copyId)
                        .orElseThrow(() -> new BookCopyNotFoundException(copyId));
                if (!COPY_AVAILABLE.equalsIgnoreCase(copy.getStatus())) {
                    throw new BookCopyUnavailableException(copyId);
                }

                int activeLoans = repository.countLoansByStatus(connection, readerId, BORROWING);
                if (activeLoans >= MAX_ACTIVE_LOANS) {
                    throw new BorrowLimitExceededException(MAX_ACTIVE_LOANS);
                }

                if (repository.markCopyBorrowedIfAvailable(connection, copyId, COPY_BORROWED) == 0) {
                    throw new BookCopyUnavailableException(copyId);
                }

                String requestId = UUID.randomUUID().toString();
                String loanId = UUID.randomUUID().toString();
                LocalDateTime approvedAt = LocalDateTime.now();
                LocalDate borrowedAt = LocalDate.now();
                LocalDate dueAt = borrowedAt.plusDays(LOAN_PERIOD_DAYS);

                repository.insertBorrowRequest(
                        connection,
                        requestId,
                        readerId,
                        copyId,
                        approvedAt,
                        REQUEST_APPROVED,
                        approvedAt,
                        "Approved automatically");

                BorrowRecord record = new BorrowRecord();
                record.setLoanId(loanId);
                record.setRequestId(requestId);
                record.setReaderId(readerId);
                record.setCopyId(copyId);
                record.setBorrowedAt(borrowedAt);
                record.setDueAt(dueAt);
                record.setStatus(BORROWING);
                repository.insertBorrowRecord(connection, record);

                connection.commit();
                return BorrowRecordResponse.from(record);
            } catch (SQLException | RuntimeException exception) {
                connection.rollback();
                throw exception;
            } finally {
                connection.setAutoCommit(true);
            }
        }
    }

    public BorrowRecordResponse returnBook(String loanId, String returnCondition) throws SQLException {
        ServiceValidator.requireText(loanId, "loanId");
        if (returnCondition == null || returnCondition.trim().isEmpty()) {
            returnCondition = "Tốt";
        }

        try (Connection connection = DatabaseConnection.getConnection()) {
            connection.setAutoCommit(false);
            try {
                BorrowRecord record = repository.findRecord(connection, loanId)
                        .orElseThrow(() -> new BorrowRecordNotFoundException(loanId));
                if (RETURNED.equalsIgnoreCase(record.getStatus())) {
                    throw new IllegalStateException("Phiếu mượn " + loanId + " đã được trả.");
                }

                LocalDate returnedAt = LocalDate.now();
                record.setReturnedAt(returnedAt);
                record.setReturnCondition(returnCondition);
                record.setStatus(RETURNED);

                repository.updateBorrowRecordAsReturned(connection, record);
                repository.updateCopyStatus(connection, record.getCopyId(), COPY_AVAILABLE);

                if (record.getDueAt() != null && returnedAt.isAfter(record.getDueAt())) {
                    long overdueDays = ChronoUnit.DAYS.between(record.getDueAt(), returnedAt);
                    BigDecimal amount = FINE_PER_OVERDUE_DAY.multiply(BigDecimal.valueOf(overdueDays));
                    LocalDateTime now = LocalDateTime.now();
                    repository.insertFine(
                            connection,
                            UUID.randomUUID().toString(),
                            record,
                            amount,
                            FINE_REASON,
                            returnedAt,
                            now,
                            FINE_UNPAID);
                }

                connection.commit();
                return BorrowRecordResponse.from(record);
            } catch (SQLException | RuntimeException exception) {
                connection.rollback();
                throw exception;
            } finally {
                connection.setAutoCommit(true);
            }
        }
    }
}
