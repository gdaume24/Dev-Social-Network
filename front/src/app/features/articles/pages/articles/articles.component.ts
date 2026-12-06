import { Component, HostListener, inject } from '@angular/core';
import { MatIconModule } from '@angular/material/icon';
import { BanneerConnectedComponent } from '../../../../shared/banneer-connected/banneer-connected.component';
import { Router } from '@angular/router';
import { ArticleService } from '../../service/article.service';
import { Article } from '../../interface/article.interface';
import { NgFor, CommonModule, NgIf } from '@angular/common';

@Component({
  selector: 'app-articles',
  imports: [BanneerConnectedComponent, NgFor, CommonModule, NgIf, MatIconModule],
  templateUrl: './articles.component.html',
  styleUrl: './articles.component.css',
})
export class ArticlesComponent {
  articleService = inject(ArticleService);
  articles: Article[] = [];

  isDropdownOpen = false; // État du menu déroulant

  sortChoices = [
    { key: 'date', label: 'Date' },
    { key: 'author', label: 'Auteur' },
    { key: 'titre', label: 'Titre' },
  ];
  currentSort: string = 'date';
  sortAscending = false; // Par défaut : les plus récents d'abord

  /** Thèmes cochés dans le filtre (vide = tous les thèmes). */
  selectedThemes = new Set<string>();

  get sortLabel(): string {
    return this.sortChoices.find((o) => o.key === this.currentSort)?.label ?? 'Date';
  }

  /** Thèmes présents dans le fil, triés par ordre alphabétique. */
  get availableThemes(): string[] {
    return [...new Set(this.articles.map((a) => a.theme).filter(Boolean))].sort((a, b) => a.localeCompare(b));
  }

  get filteredArticles(): Article[] {
    if (this.selectedThemes.size === 0) return this.articles;
    return this.articles.filter((a) => this.selectedThemes.has(a.theme));
  }

  toggleTheme(theme: string) {
    if (this.selectedThemes.has(theme)) this.selectedThemes.delete(theme);
    else this.selectedThemes.add(theme);
  }

  clearThemes() {
    this.selectedThemes.clear();
  }

  /** Ferme le menu de tri quand on clique ailleurs dans la page. */
  @HostListener('document:click')
  closeDropdown() {
    this.isDropdownOpen = false;
  }
  subscription: any;

  constructor(private router: Router) {}

  ngOnInit() {
    this.subscription = this.articleService.all().subscribe((articles) => {
      this.articles = articles.map((article: Article) => ({
        ...article,
        date: new Date(article.date), // Convertit la chaîne en objet Date
      }));
      this.sortArticles();
    });
  }

  goToCreateArticle() {
    this.router.navigate(['/new-article']);
  }

  toggleDropdown(event?: Event) {
    event?.stopPropagation(); // évite que le clic ferme aussitôt le menu (écouteur sur le document)
    this.isDropdownOpen = !this.isDropdownOpen;
  }
  sortBy(sortKey: string, event?: Event) {
    event?.stopPropagation();
    if (this.currentSort === sortKey) {
      // Même critère : on inverse l'ordre
      this.sortAscending = !this.sortAscending;
    } else {
      // Nouveau critère : dates récentes d'abord, sinon ordre alphabétique
      this.currentSort = sortKey;
      this.sortAscending = sortKey !== 'date';
    }
    this.sortArticles();
    this.isDropdownOpen = false; // Ferme le dropdown après sélection
  }

  sortArticles() {
    if (!this.currentSort) return;

    this.articles.sort((a, b) => {
      let comparison = 0;

      if (this.currentSort === 'date') {
        comparison = a.date.getTime() - b.date.getTime();
      } else if (this.currentSort === 'titre') {
        comparison = a.title.localeCompare(b.title);
      } else if (this.currentSort === 'author') {
        comparison = a.author.localeCompare(b.author); // Tri alphabétique par auteur
      }

      // Inverser l'ordre si nécessaire
      return this.sortAscending ? comparison : -comparison;
    });
  }
  goToArticleDetail(articleId: number) {
    this.router.navigate(['/article', articleId]);
  }
  ngOnDestroy() {
    this.subscription.unsubscribe();
  }
}
