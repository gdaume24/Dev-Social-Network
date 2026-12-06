package com.network.services;

import org.springframework.transaction.annotation.Transactional;
import com.network.exceptions.ForbiddenException;
import com.network.exceptions.NotFoundException;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

import org.springframework.stereotype.Service;

import com.network.models.Article;
import com.network.models.Comment;
import com.network.models.Theme;
import com.network.models.User;
import com.network.payload.request.ArticleRequest;
import com.network.payload.request.CommentRequest;
import com.network.repository.ArticleRepository;
import com.network.repository.CommentRepository;
import com.network.repository.ThemeRepository;

@Service
public class ArticleService {
    
    private ArticleRepository articleRepository;
    private CommentRepository commentRepository;
    private ThemeRepository themeRepository;
    private UserService userService;

    public ArticleService(ArticleRepository articleRepository, CommentRepository commentRepository, ThemeRepository themeRepository, UserService userService) {
        this.articleRepository = articleRepository;
        this.userService = userService;
        this.commentRepository = commentRepository;
        this.themeRepository = themeRepository;
    }    

    /**
     * Récupère les articles des thèmes auxquels l'utilisateur authentifié est abonné.
     *
     * @return Une liste d'articles triée du plus récent au plus ancien.
     */
    public List<Article> getSubscribedArticles() {
        
        User user = userService.getAuthenticatedUser();

        // Récupère la liste des articles des thèmes auxquels l'utilisateur est abonné
        List<Theme> subscribedThemes = user.getThemes();
        List<Article> filtredArticleList = articleRepository.findByThemeIn(subscribedThemes);

        // Trie les articles du plus récent au plus ancien
        filtredArticleList.sort(Comparator.comparing(Article::getDate).reversed());

        return filtredArticleList;
    }


    public Article createArticle(ArticleRequest articleRequest) {
        Article article = new Article();
        article.setTitle(articleRequest.getTitle());

        // Ajoute le nom de l'auteur
        User user = userService.getAuthenticatedUser();
        article.setUser(user);
        article.setAuthor(user.getUserName());

        article.setContent(articleRequest.getContent());
        article.setDate(LocalDateTime.now());
        article.setTheme(themeRepository.findByName(articleRequest.getTheme()));
        Article savedArticle = articleRepository.save(article);
        
        return savedArticle;
    }

    public Article getArticleById(Long id) {
        return articleRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Article introuvable : " + id));
    }   

    public Comment addCommentToArticle(Long articleId, CommentRequest commentRequest) {
        
        Article article = articleRepository.findById(articleId).orElseThrow();
        User user = userService.getAuthenticatedUser();

        Comment comment = new Comment();
        comment.setContent(commentRequest.getComment());
        comment.setArticle(article);
        comment.setUser(user);
        comment.setAuthor(user.getUserName());
        comment.setDate(LocalDateTime.now());

        return commentRepository.save(comment);
    }

    public List<Comment> getCommentsByArticleId(Long articleId) {
        return commentRepository.findByArticleId(articleId);
    }

    /**
     * Modifie un article. Seul son auteur en a le droit.
     * Les champs absents (null ou vides) de la requête ne sont pas modifiés.
     */
    @Transactional
    public Article updateArticle(Long articleId, ArticleRequest request) {
        Article article = getOwnedArticle(articleId);
        if (request.getTitle() != null && !request.getTitle().isBlank()) {
            article.setTitle(request.getTitle());
        }
        if (request.getContent() != null && !request.getContent().isBlank()) {
            article.setContent(request.getContent());
        }
        if (request.getTheme() != null && !request.getTheme().isBlank()) {
            Theme theme = themeRepository.findByName(request.getTheme());
            if (theme == null) {
                throw new NotFoundException("Thème introuvable : " + request.getTheme());
            }
            article.setTheme(theme);
        }
        return articleRepository.save(article);
    }

    /**
     * Supprime un article et ses commentaires. Seul son auteur en a le droit.
     */
    @Transactional
    public void deleteArticle(Long articleId) {
        Article article = getOwnedArticle(articleId);
        // Les commentaires pointent vers l'article (clé étrangère) : on les supprime d'abord.
        commentRepository.deleteByArticleId(article.getId());
        articleRepository.delete(article);
    }

    /**
     * Contrôle d'autorisation : renvoie l'article s'il existe ET appartient à l'utilisateur connecté.
     * 404 si l'article n'existe pas, 403 si quelqu'un d'autre en est l'auteur.
     */
    private Article getOwnedArticle(Long articleId) {
        Article article = articleRepository.findById(articleId)
                .orElseThrow(() -> new NotFoundException("Article introuvable : " + articleId));
        User currentUser = userService.getAuthenticatedUser();
        if (article.getUser() == null || !article.getUser().getId().equals(currentUser.getId())) {
            throw new ForbiddenException("Seul l'auteur peut modifier ou supprimer cet article");
        }
        return article;
    }
}
