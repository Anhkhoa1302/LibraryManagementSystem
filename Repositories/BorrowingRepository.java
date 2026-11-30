package Repositories;

import Exceptions.BookCopyUnavailableException;
import Exceptions.BorrowLimitExceededException;
import Exceptions.BorrowRecordNotFoundException;
import Exceptions.ReaderBlockedException;
import Exceptions.ReaderNotFoundException;
import Exceptions.BookCopyNotFoundException;
import Model.BorrowRecord;
import Model.Reader;
import Model.BookCopy;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Optional;
import java.util.UUID;

public class BorrowingRepository {
    public static final int MAX_ACTIVE_LOANS = 5;
    public static final int LOAN_PERIOD_DAYS = 14;
    public static final BigDecimal FINE_PER_OVERDUE_DAY = new BigDecimal("5000");

    public Optional<Reader> findReader(Connection connection, String readerId) throws SQLException {
        String sql = "SELECT [readerId], [userId], [registeredAt], [borrowingBlocked] "
                + "FROM [Readers] WHERE [readerId] = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, readerId);
            try (ResultSet rs = statement.executeQuery()) {
                if (!rs.next()) return Optional.empty();
                Reader reader = new Reader();
                reader.setReaderId(rs.getString("readerId"));
                reader.setUserId(rs.getString("userId"));
                Date registeredAt = rs.getDate("registeredAt");
                reader.setRegisteredAt(registeredAt == null ? null : registeredAt.toLocalDate());
                reader.setBorrowingBlocked(rs.getBoolean("borrowingBlocked"));
                return Optional.of(reader);
            }
        }
    }

    public Optional<BookCopy> findCopy(Connection connection, String copyId) throws SQLException {
        String sql = "SELECT [copyId], [bookId], [barcode], [shelfLocation], [location], [status], [condition] "
                + "FROM [BookCopies] WHERE [copyId] = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, copyId);
            try (ResultSet rs = statement.executeQuery()) {
                if (!rs.next()) return Optional.empty();
                return Optional.of(mapCopy(rs));
            }
        }
    }

    public int countActiveLoans(Connection connection, String readerId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM [BorrowRecords] "
                + "WHERE [readerId] = ? AND [status] = 'BORROWING'";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, readerId);
            try (ResultSet rs = statement.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    public BorrowRecord borrow(String readerId, String copyId) throws SQLException {
        ServiceValidatorNoDependency.requireText(readerId, "readerId");
        ServiceValidatorNoDependency.requireText(copyId, "copyId");

        try (Connection connection = DatabaseConnection.getConnection()) {
            connection.setAutoCommit(false);
            try {
                Reader reader = findReader(connection, readerId)
                        .orElseThrow(() -> new ReaderNotFoundException(readerId));
                if (reader.isBorrowingBlocked()) {
                    throw new ReaderBlockedException(readerId);
                }

                BookCopy copy = findCopy(connection, copyId)
                        .orElseThrow(() -> new BookCopyNotFoundException(copyId));
                if (!"AVAILABLE".equalsIgnoreCase(copy.getStatus())) {
                    throw new BookCopyUnavailableException(copyId);
                }

                int activeLoans = countActiveLoans(connection, readerId);
                if (activeLoans >= MAX_ACTIVE_LOANS) {
                    throw new BorrowLimitExceededException(MAX_ACTIVE_LOANS);
                }

                String requestId = UUID.randomUUID().toString();
                String loanId = UUID.randomUUID().toString();
                LocalDateTime now = LocalDateTime.now();
                LocalDate borrowedAt = LocalDate.now();
                LocalDate dueAt = borrowedAt.plusDays(LOAN_PERIOD_DAYS);

                try (PreparedStatement request = connection.prepareStatement(
                        "INSERT INTO [BorrowRequests] "
                        + "([requestId], [readerId], [copyId], [requestedAt], [status], "
                        + "[reviewedByUserId], [approvedDate], [decisionNote]) "
                        + "VALUES (?, ?, ?, ?, 'APPROVED', NULL, ?, 'Approved automatically')")) {
                    request.setString(1, requestId);
                    request.setString(2, readerId);
                    request.setString(3, copyId);
                    request.setTimestamp(4, Timestamp.valueOf(now));
                    request.setTimestamp(5, Timestamp.valueOf(now));
                    request.executeUpdate();
                }

                try (PreparedStatement record = connection.prepareStatement(
                        "INSERT INTO [BorrowRecords] "
                        + "([loanId], [requestId], [readerId], [copyId], [borrowedAt], [dueAt], "
                        + "[returnedAt], [returnCondition], [status]) "
                        + "VALUES (?, ?, ?, ?, ?, ?, NULL, NULL, 'BORROWING')")) {
                    record.setString(1, loanId);
                    record.setString(2, requestId);
                    record.setString(3, readerId);
                    record.setString(4, copyId);
                    record.setDate(5, Date.valueOf(borrowedAt));
                    record.setDate(6, Date.valueOf(dueAt));
                    record.executeUpdate();
                }

                try (PreparedStatement updateCopy = connection.prepareStatement(
                        "UPDATE [BookCopies] SET [status] = 'BORROWED' WHERE [copyId] = ?")) {
                    updateCopy.setString(1, copyId);
                    updateCopy.executeUpdate();
                }

                connection.commit();
                BorrowRecord result = new BorrowRecord();
                result.setLoanId(loanId);
                result.setRequestId(requestId);
                result.setReaderId(readerId);
                result.setCopyId(copyId);
                result.setBorrowedAt(borrowedAt);
                result.setDueAt(dueAt);
                result.setStatus("BORROWING");
                return result;
            } catch (SQLException | RuntimeException e) {
                connection.rollback();
                throw e;
            } finally {
                connection.setAutoCommit(true);
            }
        }
    }

    public BorrowRecord returnBook(String loanId, String returnCondition) throws SQLException {
        ServiceValidatorNoDependency.requireText(loanId, "loanId");

        try (Connection connection = DatabaseConnection.getConnection()) {
            connection.setAutoCommit(false);
            try {
                BorrowRecord record = findRecord(connection, loanId)
                        .orElseThrow(() -> new BorrowRecordNotFoundException(loanId));
                if ("RETURNED".equalsIgnoreCase(record.getStatus())) {
                    throw new IllegalStateException("Phiếu mượn " + loanId + " đã được trả.");
                }

                LocalDate returnedAt = LocalDate.now();
                record.setReturnedAt(returnedAt);
                record.setReturnCondition(returnCondition);
                record.setStatus("RETURNED");

                try (PreparedStatement updateRecord = connection.prepareStatement(
                        "UPDATE [BorrowRecords] SET [returnedAt] = ?, [returnCondition] = ?, "
                        + "[status] = 'RETURNED' WHERE [loanId] = ?")) {
                    updateRecord.setDate(1, Date.valueOf(returnedAt));
                    updateRecord.setString(2, returnCondition);
                    updateRecord.setString(3, loanId);
                    updateRecord.executeUpdate();
                }

                try (PreparedStatement updateCopy = connection.prepareStatement(
                        "UPDATE [BookCopies] SET [status] = 'AVAILABLE' WHERE [copyId] = ?")) {
                    updateCopy.setString(1, record.getCopyId());
                    updateCopy.executeUpdate();
                }

                if (record.getDueAt() != null && returnedAt.isAfter(record.getDueAt())) {
                    long overdueDays = ChronoUnit.DAYS.between(record.getDueAt(), returnedAt);
                    BigDecimal amount = FINE_PER_OVERDUE_DAY.multiply(BigDecimal.valueOf(overdueDays));
                    insertFine(connection, record, amount);
                }

                connection.commit();
                return record;
            } catch (SQLException | RuntimeException e) {
                connection.rollback();
                throw e;
            } finally {
                connection.setAutoCommit(true);
            }
        }
    }

    public Optional<BorrowRecord> findRecord(Connection connection, String loanId) throws SQLException {
        String sql = "SELECT [loanId], [requestId], [readerId], [copyId], [borrowedAt], [dueAt], "
                + "[returnedAt], [returnCondition], [status] FROM [BorrowRecords] WHERE [loanId] = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, loanId);
            try (ResultSet rs = statement.executeQuery()) {
                if (!rs.next()) return Optional.empty();
                return Optional.of(mapRecord(rs));
            }
        }
    }

    private void insertFine(Connection connection, BorrowRecord record, BigDecimal amount) throws SQLException {
        String sql = "INSERT INTO [Fines] "
                + "([fineId], [loanId], [readerId], [amount], [reason], [issuedAt], "
                + "[createdAt], [paidAt], [paymentStatus]) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, NULL, 'UNPAID')";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, UUID.randomUUID().toString());
            statement.setString(2, record.getLoanId());
            statement.setString(3, record.getReaderId());
            statement.setBigDecimal(4, amount);
            statement.setString(5, "Trả sách quá hạn");
            statement.setDate(6, Date.valueOf(LocalDate.now()));
            statement.setTimestamp(7, Timestamp.valueOf(LocalDateTime.now()));
            statement.executeUpdate();
        }
    }

    private static BookCopy mapCopy(ResultSet rs) throws SQLException {
        BookCopy copy = new BookCopy();
        copy.setCopyId(rs.getString("copyId"));
        copy.setBookId(rs.getString("bookId"));
        copy.setBarcode(rs.getString("barcode"));
        copy.setShelfLocation(rs.getString("shelfLocation"));
        copy.setLocation(rs.getString("location"));
        copy.setStatus(rs.getString("status"));
        copy.setCondition(rs.getString("condition"));
        return copy;
    }

    private static BorrowRecord mapRecord(ResultSet rs) throws SQLException {
        BorrowRecord record = new BorrowRecord();
        record.setLoanId(rs.getString("loanId"));
        record.setRequestId(rs.getString("requestId"));
        record.setReaderId(rs.getString("readerId"));
        record.setCopyId(rs.getString("copyId"));
        Date borrowedAt = rs.getDate("borrowedAt");
        Date dueAt = rs.getDate("dueAt");
        Date returnedAt = rs.getDate("returnedAt");
        record.setBorrowedAt(borrowedAt == null ? null : borrowedAt.toLocalDate());
        record.setDueAt(dueAt == null ? null : dueAt.toLocalDate());
        record.setReturnedAt(returnedAt == null ? null : returnedAt.toLocalDate());
        record.setReturnCondition(rs.getString("returnCondition"));
        record.setStatus(rs.getString("status"));
        return record;
    }

    private static final class ServiceValidatorNoDependency {
        private static void requireText(String value, String field) {
            if (value == null || value.trim().isEmpty()) {
                throw new IllegalArgumentException(field + " must not be blank.");
            }
        }
    }
}
