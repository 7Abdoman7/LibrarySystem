package com.library.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class BookDTO {
    private String id;
    private String isbn;
    private String title;
    private String authorId;
    private String authorName;
    private String genre;
    private int publishedYear;
    private int totalCopies;
    private int availableCopies;
}
