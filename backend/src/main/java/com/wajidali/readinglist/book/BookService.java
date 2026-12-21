package com.wajidali.readinglist.book;

import java.util.List;
import java.util.Locale;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class BookService {

    private final BookRepository repository;

    public BookService(BookRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<Book> list(BookStatus status, String query) {
        return repository.search(status, toPattern(query));
    }

    @Transactional(readOnly = true)
    public BookStats stats() {
        long toRead = repository.countByStatus(BookStatus.TO_READ);
        long reading = repository.countByStatus(BookStatus.READING);
        long finished = repository.countByStatus(BookStatus.FINISHED);
        Double average = repository.averageRating();
        Double rounded = average == null ? null : Math.round(average * 10) / 10.0;
        return new BookStats(toRead + reading + finished, toRead, reading, finished, rounded);
    }

    @Transactional(readOnly = true)
    public Book get(Long id) {
        return repository.findById(id).orElseThrow(() -> new BookNotFoundException(id));
    }

    public Book create(BookRequest request) {
        Book book = new Book();
        apply(book, request);
        return repository.save(book);
    }

    public Book update(Long id, BookRequest request) {
        Book book = get(id);
        apply(book, request);
        return repository.save(book);
    }

    public void delete(Long id) {
        Book book = get(id);
        repository.delete(book);
    }

    /** Turns free text into a case-insensitive "contains" pattern, escaping LIKE wildcards. */
    static String toPattern(String query) {
        if (query == null || query.isBlank()) {
            return null;
        }
        String escaped = query.trim()
                .toLowerCase(Locale.ROOT)
                .replace("\\", "\\\\")
                .replace("%", "\\%")
                .replace("_", "\\_");
        return "%" + escaped + "%";
    }

    private void apply(Book book, BookRequest request) {
        if (request.rating() != null && request.status() != BookStatus.FINISHED) {
            throw new BookRuleException("A rating can only be given to a finished book");
        }
        book.setTitle(request.title().trim());
        book.setAuthor(request.author().trim());
        book.setStatus(request.status());
        book.setRating(request.rating());
        book.setNotes(request.notes() == null || request.notes().isBlank() ? null : request.notes().trim());
    }
}
