package com.library.exception;

public class BorrowLimitExceededException extends RuntimeException {
    public BorrowLimitExceededException(String userId, int limit) {
        super("User " + userId + " has reached the borrow limit of " + limit + " books.");
    }
}
