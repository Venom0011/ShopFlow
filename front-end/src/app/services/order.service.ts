import { Injectable } from '@angular/core';
import { ApiConstants } from '../constants/ApiConstants';
import { HttpClient } from '@angular/common/http';
import { ProductSale } from '../models/productSale.model';

@Injectable({
  providedIn: 'root'
})
export class OrderService {

  private baseUrl=ApiConstants.URL.BASE_URL+"/orders";
      constructor(private http:HttpClient){}

  getCount(){
    return this.http.get<number>(`${this.baseUrl}/getCount`);
  }

  getProductSales(fromDate:any ,toDate:any){
    let params:any = {};
    if(fromDate) params.from=fromDate;
    if(toDate) params.to=toDate;
    return this.http.get<ProductSale[]>(`${this.baseUrl}/topProducts`,{params});
  }
}
