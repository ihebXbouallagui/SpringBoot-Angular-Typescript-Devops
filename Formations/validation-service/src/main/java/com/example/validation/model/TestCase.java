package com.example.validation.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "test_case")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TestCase {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "defi_id", nullable = false)
    private Long defiId;

    @Column(name = "input_data", columnDefinition = "TEXT", nullable = false)
    @JsonProperty("input")
    private String inputData;

    @Column(name = "expected_output", columnDefinition = "TEXT", nullable = false)
    private String expectedOutput;

    @Column(name = "points", nullable = false)
    private Integer points = 0;

    @Column(name = "is_hidden", nullable = false)
    private Boolean isHidden = false;
}