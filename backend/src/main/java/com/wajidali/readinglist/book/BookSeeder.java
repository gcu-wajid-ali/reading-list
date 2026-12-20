package com.wajidali.readinglist.book;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/** Adds a few starter books on first run so the UI is not empty. */
@Component
@ConditionalOnProperty(name = "readinglist.seed", havingValue = "true", matchIfMissing = true)
public class BookSeeder implements CommandLineRunner {

    private final BookRepository repository;

    public BookSeeder(BookRepository repository) {
        this.repository = repository;
    }

    @Override
    public void run(String... args) {
        if (repository.count() > 0) {
            return;
        }
        repository.save(book("The Pragmatic Programmer", "Andrew Hunt and David Thomas", BookStatus.FINISHED, 5,
                "Still the best short guide to craft."));
        repository.save(book("Designing Data-Intensive Applications", "Martin Kleppmann", BookStatus.READING, null,
                "Chapter 5 on replication next."));
        repository.save(book("Refactoring", "Martin Fowler", BookStatus.TO_READ, null, null));
    }

    private static Book book(String title, String author, BookStatus status, Integer rating, String notes) {
        Book book = new Book();
        book.setTitle(title);
        book.setAuthor(author);
        book.setStatus(status);
        book.setRating(rating);
        book.setNotes(notes);
        return book;
    }
}
