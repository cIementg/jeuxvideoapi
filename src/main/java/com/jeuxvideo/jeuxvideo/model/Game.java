package com.jeuxvideo.jeuxvideo.model;

import java.time.Instant;
import java.util.List;

import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.mapping.Document;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Document(collection = "games")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Game {

    @Id
    private String id;

    @NotBlank
    @Size(min = 1)
    private String titre;

    @NotEmpty
    private List<@NotBlank String> genre;

    @NotEmpty
    private List<@NotBlank String> plateforme;

    private String editeur;
    private String developpeur;

    @Min(1970)
    @Max(3000)
    private Integer annee_sortie;

    @Min(0)
    @Max(100)
    private Integer metacritic_score;

    @Min(0)
    private Integer temps_jeu_heures;

    @NotNull
    @Builder.Default
    private Boolean termine = false;

    @Builder.Default
    private Boolean favori = false;

    @CreatedDate
    private Instant date_ajout;

    @LastModifiedDate
    private Instant date_modification;
}

