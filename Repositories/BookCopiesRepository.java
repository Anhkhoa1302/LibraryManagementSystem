package Repositories;

import Model.BookCopy;
import Infrastructure.DatabaseConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class BookCopiesRepository {
    private static final String COLUMNS =
            "[copyId], [bookId], [barcode], [shelfLocation], [location], [status], [condition]";

    public List<BookCopy> findAll() throws SQLException {
        return query("SELECT " + COLUMNS + " FROM [BookCopies]");
    }

    public Optional<BookCopy> findById(String copyId) throws SQLException {
        return first(query("SELECT " + COLUMNS + " FROM [BookCopies] WHERE [copyId] = ?", copyId));
    }

    public List<BookCopy> findByBookId(String bookId) throws SQLException {
        return query("SELECT " + COLUMNS + " FROM [BookCopies] WHERE [bookId] = ?", bookId);
    }

    public Optional<BookCopy> findByBarcode(String barcode) throws SQLException {
        return first(query("SELECT " + COLUMNS + " FROM [BookCopies] WHERE [barcode] = ?", barcode));
    }

    public void insert(BookCopy copy) throws SQLException {
        String sql = "INSERT INTO [BookCopies] (" + COLUMNS + ") VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            bind(statement, copy);
            statement.executeUpdate();
        }
    }

    public boolean update(BookCopy copy) throws SQLException {
        String sql = "UPDATE [BookCopies] SET [bookId] = ?, [barcode] = ?, [shelfLocation] = ?, "
                + "[location] = ?, [status] = ?, [condition] = ? WHERE [copyId] = ?";
        try (Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, copy.getBookId());
            statement.setString(2, copy.getBarcode());
            statement.setString(3, copy.getShelfLocation());
            statement.setString(4, copy.getLocation());
            statement.setString(5, copy.getStatus());
            statement.setString(6, copy.getCondition());
            statement.setString(7, copy.getCopyId());
            return statement.executeUpdate() > 0;
        }
    }

    public boolean deleteById(String copyId) throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(
                        "DELETE FROM [BookCopies] WHERE [copyId] = ?")) {
            statement.setString(1, copyId);
            return statement.executeUpdate() > 0;
        }
    }

    private static List<BookCopy> query(String sql, String... parameters) throws SQLException {
        List<BookCopy> copies = new ArrayList<>();
        try (Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            for (int i = 0; i < parameters.length; i++) {
                statement.setString(i + 1, parameters[i]);
            }
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    copies.add(mapRow(resultSet));
                }
            }
        }
        return copies;
    }

    private static Optional<BookCopy> first(List<BookCopy> copies) {
        return copies.isEmpty() ? Optional.empty() : Optional.of(copies.get(0));
    }

    private static BookCopy mapRow(ResultSet rs) throws SQLException {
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

    private static void bind(PreparedStatement statement, BookCopy copy) throws SQLException {
        statement.setString(1, copy.getCopyId());
        statement.setString(2, copy.getBookId());
        statement.setString(3, copy.getBarcode());
        statement.setString(4, copy.getShelfLocation());
        statement.setString(5, copy.getLocation());
        statement.setString(6, copy.getStatus());
        statement.setString(7, copy.getCondition());
    }
}
