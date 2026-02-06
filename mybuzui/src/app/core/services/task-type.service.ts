import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { API_CONFIG } from '../config/api.config';
import { TaskType } from '../models/task-type.model';

@Injectable({
  providedIn: 'root'
})
export class TaskTypeService {
  private readonly apiUrl = API_CONFIG.baseUrl;

  constructor(private http: HttpClient) {}

  /**
   * Get all active task types for dropdown
   */
  getActiveTaskTypes(): Observable<TaskType[]> {
    return this.http.get<TaskType[]>(`${this.apiUrl}/task-types?active=true`);
  }

  /**
   * Get all task types (including inactive)
   */
  getAllTaskTypes(): Observable<TaskType[]> {
    return this.http.get<TaskType[]>(`${this.apiUrl}/task-types`);
  }

  /**
   * Get task type by ID
   */
  getTaskTypeById(id: string): Observable<TaskType> {
    return this.http.get<TaskType>(`${this.apiUrl}/task-types/${id}`);
  }

  /**
   * Get task type by code
   */
  getTaskTypeByCode(code: string): Observable<TaskType> {
    return this.http.get<TaskType>(`${this.apiUrl}/task-types/code/${code}`);
  }

  /**
   * Create new task type
   */
  createTaskType(taskType: TaskType): Observable<TaskType> {
    return this.http.post<TaskType>(`${this.apiUrl}/task-types`, taskType);
  }

  /**
   * Update existing task type
   */
  updateTaskType(id: string, taskType: TaskType): Observable<TaskType> {
    return this.http.put<TaskType>(`${this.apiUrl}/task-types/${id}`, taskType);
  }

  /**
   * Delete (deactivate) task type
   */
  deleteTaskType(id: string): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/task-types/${id}`);
  }
}
