import { HttpClient } from "@angular/common/http";
import { ApiConstants } from "../constants/ApiConstants";
import { Injectable } from "@angular/core";
import { Category } from "../models/product.model";
import { Observable } from "rxjs";


@Injectable({
    providedIn:'root'
})
export class CategoryService{
    
    private baseUrl=ApiConstants.URL.BASE_URL+"/categories";
    constructor(private http:HttpClient){}

    public getAllCategory(): Observable<Category[]> {
      return this.http.get<Category[]>(`${this.baseUrl}`);
    }
    
    public getCount(){
      return this.http.get<number>(`${this.baseUrl}/getCount`);
    }
  
}