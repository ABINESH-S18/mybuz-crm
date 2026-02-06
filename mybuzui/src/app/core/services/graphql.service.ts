import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Observable } from 'rxjs';
import { map } from 'rxjs/operators';
import { API_CONFIG } from '../config/api.config';

export interface GraphQLRequest {
  query: string;
  variables?: any;
}

export interface GraphQLResponse<T = any> {
  data?: T;
  errors?: Array<{
    message: string;
    locations?: Array<{ line: number; column: number }>;
    path?: Array<string | number>;
  }>;
}

@Injectable({
  providedIn: 'root'
})
export class GraphQLService {
  private readonly apiUrl = API_CONFIG.baseUrl;
  private readonly graphqlEndpoint = '/graphql';

  constructor(private http: HttpClient) {}

  query<T = any>(query: string, variables?: any): Observable<T> {
    const request: GraphQLRequest = { query, variables };
    const headers = new HttpHeaders({
      'Content-Type': 'application/json'
    });

    return this.http.post<GraphQLResponse<T>>(
      `${this.apiUrl}${this.graphqlEndpoint}`,
      request,
      { headers }
    ).pipe(
      map(response => {
        if (response.errors && response.errors.length > 0) {
          throw new Error(response.errors[0].message);
        }
        return response.data as T;
      })
    );
  }

  // Convenience methods for common queries
  getAccount(id: string): Observable<any> {
    const query = `
      query GetAccount($id: ID!) {
        account(id: $id) {
          id
          name
          website
          phone
          email
          industry
          annualRevenue
          numberOfEmployees
          billingStreet
          billingCity
          billingState
          billingPostalCode
          billingCountry
          description
          owner
          createdAt
          updatedAt
        }
      }
    `;
    return this.query(query, { id });
  }

  getAccounts(limit?: number, offset?: number, filter?: any): Observable<any[]> {
    const query = `
      query GetAccounts($limit: Int, $offset: Int, $filter: AccountFilter) {
        accounts(limit: $limit, offset: $offset, filter: $filter) {
          id
          name
          website
          phone
          email
          industry
          annualRevenue
          owner
          createdAt
        }
      }
    `;
    return this.query(query, { limit, offset, filter });
  }

  getContact(id: string): Observable<any> {
    const query = `
      query GetContact($id: ID!) {
        contact(id: $id) {
          id
          firstName
          lastName
          email
          phone
          mobile
          title
          department
          accountId
          owner
          createdAt
          updatedAt
        }
      }
    `;
    return this.query(query, { id });
  }

  getContacts(limit?: number, offset?: number, filter?: any): Observable<any[]> {
    const query = `
      query GetContacts($limit: Int, $offset: Int, $filter: ContactFilter) {
        contacts(limit: $limit, offset: $offset, filter: $filter) {
          id
          firstName
          lastName
          email
          phone
          title
          accountId
          owner
          createdAt
        }
      }
    `;
    return this.query(query, { limit, offset, filter });
  }

  getLead(id: string): Observable<any> {
    const query = `
      query GetLead($id: ID!) {
        lead(id: $id) {
          id
          firstName
          lastName
          email
          phone
          company
          title
          industry
          status
          source
          rating
          description
          owner
          createdAt
          updatedAt
        }
      }
    `;
    return this.query(query, { id });
  }

  getLeads(limit?: number, offset?: number, filter?: any): Observable<any[]> {
    const query = `
      query GetLeads($limit: Int, $offset: Int, $filter: LeadFilter) {
        leads(limit: $limit, offset: $offset, filter: $filter) {
          id
          firstName
          lastName
          email
          phone
          company
          status
          source
          owner
          createdAt
        }
      }
    `;
    return this.query(query, { limit, offset, filter });
  }

  getOpportunity(id: string): Observable<any> {
    const query = `
      query GetOpportunity($id: ID!) {
        opportunity(id: $id) {
          id
          name
          amount
          stage
          probability
          closeDate
          type
          description
          accountId
          contactId
          owner
          createdAt
          updatedAt
        }
      }
    `;
    return this.query(query, { id });
  }

  getOpportunities(limit?: number, offset?: number, filter?: any): Observable<any[]> {
    const query = `
      query GetOpportunities($limit: Int, $offset: Int, $filter: OpportunityFilter) {
        opportunities(limit: $limit, offset: $offset, filter: $filter) {
          id
          name
          amount
          stage
          probability
          closeDate
          accountId
          owner
          createdAt
        }
      }
    `;
    return this.query(query, { limit, offset, filter });
  }

  // Mutations
  createAccount(input: any): Observable<any> {
    const query = `
      mutation CreateAccount($input: AccountInput!) {
        createAccount(input: $input) {
          id
          name
          website
          phone
          email
          industry
          createdAt
        }
      }
    `;
    return this.query(query, { input });
  }

  updateAccount(id: string, input: any): Observable<any> {
    const query = `
      mutation UpdateAccount($id: ID!, $input: AccountInput!) {
        updateAccount(id: $id, input: $input) {
          id
          name
          website
          phone
          email
          industry
          updatedAt
        }
      }
    `;
    return this.query(query, { id, input });
  }

  deleteAccount(id: string): Observable<boolean> {
    const query = `
      mutation DeleteAccount($id: ID!) {
        deleteAccount(id: $id)
      }
    `;
    return this.query(query, { id });
  }

  createContact(input: any): Observable<any> {
    const query = `
      mutation CreateContact($input: ContactInput!) {
        createContact(input: $input) {
          id
          firstName
          lastName
          email
          phone
          createdAt
        }
      }
    `;
    return this.query(query, { input });
  }

  updateContact(id: string, input: any): Observable<any> {
    const query = `
      mutation UpdateContact($id: ID!, $input: ContactInput!) {
        updateContact(id: $id, input: $input) {
          id
          firstName
          lastName
          email
          phone
          updatedAt
        }
      }
    `;
    return this.query(query, { id, input });
  }

  deleteContact(id: string): Observable<boolean> {
    const query = `
      mutation DeleteContact($id: ID!) {
        deleteContact(id: $id)
      }
    `;
    return this.query(query, { id });
  }
}


