import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { API_CONFIG } from '../config/api.config';
import { Contact, ContactCreateRequest } from '../models/contact.model';

@Injectable({
  providedIn: 'root'
})
export class ContactService {
  private readonly apiUrl = API_CONFIG.baseUrl;

  constructor(private http: HttpClient) {}

  getAllContacts(search?: string, leadSource?: string): Observable<Contact[]> {
    let params = new HttpParams();
    if (search) {
      params = params.set('search', search);
    }
    if (leadSource) {
      params = params.set('leadSource', leadSource);
    }
    return this.http.get<Contact[]>(`${this.apiUrl}${API_CONFIG.endpoints.contacts.list}`, { params });
  }

  getContactById(id: string): Observable<Contact> {
    return this.http.get<Contact>(`${this.apiUrl}${API_CONFIG.endpoints.contacts.get}/${id}`);
  }

  getContactsByAccount(accountId: string): Observable<Contact[]> {
    return this.http.get<Contact[]>(`${this.apiUrl}${API_CONFIG.endpoints.contacts.byAccount}/${accountId}`);
  }

  createContact(contact: ContactCreateRequest): Observable<Contact> {
    return this.http.post<Contact>(`${this.apiUrl}${API_CONFIG.endpoints.contacts.create}`, contact);
  }

  updateContact(id: string, contact: Partial<Contact>): Observable<Contact> {
    return this.http.put<Contact>(`${this.apiUrl}${API_CONFIG.endpoints.contacts.update}/${id}`, contact);
  }

  deleteContact(id: string): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}${API_CONFIG.endpoints.contacts.delete}/${id}`);
  }
}


