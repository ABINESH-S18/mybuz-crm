import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { API_CONFIG } from '../config/api.config';
import { Article, Category } from '../models/knowledge-base.model';

@Injectable({
  providedIn: 'root'
})
export class KnowledgeBaseService {
  private readonly apiUrl = API_CONFIG.baseUrl;

  constructor(private http: HttpClient) {}

  // Articles
  getAllArticles(): Observable<Article[]> {
    return this.http.get<Article[]>(`${this.apiUrl}${API_CONFIG.endpoints.knowledgeBase.articles}`);
  }

  getPublishedArticles(): Observable<Article[]> {
    return this.http.get<Article[]>(`${this.apiUrl}${API_CONFIG.endpoints.knowledgeBase.articles}/published`);
  }

  getArticlesByCategory(categoryId: string): Observable<Article[]> {
    return this.http.get<Article[]>(
      `${this.apiUrl}${API_CONFIG.endpoints.knowledgeBase.articles}/category/${categoryId}`
    );
  }

  getArticlesByAuthor(authorId: string): Observable<Article[]> {
    return this.http.get<Article[]>(
      `${this.apiUrl}${API_CONFIG.endpoints.knowledgeBase.articles}/author/${authorId}`
    );
  }

  searchArticles(query: string): Observable<Article[]> {
    const params = new HttpParams().set('query', query);
    return this.http.get<Article[]>(
      `${this.apiUrl}${API_CONFIG.endpoints.knowledgeBase.articles}/search`,
      { params }
    );
  }

  getArticleById(id: string): Observable<Article> {
    return this.http.get<Article>(
      `${this.apiUrl}${API_CONFIG.endpoints.knowledgeBase.articles}/${id}`
    );
  }

  getArticleBySlug(slug: string): Observable<Article> {
    return this.http.get<Article>(
      `${this.apiUrl}${API_CONFIG.endpoints.knowledgeBase.articles}/slug/${slug}`
    );
  }

  createArticle(article: Article): Observable<Article> {
    return this.http.post<Article>(
      `${this.apiUrl}${API_CONFIG.endpoints.knowledgeBase.articles}`,
      article
    );
  }

  updateArticle(id: string, article: Partial<Article>): Observable<Article> {
    return this.http.put<Article>(
      `${this.apiUrl}${API_CONFIG.endpoints.knowledgeBase.articles}/${id}`,
      article
    );
  }

  deleteArticle(id: string): Observable<void> {
    return this.http.delete<void>(
      `${this.apiUrl}${API_CONFIG.endpoints.knowledgeBase.articles}/${id}`
    );
  }

  incrementViewCount(id: string): Observable<void> {
    return this.http.post<void>(
      `${this.apiUrl}${API_CONFIG.endpoints.knowledgeBase.articles}/${id}/view`,
      {}
    );
  }

  markHelpful(id: string, helpful: boolean): Observable<void> {
    const params = new HttpParams().set('helpful', helpful.toString());
    return this.http.post<void>(
      `${this.apiUrl}${API_CONFIG.endpoints.knowledgeBase.articles}/${id}/helpful`,
      {},
      { params }
    );
  }

  // Categories
  getAllCategories(): Observable<Category[]> {
    return this.http.get<Category[]>(`${this.apiUrl}${API_CONFIG.endpoints.knowledgeBase.categories}`);
  }

  getActiveCategories(): Observable<Category[]> {
    return this.http.get<Category[]>(`${this.apiUrl}${API_CONFIG.endpoints.knowledgeBase.categories}/active`);
  }

  getRootCategories(): Observable<Category[]> {
    return this.http.get<Category[]>(`${this.apiUrl}${API_CONFIG.endpoints.knowledgeBase.categories}/root`);
  }

  getCategoriesByParent(parentId: string): Observable<Category[]> {
    return this.http.get<Category[]>(
      `${this.apiUrl}${API_CONFIG.endpoints.knowledgeBase.categories}/parent/${parentId}`
    );
  }

  getCategoryById(id: string): Observable<Category> {
    return this.http.get<Category>(
      `${this.apiUrl}${API_CONFIG.endpoints.knowledgeBase.categories}/${id}`
    );
  }

  getCategoryBySlug(slug: string): Observable<Category> {
    return this.http.get<Category>(
      `${this.apiUrl}${API_CONFIG.endpoints.knowledgeBase.categories}/slug/${slug}`
    );
  }

  createCategory(category: Category): Observable<Category> {
    return this.http.post<Category>(
      `${this.apiUrl}${API_CONFIG.endpoints.knowledgeBase.categories}`,
      category
    );
  }

  updateCategory(id: string, category: Partial<Category>): Observable<Category> {
    return this.http.put<Category>(
      `${this.apiUrl}${API_CONFIG.endpoints.knowledgeBase.categories}/${id}`,
      category
    );
  }

  deleteCategory(id: string): Observable<void> {
    return this.http.delete<void>(
      `${this.apiUrl}${API_CONFIG.endpoints.knowledgeBase.categories}/${id}`
    );
  }
}


