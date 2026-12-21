package com.wajidali.readinglist.book;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest
@AutoConfigureMockMvc
class BookControllerTest {

    @Autowired
    MockMvc mvc;

    @Autowired
    ObjectMapper json;

    @Autowired
    BookRepository repository;

    @BeforeEach
    void clean() {
        repository.deleteAll();
    }

    private long createBook(String title, String status, Integer rating) throws Exception {
        Map<String, Object> body = new java.util.HashMap<>();
        body.put("title", title);
        body.put("author", "Test Author");
        body.put("status", status);
        body.put("rating", rating);
        MvcResult result = mvc.perform(post("/api/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(body)))
                .andExpect(status().isCreated())
                .andReturn();
        return json.readTree(result.getResponse().getContentAsString()).get("id").asLong();
    }

    @Test
    void createsAndFetchesABook() throws Exception {
        long id = createBook("Clean Code", "TO_READ", null);

        mvc.perform(get("/api/books/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title", is("Clean Code")))
                .andExpect(jsonPath("$.status", is("TO_READ")))
                .andExpect(jsonPath("$.createdAt", notNullValue()));
    }

    @Test
    void createReturnsLocationHeader() throws Exception {
        Map<String, Object> body = Map.of("title", "Domain-Driven Design", "author", "Eric Evans", "status", "READING");
        mvc.perform(post("/api/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(body)))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", org.hamcrest.Matchers.startsWith("/api/books/")));
    }

    @Test
    void rejectsMissingTitleWithFieldErrors() throws Exception {
        Map<String, Object> body = Map.of("title", " ", "author", "Someone", "status", "TO_READ");
        mvc.perform(post("/api/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(body)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", is("Validation failed")))
                .andExpect(jsonPath("$.errors.title", is("Title is required")));
    }

    @Test
    void rejectsRatingOutsideRange() throws Exception {
        Map<String, Object> body = Map.of("title", "Book", "author", "Author", "status", "FINISHED", "rating", 9);
        mvc.perform(post("/api/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(body)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.rating", is("Rating must be between 1 and 5")));
    }

    @Test
    void ratingRequiresAFinishedBook() throws Exception {
        Map<String, Object> body = Map.of("title", "Book", "author", "Author", "status", "READING", "rating", 4);
        mvc.perform(post("/api/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(body)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", is("A rating can only be given to a finished book")));
    }

    @Test
    void updatesABook() throws Exception {
        long id = createBook("Refactoring", "READING", null);

        Map<String, Object> body =
                Map.of("title", "Refactoring", "author", "Martin Fowler", "status", "FINISHED", "rating", 5);
        mvc.perform(put("/api/books/" + id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(body)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("FINISHED")))
                .andExpect(jsonPath("$.rating", is(5)))
                .andExpect(jsonPath("$.author", is("Martin Fowler")));
    }

    @Test
    void filtersByStatus() throws Exception {
        createBook("One", "TO_READ", null);
        createBook("Two", "READING", null);
        createBook("Three", "READING", null);

        mvc.perform(get("/api/books").param("status", "READING"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));

        mvc.perform(get("/api/books")).andExpect(jsonPath("$", hasSize(3)));
    }

    @Test
    void deletesABookThenReturnsNotFound() throws Exception {
        long id = createBook("Temporary", "TO_READ", null);

        mvc.perform(delete("/api/books/" + id)).andExpect(status().isNoContent());
        mvc.perform(get("/api/books/" + id))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message", is("Book " + id + " was not found")));
    }

    private void createBy(String title, String author, String status) throws Exception {
        Map<String, Object> body = Map.of("title", title, "author", author, "status", status);
        mvc.perform(post("/api/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(body)))
                .andExpect(status().isCreated());
    }

    @Test
    void searchesTitleAndAuthorCaseInsensitively() throws Exception {
        createBy("Refactoring", "Martin Fowler", "TO_READ");
        createBy("Clean Code", "Robert Martin", "READING");
        createBy("Effective Java", "Joshua Bloch", "FINISHED");

        mvc.perform(get("/api/books").param("q", "MARTIN"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));

        mvc.perform(get("/api/books").param("q", "effective"))
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].title", is("Effective Java")));
    }

    @Test
    void searchCombinesWithStatusFilter() throws Exception {
        createBy("Refactoring", "Martin Fowler", "TO_READ");
        createBy("Clean Code", "Robert Martin", "READING");

        mvc.perform(get("/api/books").param("q", "martin").param("status", "READING"))
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].title", is("Clean Code")));
    }

    @Test
    void searchTreatsWildcardsLiterally() throws Exception {
        createBy("100% Fiction", "Someone", "TO_READ");
        createBy("Plain Title", "Someone Else", "TO_READ");

        mvc.perform(get("/api/books").param("q", "%"))
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].title", is("100% Fiction")));
    }

    @Test
    void blankSearchReturnsEverything() throws Exception {
        createBy("One", "A", "TO_READ");
        createBy("Two", "B", "TO_READ");

        mvc.perform(get("/api/books").param("q", "  ")).andExpect(jsonPath("$", hasSize(2)));
    }

    @Test
    void statsSummariseTheShelf() throws Exception {
        createBook("A", "TO_READ", null);
        createBook("B", "READING", null);
        createBook("C", "FINISHED", 5);
        createBook("D", "FINISHED", 4);

        mvc.perform(get("/api/books/stats"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total", is(4)))
                .andExpect(jsonPath("$.toRead", is(1)))
                .andExpect(jsonPath("$.reading", is(1)))
                .andExpect(jsonPath("$.finished", is(2)))
                .andExpect(jsonPath("$.averageRating", is(4.5)));
    }

    @Test
    void statsOnAnEmptyShelfHaveNoAverage() throws Exception {
        mvc.perform(get("/api/books/stats"))
                .andExpect(jsonPath("$.total", is(0)))
                .andExpect(jsonPath("$.averageRating").value(org.hamcrest.Matchers.nullValue()));
    }

    @Test
    void publishesOpenApiDocument() throws Exception {
        mvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paths['/api/books']").exists())
                .andExpect(jsonPath("$.paths['/api/books/stats']").exists());
    }

    @Test
    void unknownStatusFilterIsABadRequest() throws Exception {
        mvc.perform(get("/api/books").param("status", "SOMEDAY")).andExpect(status().isBadRequest());
    }
}
