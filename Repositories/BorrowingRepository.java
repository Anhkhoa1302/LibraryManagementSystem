package Repositories;

import Model.BookCopy;
import Model.BorrowRecord;
import Model.Reader;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;

public class BorrowingRepository {
    public Optional<Reader> findReader(Connection connection, String readerId) throws SQLException {
        String sql = "SELECT [readerId], [userId], [registeredAt], [borrowingBlocked] "
                + "FROM [Readers] WHERE [readerId] = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, readerId);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    return Optional.empty();
                }
                Reader reader = new Reader();
                reader.setReaderId(resultSet.getString("readerId"));
                reader.setUserId(resultSet.getString("userId"));
                Date registeredAt = resultSet.getDate("registeredAt");
                reader.setRegisteredAt(registeredAt == null ? null : registeredAt.toLocalDate());
                reader.setBorrowingBlocked(resultSet.getBoolean("borrowingBlocked"));
                return Optional.of(reader);
            }
        }
    }

    public Optional<BookCopy> findCopy(Connection connection, String copyId) throws SQLException {
        String sql = "SELECT [copyId], [bookId], [barcode], [shelfLocation], [location], [status], [condition] "
                + "FROM [BookCopies] WHERE [copyId] = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, copyId);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    return Optional.empty();
                }
                BookCopy copy = new BookCopy();
                copy.setCopyId(resultSet.getString("copyId"));
                copy.setBookId(resultSet.getString("bookId"));
                copy.setBarcode(resultSet.getString("barcode"));
                copy.setShelfLocation(resultSet.getString("shelfLocation"));
                copy.setLocation(resultSet.getString("location"));
                copy.setStatus(resultSet.getString("status"));
                copy.setCondition(resultSet.getString("condition"));
                return Optional.of(copy);
            }
        }
    }

    public int countLoansByStatus(Connection connection, String readerId, String status) throws SQLException {
        String sql = "SELECT COUNT(*) FROM [BorrowRecords] "
                + "WHERE [readerId] = ? AND [status] = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, readerId);
            statement.setString(2, status);
            try (ResultSet resultSet = statement.executeQuery()) {
                resultSet.next();
                return resultSet.getInt(1);
            }
        }
    }

    public void insertBorrowRequest(Connection connection, String requestId, String readerId,
                                     String copyId, LocalDateTime requestedAt, String status,
                                     LocalDateTime approvedAt, String decisionNote) throws SQLException {
        String sql = "INSERT INTO [BorrowRequests] "
                + "([requestId], [readerId], [copyId], [requestedAt], [status], "
                + "[reviewedByUserId], [approvedDate], [decisionNote]) "
                + "VALUES (?, ?, ?, ?, ?, NULL, ?, ?)";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, requestId);
            statement.setString(2, readerId);
            statement.setString(3, copyId);
            statement.setTimestamp(4, Timestamp.valueOf(requestedAt));
            statement.setString(5, status);
            statement.setTimestamp(6, Timestamp.valueOf(approvedAt));
            statement.setString(7, decisionNote);
            statement.executeUpdate();
        }
    }

    public void insertBorrowRecord(Connection connection, BorrowRecord record) throws SQLException {
        String sql = "INSERT INTO [BorrowRecords] "
                + "([loanId], [requestId], [readerId], [copyId], [borrowedAt], [dueAt], "
                + "[returnedAt], [returnCondition], [status]) "
                + "VALUES (?, ?, ?, ?, ?, ?, NULL, NULL, ?)";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, record.getLoanId());
            statement.setString(2, record.getRequestId());
            statement.setString(3, record.getReaderId());
            statement.setString(4, record.getCopyId());
            statement.setDate(5, Date.valueOf(record.getBorrowedAt()));
            statement.setDate(6, Date.valueOf(record.getDueAt()));
            statement.setString(7, record.getStatus());
            statement.executeUpdate();
        }
    }

    public void updateCopyStatus(Connection connection, String copyId, String status) throws SQLException {
        String sql = "UPDATE [BookCopies] SET [status] = ? WHERE [copyId] = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, status);
            statement.setString(2, copyId);
            statement.executeUpdate();
        }
    }

    public int markCopyBorrowedIfAvailable(Connection connection, String copyId, String borrowedStatus)
            throws SQLException {
        String sql = "UPDATE [BookCopies] SET [status] = ? "
                + "WHERE [copyId] = ? AND [status] = 'AVAILABLE'";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, borrowedStatus);
            statement.setString(2, copyId);
            return statement.executeUpdate();
        }
    }

    public Optional<BorrowRecord> findRecord(Connection connection, String loanId) throws SQLException {
        String sql = "SELECT [loanId], [requestId], [readerId], [copyId], [borrowedAt], [dueAt], "
                + "[returnedAt], [returnCondition], [status] "
                + "FROM [BorrowRecords] WHERE [loanId] = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, loanId);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    return Optional.empty();
                }
                BorrowRecord record = new BorrowRecord();
                record.setLoanId(resultSet.getString("loanId"));
                record.setRequestId(resultSet.getString("requestId"));
                record.setReaderId(resultSet.getString("readerId"));
                record.setCopyId(resultSet.getString("copyId"));
                Date borrowedAt = resultSet.getDate("borrowedAt");
                Date dueAt = resultSet.getDate("dueAt");
                Date returnedAt = resultSet.getDate("returnedAt");
                record.setBorrowedAt(borrowedAt == null ? null : borrowedAt.toLocalDate());
                record.setDueAt(dueAt == null ? null : dueAt.toLocalDate());
                record.setReturnedAt(returnedAt == null ? null : returnedAt.toLocalDate());
                record.setReturnCondition(resultSet.getString("returnCondition"));
                record.setStatus(resultSet.getString("status"));
                return Optional.of(record);
            }
        }
    }

    public void updateBorrowRecordAsReturned(Connection connection, BorrowRecord record) throws SQLException {
        String sql = "UPDATE [BorrowRecords] SET [returnedAt] = ?, [returnCondition] = ?, "
                + "[status] = ? WHERE [loanId] = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setDate(1, Date.valueOf(record.getReturnedAt()));
            statement.setString(2, record.getReturnCondition());
            statement.setString(3, record.getStatus());
            statement.setString(4, record.getLoanId());
            statement.executeUpdate();
        }
    }

    public void insertFine(Connection connection, String fineId, BorrowRecord record,
                           java.math.BigDecimal amount, String reason, LocalDate issuedAt,
                           LocalDateTime createdAt, String paymentStatus) throws SQLException {
        String sql = "INSERT INTO [Fines] "
                + "([fineId], [loanId], [readerId], [amount], [reason], [issuedAt], "
                + "[createdAt], [paidAt], [paymentStatus]) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, NULL, ?)";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, fineId);
            statement.setString(2, record.getLoanId());
            statement.setString(3, record.getReaderId());
            statement.setBigDecimal(4, amount);
            statement.setString(5, reason);
            statement.setDate(6, Date.valueOf(issuedAt));
            statement.setTimestamp(7, Timestamp.valueOf(createdAt));
            statement.setString(8, paymentStatus);
            statement.executeUpdate();
        }
    }
}
