package com.network.dto;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ArticleDto {
    private Long id;
    private String title;
    private String author;
    private String content;
    private LocalDateTime date;
    private String theme;
    /** Identifiant de l'auteur : permet au front d'afficher Modifier / Supprimer à l'auteur seulement. */
    private Long authorId;
}
