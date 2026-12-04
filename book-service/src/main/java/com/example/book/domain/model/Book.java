package com.example.book.domain.model;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
@EqualsAndHashCode(onlyExplicitlyIncluded = true)


public class Book{
    @EqualsAndHashCode.Include
    private Long id;
    private String title;
    private String author;
    private String isbn;
    private boolean available;

}