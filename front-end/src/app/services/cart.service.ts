import { Injectable } from '@angular/core';
import { BehaviorSubject } from 'rxjs';
import { ProductResponse, CartItem } from '../models/product.model';
import { HttpClient } from '@angular/common/http';
import { ApiConstants } from '../constants/ApiConstants';

@Injectable({
  providedIn: 'root'
})
export class CartService {
  private cartItems: CartItem[] = [];
  private cartSubject = new BehaviorSubject<CartItem[]>([]);
  private baseUrl=ApiConstants.URL.BASE_URL;

  cart$ = this.cartSubject.asObservable();

  constructor(private http: HttpClient) {
    const saved = localStorage.getItem('cart');
    if (saved) {
      this.cartItems = JSON.parse(saved);
      this.cartSubject.next(this.cartItems);
    }
  }

  private saveCart(): void {
    localStorage.setItem('cart', JSON.stringify(this.cartItems));
    this.cartSubject.next(this.cartItems);
  }

  addToCart(product: ProductResponse): void {
    const existingItem = this.cartItems.find(item => item.product.id === product.id);
    
    if (existingItem) {
      existingItem.quantity++;
    } else {
      this.cartItems.push({ product, quantity: 1 });
    }
    
    this.saveCart();
  }

  removeFromCart(productId: number): void {
    this.cartItems = this.cartItems.filter(item => item.product.id !== productId);
    this.saveCart();
  }

  updateQuantity(productId: number, quantity: number): void {
    const item = this.cartItems.find(item => item.product.id === productId);
    if (item) {
      item.quantity = quantity;
      if (quantity <= 0) {
        this.removeFromCart(productId);
      } else {
        this.saveCart();
      }
    }
  }

  getCartItems(): CartItem[] {
    return this.cartItems;
  }

  getCartCount(): number {
    // return this.cartItems.reduce((sum, item) => sum + item.quantity, 0);
    return this.cartItems.length;
  }

  getCartTotal(): number {
    return this.cartItems.reduce((sum, item) => sum + (item.product.price * item.quantity), 0);
  }

  clearCart(): void {
    this.cartItems = [];
    this.saveCart();
  }

  placeOrder(){
    let purchaseRequest=[];
    for(let item of this.cartItems){
      purchaseRequest.push({
        productId: item.product.id,
        quantity:item.quantity
      })
    }
    let orderItems={

      reference:`ORDER-${new Date().getTime()}`,
      amount:this.getCartTotal(),
      currency:"USD",
      paymentMethod: "PAYPAL",
      customerId:"699ea526b59d488afe0ab64f",
      products:purchaseRequest,
      intent:"SALE",
      description:"Order Payment",
    }
    return this.http.post(`${this.baseUrl}/orders`,orderItems);
  }

 
}
