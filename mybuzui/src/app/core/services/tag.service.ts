import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { API_CONFIG } from '../config/api.config';
import { Tag, Category } from '../models/tag.model';

@Injectable({
  providedIn: 'root'
})
export class TagService {
  private readonly apiUrl = API_CONFIG.baseUrl;

  constructor(private http: HttpClient) {}

  // Tag Methods
  getAllTags(): Observable<Tag[]> {
    return this.http.get<Tag[]>(`${this.apiUrl}${API_CONFIG.endpoints.tags.base}`);
  }

  getTagsByEntityType(entityType: string): Observable<Tag[]> {
    return this.http.get<Tag[]>(`${this.apiUrl}${API_CONFIG.endpoints.tags.entity}/${entityType}`);
  }

  getTagsForEntity(entityType: string, entityId: string): Observable<Tag[]> {
    return this.http.get<Tag[]>(`${this.apiUrl}${API_CONFIG.endpoints.tags.entity}/${entityType}/${entityId}`);
  }

  getTagById(id: string): Observable<Tag> {
    return this.http.get<Tag>(`${this.apiUrl}${API_CONFIG.endpoints.tags.base}/${id}`);
  }

  createTag(tag: Tag): Observable<Tag> {
    return this.http.post<Tag>(`${this.apiUrl}${API_CONFIG.endpoints.tags.base}`, tag);
  }

  updateTag(id: string, tag: Partial<Tag>): Observable<Tag> {
    return this.http.put<Tag>(`${this.apiUrl}${API_CONFIG.endpoints.tags.base}/${id}`, tag);
  }

  deleteTag(id: string): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}${API_CONFIG.endpoints.tags.base}/${id}`);
  }

  assignTagsToEntity(entityType: string, entityId: string, tagIds: string[]): Observable<void> {
    return this.http.post<void>(
      `${this.apiUrl}${API_CONFIG.endpoints.tags.entity}/${entityType}/${entityId}`,
      tagIds
    );
  }

  removeTagsFromEntity(entityType: string, entityId: string, tagIds?: string[]): Observable<void> {
    return this.http.delete<void>(
      `${this.apiUrl}${API_CONFIG.endpoints.tags.entity}/${entityType}/${entityId}`,
      { body: tagIds }
    );
  }

  // Category Methods
  getAllCategories(): Observable<Category[]> {
    return this.http.get<Category[]>(`${this.apiUrl}${API_CONFIG.endpoints.categories.base}`);
  }

  getCategoriesByEntityType(entityType: string): Observable<Category[]> {
    return this.http.get<Category[]>(`${this.apiUrl}${API_CONFIG.endpoints.categories.entity}/${entityType}`);
  }

  getCategoryTree(entityType: string): Observable<Category[]> {
    return this.http.get<Category[]>(`${this.apiUrl}${API_CONFIG.endpoints.categories.tree}/${entityType}`);
  }

  getCategoriesForEntity(entityType: string, entityId: string): Observable<Category[]> {
    return this.http.get<Category[]>(`${this.apiUrl}${API_CONFIG.endpoints.categories.entity}/${entityType}/${entityId}`);
  }

  getCategoryById(id: string): Observable<Category> {
    return this.http.get<Category>(`${this.apiUrl}${API_CONFIG.endpoints.categories.base}/${id}`);
  }

  createCategory(category: Category): Observable<Category> {
    return this.http.post<Category>(`${this.apiUrl}${API_CONFIG.endpoints.categories.base}`, category);
  }

  updateCategory(id: string, category: Partial<Category>): Observable<Category> {
    return this.http.put<Category>(`${this.apiUrl}${API_CONFIG.endpoints.categories.base}/${id}`, category);
  }

  deleteCategory(id: string): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}${API_CONFIG.endpoints.categories.base}/${id}`);
  }

  assignCategoryToEntity(entityType: string, entityId: string, categoryId: string): Observable<void> {
    return this.http.post<void>(
      `${this.apiUrl}${API_CONFIG.endpoints.categories.entity}/${entityType}/${entityId}/${categoryId}`,
      {}
    );
  }

  removeCategoryFromEntity(entityType: string, entityId: string): Observable<void> {
    return this.http.delete<void>(
      `${this.apiUrl}${API_CONFIG.endpoints.categories.entity}/${entityType}/${entityId}`
    );
  }
}


