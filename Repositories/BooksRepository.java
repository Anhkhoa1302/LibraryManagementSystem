package Repositories;

import Model.Book;
import Infrastructure.DatabaseConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class BooksRepository {
    private static final String COLUMNS = "[bookId], [isbn], [title], [authorId], [description], "
            + "[publicationYear], [language], [publisherId], [categoryId], [active]";

    public List<Book> findAll() throws SQLException {
        return query("SELECT " + COLUMNS + " FROM [Books]");
    }

    public Optional<Book> findById(String bookId) throws SQLException {
        return queryOne("SELECT " + COLUMNS + " FROM [Books] WHERE [bookId] = ?", bookId);
    }

    public Optional<Book> findByIsbn(String isbn) throws SQLException {
        return queryOne("SELECT " + COLUMNS + " FROM [Books] WHERE [isbn] = ?", isbn);
    }

    public List<Book> searchByTitle(String titlePattern) throws SQLException {
        return query("SELECT " + COLUMNS + " FROM [Books] WHERE [title] LIKE ?", titlePattern);
    }

    public void insert(Book book) throws SQLException {
        String sql = "INSERT INTO [Books] (" + COLUMNS + ") VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            bind(statement, book);
            statement.executeUpdate();
        }
    }

    public boolean update(Book book) throws SQLException {
        String sql = "UPDATE [Books] SET [isbn] = ?, [title] = ?, [authorId] = ?, "
                + "[description] = ?, [publicationYear] = ?, [language] = ?, [publisherId] = ?, "
                + "[categoryId] = ?, [active] = ? WHERE [bookId] = ?";
        try (Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, book.getIsbn());
            statement.setString(2, book.getTitle());
            statement.setString(3, book.getAuthorId());
            statement.setString(4, book.getDescription());
            statement.setInt(5, book.getPublicationYear());
            statement.setString(6, book.getLanguage());
            statement.setString(7, book.getPublisherId());
            statement.setString(8, book.getCategoryId());
            statement.setBoolean(9, book.isActive());
            statement.setString(10, book.getBookId());
            return statement.executeUpdate() > 0;
        }
    }

    public boolean deleteById(String bookId) throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(
                        "DELETE FROM [Books] WHERE [bookId] = ?")) {
            statement.setString(1, bookId);
            return statement.executeUpdate() > 0;
        }
    }

    private static List<Book> query(String sql, String... parameters) throws SQLException {
        List<Book> books = new ArrayList<>();
        try (Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            for (int i = 0; i < parameters.length; i++) {
                statement.setString(i + 1, parameters[i]);
            }
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    books.add(mapRow(resultSet));
                }
            }
        }
        return books;
    }

    private static Optional<Book> queryOne(String sql, String parameter) throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, parameter);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? Optional.of(mapRow(resultSet)) : Optional.empty();
            }
        }
    }

    private static Book mapRow(ResultSet rs) throws SQLException {
        Book book = new Book();
        book.setBookId(rs.getString("bookId"));
        book.setIsbn(rs.getString("isbn"));
        book.setTitle(rs.getString("title"));
        book.setAuthorId(rs.getString("authorId"));
        book.setDescription(rs.getString("description"));
        book.setPublicationYear(rs.getInt("publicationYear"));
        book.setLanguage(rs.getString("language"));
        book.setPublisherId(rs.getString("publisherId"));
        book.setCategoryId(rs.getString("categoryId"));
        book.setActive(rs.getBoolean("active"));
        return book;
    }

    private static void bind(PreparedStatement statement, Book book) throws SQLException {
        statement.setString(1, book.getBookId());
        statement.setString(2, book.getIsbn());
        statement.setString(3, book.getTitle());
        statement.setString(4, book.getAuthorId());
        statement.setString(5, book.getDescription());
        statement.setInt(6, book.getPublicationYear());
        statement.setString(7, book.getLanguage());
        statement.setString(8, book.getPublisherId());
        statement.setString(9, book.getCategoryId());
        statement.setBoolean(10, book.isActive());
    }
}
