package com.example.demoprj.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MovieDTO {
    private Long id;
    private String title;
    private String description;
    private Integer duration;
    private String director;
    private String cast;
    private String posterUrl;
    private LocalDate releaseDate;
    private Long genreId;
    private String genreName;
}
