package com.wajidali.readinglist.book;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BookRepository extends JpaRepository<Book, Long> {

    List<Book> findAllByOrderByUpdatedAtDesc();

    List<Book> findByStatusOrderByUpdatedAtDesc(BookStatus status);
}
