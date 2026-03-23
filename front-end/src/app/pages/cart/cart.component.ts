import { Component, OnInit } from '@angular/core';
import { CartService } from '../../services/cart.service';
import { CartItem } from '../../models/product.model';

@Component({
  selector: 'app-cart',
  templateUrl: './cart.component.html',
  styleUrls: ['./cart.component.css']
})
export class CartComponent implements OnInit {
  cartItems: CartItem[] = [];
  
  constructor(private cartService: CartService) {}

  ngOnInit(): void {
    this.cartService.cart$.subscribe(items => {
      this.cartItems = items;
    });
  }

  updateQuantity(productId: number, quantity: number): void {
    this.cartService.updateQuantity(productId, quantity);
  }

  removeItem(productId: number): void {
    this.cartService.removeFromCart(productId);
  }

  getSubtotal(): number {
    return this.cartService.getCartTotal();
  }

  getShipping(): number {
    return this.getSubtotal() > 50 ? 0 : 9.99;
  }

  getTotal(): number {
    return this.getSubtotal() + this.getShipping();
  }

  placeOrder(){
    this.cartService.placeOrder().subscribe(
      {
        next: (response:any) => {
          console.log("Response:", response);
          if (response.approvalUrl) {
            window.location.href = response.approvalUrl; // REDIRECT TO PAYPAL
          } else {
            alert("approvalUrl missing!");
          }
        },
        error: (err) => {
          console.error("Error starting payment:", err);
        }
      });
  }
}
