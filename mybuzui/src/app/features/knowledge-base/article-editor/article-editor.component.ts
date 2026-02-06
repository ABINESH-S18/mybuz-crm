import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { KnowledgeBaseService } from '../../../core/services/knowledge-base.service';
import { Article, Category, ArticleStatus } from '../../../core/models/knowledge-base.model';
import { MessageService } from 'primeng/api';
import { InputTextModule } from 'primeng/inputtext';
import { TextareaModule } from 'primeng/textarea';
import { SelectModule } from 'primeng/select';
import { ButtonModule } from 'primeng/button';
import { ToggleSwitchModule } from 'primeng/toggleswitch';
import { ToastModule } from 'primeng/toast';

@Component({
  selector: 'app-article-editor',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    InputTextModule,
    TextareaModule,
    SelectModule,
    ButtonModule,
    ToggleSwitchModule,
    ToastModule
  ],
  templateUrl: './article-editor.component.html',
  styleUrls: ['./article-editor.component.scss'],
  providers: [MessageService]
})
export class ArticleEditorComponent implements OnInit {
  article: Article = {
    title: '',
    content: '',
    status: ArticleStatus.DRAFT,
    isPublished: false
  };
  
  categories: Category[] = [];
  loading = false;
  saving = false;
  articleId?: string;
  userId: string = '';
  statuses = Object.values(ArticleStatus);
  isViewMode = false;


  onTagsInput(event: Event): void {
    const value = (event.target as HTMLInputElement)?.value || '';
    this.article.tags = value.split(',').map(t => t.trim()).filter(t => t);
  }

  constructor(
    private knowledgeBaseService: KnowledgeBaseService,
    private route: ActivatedRoute,
    private router: Router,
    private messageService: MessageService
  ) {}

 ngOnInit(): void {
  this.userId = localStorage.getItem('userId') || '';
  this.article.authorId = this.userId;

  this.loadCategories();

  const url = this.route.snapshot.url.map(u => u.path).join('/');
  this.isViewMode = !url.endsWith('edit') && !!this.route.snapshot.paramMap.get('id');

  this.route.params.subscribe(params => {
    this.articleId = params['id'];
    if (this.articleId) {
      this.loadArticle();
    }
  });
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

  loadArticle(): void {
    if (!this.articleId) return;
    
    this.loading = true;
    this.knowledgeBaseService.getArticleById(this.articleId).subscribe({
      next: (article) => {
        this.article = article;
        this.loading = false;
      },
      error: (err) => {
        this.messageService.add({
          severity: 'error',
          summary: 'Error',
          detail: 'Failed to load article'
        });
        this.loading = false;
      }
    });
  }

  saveArticle(): void {
    if (!this.article.title || !this.article.content) {
      this.messageService.add({
        severity: 'warn',
        summary: 'Validation',
        detail: 'Title and content are required'
      });
      return;
    }
    
    this.saving = true;
    
    const observable = this.articleId
      ? this.knowledgeBaseService.updateArticle(this.articleId, this.article)
      : this.knowledgeBaseService.createArticle(this.article);
    
    observable.subscribe({
      next: (saved) => {
        this.messageService.add({
          severity: 'success',
          summary: 'Success',
          detail: 'Article saved successfully'
        });
        this.articleId = saved.id;
        this.article = saved;
        this.saving = false;
        if (!this.articleId) {
          this.router.navigate(['/knowledge-base/articles', saved.id, 'edit']);
        }
      },
      error: (err) => {
        this.messageService.add({
          severity: 'error',
          summary: 'Error',
          detail: 'Failed to save article'
        });
        this.saving = false;
      }
    });
  }

  cancel(): void {
    this.router.navigate(['/knowledge-base/articles']);
  }

  publish(): void {
    this.article.isPublished = true;
    this.article.status = ArticleStatus.PUBLISHED;
    this.saveArticle();
  }
}


