import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { ProductResponse } from '../models/product.model';
import { ApiConstants } from '../constants/ApiConstants';
import { ProductPagination } from '../models/productPagination.model';

@Injectable({
  providedIn: 'root'
})
export class ProductService {
  private baseUrl=ApiConstants.URL.BASE_URL+"/products";

  constructor(private http: HttpClient) {}

  getProducts(searchText:string='',pageNumber=1,pageSize=8): Observable<ProductPagination> {
    const searchPayload={name:searchText}
    return this.http.post<ProductPagination>(`${this.baseUrl}?pageNumber=${pageNumber}&pageSize=${pageSize}`,searchPayload);
  }

  getProduct(id: number): Observable<ProductResponse> {
    return this.http.get<ProductResponse>(`${this.baseUrl}/${id}`);
  }

  getFeaturedProducts(searchText:string=''): Observable<ProductPagination> {
    const searchPayload={name:searchText}
    return this.http.post<ProductPagination>(`${this.baseUrl}`,searchPayload);
  }

  getAllBySearch(searchText:string){
    const searchPayload={name:searchText}
    return this.http.post<ProductPagination>(`${this.baseUrl}/search`,searchPayload);
  }

  addProduct(productData:any){
    return this.http.post(`${this.baseUrl}/add`,productData);
  }

  updateProduct(productId:any,productData:any){
    return this.http.put(`${this.baseUrl}/${productId}`,productData);
  }

  getCount(){
    return this.http.get<number>(`${this.baseUrl}/getCount`);
  }

  getProductNameByIds(productIds:number[]){
    return this.http.post(`${this.baseUrl}/getProductNameByIds`,productIds);
  }
}
