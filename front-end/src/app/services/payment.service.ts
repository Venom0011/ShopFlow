import { HttpClient } from "@angular/common/http";
import { Injectable } from "@angular/core";
import { ApiConstants } from "../constants/ApiConstants";



@Injectable({
    providedIn:'root'
})
export class PaymentService{
    
    private baseUrl=ApiConstants.URL.BASE_URL+"/payments";
    constructor(private http:HttpClient){}

    public executePayment(paymentId: string, payerId: string) {
    return this.http.get(
      `${this.baseUrl}/execute?paymentId=${paymentId}&PayerID=${payerId}`
    );
  }
}