package Tests;

import Dto.BookResponse;
import Dto.UserResponse;
import Exceptions.BookNotFoundException;
import Model.Book;
import Model.User;
import Services.BooksService;
import Services.BookCopiesService;
import Services.ReadersService;
import Services.ServiceValidator;
import Services.UsersService;

public class ServiceUnitTests {
    public static void main(String[] args) throws Exception {
        assertValidatorRejectsBlank();
        assertBooksRejectMissingTitle();
        assertBooksRejectMissingId();
        assertBooksRejectNegativeYear();
        assertCopyAndReaderRejectNull();
        assertUserRejectsInvalidEmail();
        assertNotFoundExceptionHasClearMessage();
        assertDtoDoesNotExposePassword();
        System.out.println("ServiceUnitTests: all tests passed");
    }

    private static void assertValidatorRejectsBlank() {
        expectIllegalArgument(() ->
                ServiceValidator.requireText("   ", "title"));
    }

    private static void assertBooksRejectMissingTitle() {
        Book book = validBook();
        book.setTitle(" ");
        expectIllegalArgument(() -> new BooksService().create(book));
    }

    private static void assertBooksRejectMissingId() {
        Book book = validBook();
        book.setBookId("");
        expectIllegalArgument(() -> new BooksService().create(book));
    }

    private static void assertBooksRejectNegativeYear() {
        Book book = validBook();
        book.setPublicationYear(-1);
        expectIllegalArgument(() -> new BooksService().create(book));
    }

    private static void assertCopyAndReaderRejectNull() {
        expectIllegalArgument(() -> new BookCopiesService().create(null));
        expectIllegalArgument(() -> new ReadersService().create(null));
    }

    private static void assertUserRejectsInvalidEmail() {
        User user = new User();
        user.setUserId("U001");
        user.setUsername("reader");
        user.setEmail("invalid-email");
        user.setPasswordHash("hash");
        user.setFullName("Reader");
        expectIllegalArgument(() -> new UsersService().create(user));
    }

    private static void assertNotFoundExceptionHasClearMessage() {
        BookNotFoundException exception = new BookNotFoundException("B404");
        expect(exception.getMessage().contains("B404"), "Exception message must contain the id");
    }

    private static void assertDtoDoesNotExposePassword() {
        User user = new User();
        user.setUserId("U001");
        user.setUsername("reader");
        user.setEmail("reader@example.com");
        user.setPasswordHash("SECRET");
        user.setFullName("Reader");

        UserResponse response = UserResponse.from(user);
        expect(!response.toString().contains("SECRET"),
                "UserResponse must not contain passwordHash");

        Book book = validBook();
        BookResponse.from(book);
    }

    private static Book validBook() {
        Book book = new Book();
        book.setBookId("B001");
        book.setTitle("Clean Code");
        book.setPublicationYear(2008);
        book.setActive(true);
        return book;
    }

    private static void expectIllegalArgument(ThrowingAction action) {
        try {
            action.run();
            throw new AssertionError("Expected IllegalArgumentException");
        } catch (IllegalArgumentException expected) {
            // expected
        } catch (Exception exception) {
            throw new AssertionError("Expected IllegalArgumentException", exception);
        }
    }

    private static void expect(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    @FunctionalInterface
    private interface ThrowingAction {
        void run() throws Exception;
    }
}
