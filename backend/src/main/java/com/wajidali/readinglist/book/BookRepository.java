package com.wajidali.readinglist.book;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface BookRepository extends JpaRepository<Book, Long> {

    /**
     * Lists books, newest activity first. {@code status} and {@code pattern} are both optional;
     * {@code pattern} is a lower-cased SQL LIKE pattern (with {@code \} as the escape character).
     */
    @Query("""
            select b from Book b
            where (:status is null or b.status = :status)
              and (:pattern is null
                   or lower(b.title) like :pattern escape '\\'
                   or lower(b.author) like :pattern escape '\\')
            order by b.updatedAt desc, b.id desc
            """)
    List<Book> search(@Param("status") BookStatus status, @Param("pattern") String pattern);

    long countByStatus(BookStatus status);

    @Query("select avg(b.rating) from Book b where b.rating is not null")
    Double averageRating();
}
