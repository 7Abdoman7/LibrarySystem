package com.library.exception;

public class BookUnavailableException extends RuntimeException {
    public BookUnavailableException(String bookId) {
        super("No copies available for book with id: " + bookId);
    }
}
