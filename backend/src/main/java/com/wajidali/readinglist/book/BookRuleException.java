package com.wajidali.readinglist.book;

/** Raised when a request is well-formed but breaks a business rule. */
public class BookRuleException extends RuntimeException {

    public BookRuleException(String message) {
        super(message);
    }
}
