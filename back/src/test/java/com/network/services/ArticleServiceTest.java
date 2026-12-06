package com.network.services;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.network.exceptions.ForbiddenException;
import com.network.exceptions.NotFoundException;
import com.network.models.Article;
import com.network.models.Theme;
import com.network.models.User;
import com.network.payload.request.ArticleRequest;
import com.network.repository.ArticleRepository;
import com.network.repository.CommentRepository;
import com.network.repository.ThemeRepository;

/**
 * Tests unitaires du contrôle d'autorisation : seul l'auteur peut modifier ou supprimer son article.
 * Les dépôts (accès base) et le service utilisateur sont simulés avec Mockito : pas besoin de base de données.
 */
@ExtendWith(MockitoExtension.class)
class ArticleServiceTest {

    @Mock private ArticleRepository articleRepository;
    @Mock private CommentRepository commentRepository;
    @Mock private ThemeRepository themeRepository;
    @Mock private UserService userService;
    @InjectMocks private ArticleService articleService;

    private User author;
    private User otherUser;
    private Article article;

    @BeforeEach
    void setUp() {
        author = new User();
        author.setId(1L);
        otherUser = new User();
        otherUser.setId(2L);
        Theme java = new Theme();
        java.setName("Java");
        article = new Article();
        article.setId(10L);
        article.setTitle("Titre initial");
        article.setContent("Contenu initial");
        article.setAuthor("auteur");
        article.setDate(LocalDateTime.now());
        article.setUser(author);
        article.setTheme(java);
    }

    @Test
    void lAuteurPeutModifierSonArticle() {
        when(articleRepository.findById(10L)).thenReturn(Optional.of(article));
        when(userService.getAuthenticatedUser()).thenReturn(author);
        when(articleRepository.save(any(Article.class))).thenAnswer(inv -> inv.getArgument(0));

        Article updated = articleService.updateArticle(10L, new ArticleRequest("Nouveau titre", "Nouveau contenu", null));

        assertThat(updated.getTitle()).isEqualTo("Nouveau titre");
        assertThat(updated.getContent()).isEqualTo("Nouveau contenu");
        assertThat(updated.getTheme().getName()).isEqualTo("Java"); // thème absent de la requête : inchangé
    }

    @Test
    void unAutreUtilisateurNePeutPasModifier() {
        when(articleRepository.findById(10L)).thenReturn(Optional.of(article));
        when(userService.getAuthenticatedUser()).thenReturn(otherUser);

        assertThatThrownBy(() -> articleService.updateArticle(10L, new ArticleRequest("Piraté", null, null)))
                .isInstanceOf(ForbiddenException.class);
        verify(articleRepository, never()).save(any());
        assertThat(article.getTitle()).isEqualTo("Titre initial");
    }

    @Test
    void lAuteurPeutSupprimerSonArticleEtSesCommentaires() {
        when(articleRepository.findById(10L)).thenReturn(Optional.of(article));
        when(userService.getAuthenticatedUser()).thenReturn(author);

        articleService.deleteArticle(10L);

        verify(commentRepository).deleteByArticleId(10L);
        verify(articleRepository).delete(article);
    }

    @Test
    void unAutreUtilisateurNePeutPasSupprimer() {
        when(articleRepository.findById(10L)).thenReturn(Optional.of(article));
        when(userService.getAuthenticatedUser()).thenReturn(otherUser);

        assertThatThrownBy(() -> articleService.deleteArticle(10L)).isInstanceOf(ForbiddenException.class);
        verify(commentRepository, never()).deleteByArticleId(any());
        verify(articleRepository, never()).delete(any());
    }

    @Test
    void articleInexistantRenvoie404() {
        when(articleRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> articleService.deleteArticle(99L)).isInstanceOf(NotFoundException.class);
    }
}
