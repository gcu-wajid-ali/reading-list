package com.wajidali.readinglist.book;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record BookRequest(
        @NotBlank(message = "Title is required") @Size(max = 200, message = "Title must be 200 characters or fewer") String title,
        @NotBlank(message = "Author is required") @Size(max = 200, message = "Author must be 200 characters or fewer") String author,
        @NotNull(message = "Status is required") BookStatus status,
        @Min(value = 1, message = "Rating must be between 1 and 5") @Max(value = 5, message = "Rating must be between 1 and 5") Integer rating,
        @Size(max = 1000, message = "Notes must be 1000 characters or fewer") String notes) {
}
