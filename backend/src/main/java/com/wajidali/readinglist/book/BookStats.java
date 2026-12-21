package com.wajidali.readinglist.book;

/** Shelf summary shown above the list. {@code averageRating} is null until a book has been rated. */
public record BookStats(long total, long toRead, long reading, long finished, Double averageRating) {
}
