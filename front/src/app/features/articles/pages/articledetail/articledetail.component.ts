import { Component } from '@angular/core';
import { Article } from '../../interface/article.interface';
import { ArticleService } from '../../service/article.service';
import { ActivatedRoute, Router } from '@angular/router';
import { BanneerConnectedComponent } from '../../../../shared/banneer-connected/banneer-connected.component';
import { CommonModule } from '@angular/common';
import { MatIconModule } from '@angular/material/icon';
import {
  FormBuilder,
  FormControl,
  FormGroup,
  FormsModule,
  ReactiveFormsModule,
  Validators,
} from '@angular/forms';
import { CommentRequest } from '../../interface/commentRequest.interface';
import { CommentsReponse } from '../../interface/commentsReponse.interface';
import { AuthService } from '../../../auth/services/auth.service';

@Component({
  selector: 'app-articledetail',
  imports: [
    BanneerConnectedComponent,
    CommonModule,
    MatIconModule,
    FormsModule,
    ReactiveFormsModule,
  ],
  templateUrl: './articledetail.component.html',
  styleUrl: './articledetail.component.css',
})
export class ArticledetailComponent {
  article?: Article;
  articleSubscription: any;
  commentsSubscription: any;
  comments: CommentsReponse[] = [];
  formGroup = new FormGroup({
    comment: new FormControl('', [Validators.required]),
  });

  /** Identifiant de l'utilisateur connecté, pour savoir s'il est l'auteur. */
  currentUserId?: number;
  editing = false;
  confirmingDelete = false;
  errorMessage = '';
  editForm = new FormGroup({
    title: new FormControl('', [Validators.required]),
    content: new FormControl('', [Validators.required]),
  });

  /** Affichage seulement : le vrai contrôle est fait par le serveur (403 sinon). */
  get isAuthor(): boolean {
    return !!this.article?.authorId && this.article.authorId === this.currentUserId;
  }

  startEdit() {
    this.editForm.setValue({ title: this.article?.title ?? '', content: this.article?.content ?? '' });
    this.errorMessage = '';
    this.editing = true;
  }

  saveEdit() {
    if (!this.article || this.editForm.invalid) return;
    const { title, content } = this.editForm.value;
    this.articleService.updateArticle(this.article.id, { title: title ?? '', content: content ?? '' }).subscribe({
      next: (updated) => {
        this.article = updated;
        this.editing = false;
      },
      error: () => (this.errorMessage = "La modification n'a pas pu être enregistrée."),
    });
  }

  deleteArticle() {
    if (!this.article) return;
    this.articleService.deleteArticle(this.article.id).subscribe({
      next: () => this.router.navigate(['/articles']),
      error: () => {
        this.confirmingDelete = false;
        this.errorMessage = "La suppression n'a pas pu aboutir.";
      },
    });
  }

  constructor(
    private route: ActivatedRoute,
    private articleService: ArticleService,
    private router: Router,
    private authService: AuthService
  ) {}

  ngOnInit() {
    this.authService.me().subscribe((user) => (this.currentUserId = user.id));
    const articleId = this.route.snapshot.params['id'];
    this.articleSubscription = this.articleService
      .getArticleById(articleId)
      .subscribe((article) => {
        this.article = article;
      });
    this.commentsSubscription = this.articleService
      .getComments(articleId)
      .subscribe((comments) => {
        this.comments = comments;
      });
  }
  navigateBack(): void {
    this.router.navigate(['/articles']);
  }
  postComment() {
    const comment = this.formGroup.value.comment || ''; // Extract comment as string
    this.articleService
      .postComment(this.article?.id?.toString() || '', comment)
      .subscribe({
        next: (response) => {
          // Réinitialiser le champ de texte
          this.formGroup.reset();

          // Ajouter dynamiquement le commentaire à la liste
          this.refreshComments();
        },
      });
  }
  refreshComments() {
    const articleId = this.article?.id?.toString() || '';
    this.commentsSubscription = this.articleService
      .getComments(articleId)
      .subscribe((comments) => {
        this.comments = comments;
      });
  }
  ngOnDestroy() {
    if (this.articleSubscription) {
      this.articleSubscription.unsubscribe();
    }
    if (this.commentsSubscription) {
      this.commentsSubscription.unsubscribe();
    }
  }
}
