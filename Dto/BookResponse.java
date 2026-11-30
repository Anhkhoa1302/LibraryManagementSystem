package Dto;

import Model.Book;

public record BookResponse(
        String bookId,
        String isbn,
        String title,
        int publicationYear,
        String language,
        boolean active
) {
    public static BookResponse from(Book book) {
        return new BookResponse(
                book.getBookId(),
                book.getIsbn(),
                book.getTitle(),
                book.getPublicationYear(),
                book.getLanguage(),
                book.isActive());
    }
}
