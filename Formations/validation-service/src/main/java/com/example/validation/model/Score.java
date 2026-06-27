package com.example.validation.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "score")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Score {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    private Long defiId;
    private Long userId;

    // computed score based on time (higher is better)
    private Integer score;

    // time taken in seconds to validate
    private Integer timeTakenSeconds;

    // status: e.g. "pending", "validé", "failed"
    private String status = "pending";
}