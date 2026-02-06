import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { API_CONFIG } from '../config/api.config';
import { Workflow, WorkflowCreateRequest } from '../models/workflow.model';

@Injectable({
  providedIn: 'root'
})
export class WorkflowService {
  private readonly apiUrl = API_CONFIG.baseUrl;

  constructor(private http: HttpClient) {}

  getAllWorkflows(search?: string, entityType?: string, triggerType?: string, activeOnly?: boolean): Observable<Workflow[]> {
    let params = new HttpParams();
    if (search) {
      params = params.set('search', search);
    }
    if (entityType) {
      params = params.set('entityType', entityType);
    }
    if (triggerType) {
      params = params.set('triggerType', triggerType);
    }
    if (activeOnly) {
      params = params.set('activeOnly', 'true');
    }
    return this.http.get<Workflow[]>(`${this.apiUrl}${API_CONFIG.endpoints.workflows.list}`, { params });
  }

  getWorkflowById(id: string): Observable<Workflow> {
    return this.http.get<Workflow>(`${this.apiUrl}${API_CONFIG.endpoints.workflows.get}/${id}`);
  }

  createWorkflow(workflow: WorkflowCreateRequest): Observable<Workflow> {
    return this.http.post<Workflow>(`${this.apiUrl}${API_CONFIG.endpoints.workflows.create}`, workflow);
  }

  updateWorkflow(id: string, workflow: Partial<Workflow>): Observable<Workflow> {
    return this.http.put<Workflow>(`${this.apiUrl}${API_CONFIG.endpoints.workflows.update}/${id}`, workflow);
  }

  deleteWorkflow(id: string): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}${API_CONFIG.endpoints.workflows.delete}/${id}`);
  }

  executeWorkflow(entityType: string, triggerType: string, entityId: string, entityData?: any): Observable<void> {
    let params = new HttpParams()
      .set('entityType', entityType)
      .set('triggerType', triggerType)
      .set('entityId', entityId);
    return this.http.post<void>(`${this.apiUrl}${API_CONFIG.endpoints.workflows.execute}`, entityData || {}, { params });
  }
}


