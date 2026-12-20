package com.wajidali.readinglist.book;

import java.util.List;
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
    public List<Book> list(BookStatus status) {
        return status == null
                ? repository.findAllByOrderByUpdatedAtDesc()
                : repository.findByStatusOrderByUpdatedAtDesc(status);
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
