package com.library.exception;

public class InvalidBookInventoryException extends RuntimeException {
    public InvalidBookInventoryException(String bookId, int borrowedCopies, int requestedTotalCopies) {
        super("Book " + bookId + " has " + borrowedCopies
                + " borrowed copies, so total copies cannot be reduced to " + requestedTotalCopies + ".");
    }
}
