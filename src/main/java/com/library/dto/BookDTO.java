package com.library.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BookDTO {
    private String id;
    private String title;
    private String author;
    private String category;
    private String isbn;
    private String description;
    private Integer quantity;
    private Integer availableQuantity;
    private String imageUrl;
    private Boolean isActive;
}
