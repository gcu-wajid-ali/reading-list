package com.wajidali.readinglist.book;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;

class BookServiceTest {

    @Test
    void blankQueriesProduceNoPattern() {
        assertNull(BookService.toPattern(null));
        assertNull(BookService.toPattern(""));
        assertNull(BookService.toPattern("   "));
    }

    @Test
    void patternIsTrimmedLowerCasedAndWrapped() {
        assertEquals("%clean code%", BookService.toPattern("  Clean Code "));
    }

    @Test
    void likeWildcardsAndBackslashesAreEscaped() {
        assertEquals("%100\\%%", BookService.toPattern("100%"));
        assertEquals("%a\\_b%", BookService.toPattern("a_b"));
        assertEquals("%a\\\\b%", BookService.toPattern("a\\b"));
    }
}
