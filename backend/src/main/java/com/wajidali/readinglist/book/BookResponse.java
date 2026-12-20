package com.wajidali.readinglist.book;

import java.time.Instant;

public record BookResponse(
        Long id,
        String title,
        String author,
        BookStatus status,
        Integer rating,
        String notes,
        Instant createdAt,
        Instant updatedAt) {

    public static BookResponse from(Book book) {
        return new BookResponse(
                book.getId(),
                book.getTitle(),
                book.getAuthor(),
                book.getStatus(),
                book.getRating(),
                book.getNotes(),
                book.getCreatedAt(),
                book.getUpdatedAt());
    }
}
