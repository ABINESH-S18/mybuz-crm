import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { API_CONFIG } from '../config/api.config';
import { ProductVariant, ProductBundle, InventoryMovement, ProductAttribute, ProductRelationship } from '../models/product-catalog.model';

@Injectable({
  providedIn: 'root'
})
export class ProductCatalogService {
  private apiUrl = `${API_CONFIG.baseUrl}/products/catalog`;

  constructor(private http: HttpClient) {}

  // Product Variants
  getProductVariants(productId: string): Observable<ProductVariant[]> {
    return this.http.get<ProductVariant[]>(`${this.apiUrl}/${productId}/variants`);
  }

  getVariantById(id: string): Observable<ProductVariant> {
    return this.http.get<ProductVariant>(`${this.apiUrl}/variants/${id}`);
  }

  createVariant(productId: string, variant: ProductVariant): Observable<ProductVariant> {
    return this.http.post<ProductVariant>(`${this.apiUrl}/${productId}/variants`, variant);
  }

  updateVariant(id: string, variant: Partial<ProductVariant>): Observable<ProductVariant> {
    return this.http.put<ProductVariant>(`${this.apiUrl}/variants/${id}`, variant);
  }

  // Product Bundles
  getBundleComponents(bundleProductId: string): Observable<ProductBundle[]> {
    return this.http.get<ProductBundle[]>(`${this.apiUrl}/${bundleProductId}/bundles`);
  }

  getBundlePrice(bundleProductId: string): Observable<number> {
    return this.http.get<number>(`${this.apiUrl}/${bundleProductId}/bundles/price`);
  }

  addBundleComponent(bundleProductId: string, bundle: ProductBundle): Observable<ProductBundle> {
    return this.http.post<ProductBundle>(`${this.apiUrl}/${bundleProductId}/bundles`, bundle);
  }

  removeBundleComponent(bundleId: string): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/bundles/${bundleId}`);
  }

  // Inventory Management
  recordInventoryMovement(movement: InventoryMovement): Observable<InventoryMovement> {
    return this.http.post<InventoryMovement>(`${this.apiUrl}/inventory/movements`, movement);
  }

  getInventoryHistory(productId: string, variantId?: string): Observable<InventoryMovement[]> {
    let params = new HttpParams();
    if (variantId) params = params.set('variantId', variantId);

    return this.http.get<InventoryMovement[]>(`${this.apiUrl}/${productId}/inventory/history`, { params });
  }

  // Product Attributes
  getAllAttributes(variantOnly?: boolean): Observable<ProductAttribute[]> {
    let params = new HttpParams();
    if (variantOnly) params = params.set('variantOnly', 'true');

    return this.http.get<ProductAttribute[]>(`${this.apiUrl}/attributes`, { params });
  }

  createAttribute(attribute: ProductAttribute): Observable<ProductAttribute> {
    return this.http.post<ProductAttribute>(`${this.apiUrl}/attributes`, attribute);
  }

  // Product Relationships
  getProductRelationships(productId: string, relationshipType?: string): Observable<ProductRelationship[]> {
    let params = new HttpParams();
    if (relationshipType) params = params.set('relationshipType', relationshipType);

    return this.http.get<ProductRelationship[]>(`${this.apiUrl}/${productId}/relationships`, { params });
  }

  createRelationship(productId: string, relationship: ProductRelationship): Observable<ProductRelationship> {
    return this.http.post<ProductRelationship>(`${this.apiUrl}/${productId}/relationships`, relationship);
  }

  removeRelationship(relationshipId: string): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/relationships/${relationshipId}`);
  }
}


