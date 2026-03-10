package com.bookmyshow.movieservice.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

/**
 * Movie entity.
 * Simple "leaf" entity — no relationships, just data.
 *
 * WHY @Column(nullable = false)?
 *   Creates NOT NULL constraint in the DB table.
 *   Combined with @NotBlank in the DTO, we have validation at BOTH layers:
 *   - API level (DTO validation) → nice error messages
 *   - DB level (column constraint) → safety net
 */
@Entity
@Table(name = "movies")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Movie {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    private Integer duration; // in minutes

    private String genre;

    private String language;

    private LocalDate releaseDate;

    private Double rating;

    private String posterUrl;
}
