package com.bookmyshow.movieservice.entity;

import jakarta.persistence.*;
import lombok.*;

/**
 * Theatre entity.
 * A Theatre has many Screens (one-to-many relationship).
 * The Screens are owned by Theatre — Theatre is the "one" side.
 */
@Entity
@Table(name = "theatres")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Theatre {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    private String city;

    private String address;
}
