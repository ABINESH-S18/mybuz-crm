import { Component, OnInit } from '@angular/core';
import { CommonModule, DatePipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { KnowledgeBaseService } from '../../../core/services/knowledge-base.service';
import { Article, Category, ArticleStatus } from '../../../core/models/knowledge-base.model';
import { MessageService } from 'primeng/api';
import { Router } from '@angular/router';
import { ButtonModule } from 'primeng/button';
import { InputTextModule } from 'primeng/inputtext';
import { SelectModule } from 'primeng/select';
import { CheckboxModule } from 'primeng/checkbox';
import { TagModule } from 'primeng/tag';
import { TooltipModule } from 'primeng/tooltip';
import { ToastModule } from 'primeng/toast';

type TagSeverity = 'success' | 'info' | 'warn' | 'danger' | 'secondary' | 'contrast';

@Component({
  selector: 'app-article-list',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    ButtonModule,
    InputTextModule,
    SelectModule,
    CheckboxModule,
    TagModule,
    TooltipModule,
    ToastModule,
    DatePipe
  ],
  templateUrl: './article-list.component.html',
  styleUrls: ['./article-list.component.scss'],
  providers: [MessageService, DatePipe]
})
export class ArticleListComponent implements OnInit {
  articles: Article[] = [];
  categories: Category[] = [];
  loading = false;
  userId: string = '';
  selectedCategoryId?: string;
  searchQuery: string = '';
  showPublishedOnly = true;

  constructor(
    private knowledgeBaseService: KnowledgeBaseService,
    private messageService: MessageService,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.userId = localStorage.getItem('userId') || '';
    this.loadCategories();
    this.loadArticles();
  }

  loadCategories(): void {
    this.knowledgeBaseService.getActiveCategories().subscribe({
      next: (categories) => {
        this.categories = categories;
      },
      error: (err) => {
        console.error('Failed to load categories', err);
      }
    });
  }

  loadArticles(): void {
    this.loading = true;
    const observable = this.selectedCategoryId
      ? this.knowledgeBaseService.getArticlesByCategory(this.selectedCategoryId)
      : (this.showPublishedOnly
          ? this.knowledgeBaseService.getPublishedArticles()
          : this.knowledgeBaseService.getAllArticles());
    
    observable.subscribe({
      next: (articles) => {
        this.articles = articles;
        this.loading = false;
      },
      error: (err) => {
        this.messageService.add({
          severity: 'error',
          summary: 'Error',
          detail: 'Failed to load articles'
        });
        this.loading = false;
      }
    });
  }

  onCategoryChange(): void {
    this.loadArticles();
  }

  onSearch(): void {
    if (this.searchQuery.trim().length >= 2) {
      this.loading = true;
      this.knowledgeBaseService.searchArticles(this.searchQuery).subscribe({
        next: (articles) => {
          this.articles = articles;
          this.loading = false;
        },
        error: (err) => {
          this.messageService.add({
            severity: 'error',
            summary: 'Error',
            detail: 'Search failed'
          });
          this.loading = false;
        }
      });
    } else if (this.searchQuery.trim().length === 0) {
      this.loadArticles();
    }
  }

  createArticle(): void {
    this.router.navigate(['/knowledge-base/articles/new']);
  }

  viewArticle(article: Article): void {
    this.router.navigate(['/knowledge-base/articles', article.id]);
  }

  editArticle(article: Article): void {
    this.router.navigate(['/knowledge-base/articles', article.id, 'edit']);
  }

  deleteArticle(article: Article): void {
    if (confirm(`Delete article "${article.title}"?`)) {
      this.knowledgeBaseService.deleteArticle(article.id!).subscribe({
        next: () => {
          this.messageService.add({
            severity: 'success',
            summary: 'Success',
            detail: 'Article deleted'
          });
          this.loadArticles();
        },
        error: (err) => {
          this.messageService.add({
            severity: 'error',
            summary: 'Error',
            detail: 'Failed to delete article'
          });
        }
      });
    }
  }

  getStatusSeverity(status?: ArticleStatus): TagSeverity {
    switch (status) {
      case ArticleStatus.PUBLISHED:
        return 'success';
      case ArticleStatus.DRAFT:
        return 'warn';
      case ArticleStatus.ARCHIVED:
        return 'secondary';
      default:
        return 'secondary';
    }
  }
}


