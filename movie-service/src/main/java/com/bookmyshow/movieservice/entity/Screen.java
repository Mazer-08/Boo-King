package com.bookmyshow.movieservice.entity;

import jakarta.persistence.*;
import lombok.*;

/**
 * Screen entity — belongs to a Theatre.
 *
 * @ManyToOne: Many screens belong to ONE theatre.
 *   Creates a theatre_id FK column in the screens table.
 *
 * FetchType.LAZY (default for @ManyToOne): Theatre data is NOT loaded
 *   unless you explicitly access screen.getTheatre(). This avoids the N+1 problem.
 *   If you set EAGER, every Screen query also fetches its Theatre — often unnecessary.
 */
@Entity
@Table(name = "screens")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Screen {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    private Integer totalSeats;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "theatre_id", nullable = false)
    private Theatre theatre;
}
