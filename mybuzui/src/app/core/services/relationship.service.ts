import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { API_CONFIG } from '../config/api.config';
import { Relationship } from '../models/relationship.model';

@Injectable({
  providedIn: 'root'
})
export class RelationshipService {
  private readonly apiUrl = API_CONFIG.baseUrl;

  constructor(private http: HttpClient) {}

  getRelationshipsByEntity(entityType: string, entityId: string): Observable<Relationship[]> {
    return this.http.get<Relationship[]>(
      `${this.apiUrl}${API_CONFIG.endpoints.relationships.entity}/${entityType}/${entityId}`
    );
  }

  getOutgoingRelationships(entityType: string, entityId: string): Observable<Relationship[]> {
    return this.http.get<Relationship[]>(
      `${this.apiUrl}${API_CONFIG.endpoints.relationships.entity}/${entityType}/${entityId}/outgoing`
    );
  }

  getIncomingRelationships(entityType: string, entityId: string): Observable<Relationship[]> {
    return this.http.get<Relationship[]>(
      `${this.apiUrl}${API_CONFIG.endpoints.relationships.entity}/${entityType}/${entityId}/incoming`
    );
  }

  getRelationshipsByType(entityType: string, entityId: string, relationshipType: string): Observable<Relationship[]> {
    return this.http.get<Relationship[]>(
      `${this.apiUrl}${API_CONFIG.endpoints.relationships.entity}/${entityType}/${entityId}/type/${relationshipType}`
    );
  }

  getRelationshipCount(entityType: string, entityId: string): Observable<number> {
    return this.http.get<number>(
      `${this.apiUrl}${API_CONFIG.endpoints.relationships.entity}/${entityType}/${entityId}/count`
    );
  }

  createRelationship(relationship: Relationship): Observable<Relationship> {
    return this.http.post<Relationship>(
      `${this.apiUrl}${API_CONFIG.endpoints.relationships.base}`,
      relationship
    );
  }

  updateRelationship(id: string, relationship: Partial<Relationship>): Observable<Relationship> {
    return this.http.put<Relationship>(
      `${this.apiUrl}${API_CONFIG.endpoints.relationships.base}/${id}`,
      relationship
    );
  }

  deleteRelationship(id: string): Observable<void> {
    return this.http.delete<void>(
      `${this.apiUrl}${API_CONFIG.endpoints.relationships.base}/${id}`
    );
  }
}


