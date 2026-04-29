package com.library.data.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Book {
    private String id;
    private String isbn;
    private String title;
    private String authorId;
    private String genre;
    private int publishedYear;
    private int totalCopies;
    private int availableCopies;
}
