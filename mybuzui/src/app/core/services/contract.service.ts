import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { API_CONFIG } from '../config/api.config';
import { Contract, ContractRenewalRequest } from '../models/contract.model';

@Injectable({
  providedIn: 'root'
})
export class ContractService {
  private readonly apiUrl = API_CONFIG.baseUrl;

  constructor(private http: HttpClient) {}

  getAllContracts(search?: string, status?: string): Observable<Contract[]> {
    let params = new HttpParams();
    if (search) {
      params = params.set('search', search);
    }
    if (status) {
      params = params.set('status', status);
    }
    return this.http.get<Contract[]>(
      `${this.apiUrl}${API_CONFIG.endpoints.contracts.list}`,
      { params }
    );
  }

  getContractById(id: string): Observable<Contract> {
    return this.http.get<Contract>(
      `${this.apiUrl}${API_CONFIG.endpoints.contracts.list}/${id}`
    );
  }

  getContractByNumber(contractNumber: string): Observable<Contract> {
    return this.http.get<Contract>(
      `${this.apiUrl}${API_CONFIG.endpoints.contracts.list}/number/${contractNumber}`
    );
  }

  getContractsByAccount(accountId: string): Observable<Contract[]> {
    return this.http.get<Contract[]>(
      `${this.apiUrl}${API_CONFIG.endpoints.contracts.list}/account/${accountId}`
    );
  }

  getExpiringContracts(days: number = 30): Observable<Contract[]> {
    const params = new HttpParams().set('days', days.toString());
    return this.http.get<Contract[]>(
      `${this.apiUrl}${API_CONFIG.endpoints.contracts.list}/expiring`,
      { params }
    );
  }

  getContractsDueForRenewal(): Observable<Contract[]> {
    return this.http.get<Contract[]>(
      `${this.apiUrl}${API_CONFIG.endpoints.contracts.list}/renewal-due`
    );
  }

  getContractVersions(id: string): Observable<Contract[]> {
    return this.http.get<Contract[]>(
      `${this.apiUrl}${API_CONFIG.endpoints.contracts.list}/${id}/versions`
    );
  }

  createContract(contract: Contract): Observable<Contract> {
    return this.http.post<Contract>(
      `${this.apiUrl}${API_CONFIG.endpoints.contracts.create}`,
      contract
    );
  }

  updateContract(id: string, contract: Partial<Contract>): Observable<Contract> {
    return this.http.put<Contract>(
      `${this.apiUrl}${API_CONFIG.endpoints.contracts.update}/${id}`,
      contract
    );
  }

  renewContract(id: string, renewalRequest: ContractRenewalRequest): Observable<Contract> {
    return this.http.post<Contract>(
      `${this.apiUrl}${API_CONFIG.endpoints.contracts.list}/${id}/renew`,
      renewalRequest
    );
  }

  createNewVersion(id: string, contract: Partial<Contract>): Observable<Contract> {
    return this.http.post<Contract>(
      `${this.apiUrl}${API_CONFIG.endpoints.contracts.list}/${id}/new-version`,
      contract
    );
  }

  deleteContract(id: string): Observable<void> {
    return this.http.delete<void>(
      `${this.apiUrl}${API_CONFIG.endpoints.contracts.delete}/${id}`
    );
  }
}


