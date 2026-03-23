import { Component, OnInit } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { ProductService } from '../../services/product.service';
import { CartService } from '../../services/cart.service';
import { MatSnackBar } from '@angular/material/snack-bar';

@Component({
  selector: 'app-product-detail',
  templateUrl: './product-detail.component.html',
  styleUrls: ['./product-detail.component.css']
})
export class ProductDetailComponent implements OnInit {
  product:any;
  loading = true;
  quantity = 1;

  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private productService: ProductService,
    private cartService: CartService,
    private snackBar: MatSnackBar
  ) {}
  
  ngOnInit(): void {
    const id = this.route.snapshot.paramMap.get('id');
    if (id) {
      const productId=parseInt(id);
      this.productService.getProduct(productId).subscribe({
        next:(result)=>{
          this.product=result;
          this.loading=false;
        },
        error:(error)=>{
          console.error('Error fetching product:', error);
          this.loading=false;
        }
      })
      
    }
  }

  updateQuantity(change: number): void {
    const newQty = this.quantity + change;
    if (newQty >= 1 && newQty <= 10) {
      this.quantity = newQty;
    }
  }

  addToCart(): void {
    if (this.product) {
      for (let i = 0; i < this.quantity; i++) {
        this.cartService.addToCart(this.product);
      }
      this.snackBar.open(`${this.quantity} x ${this.product.name} added to cart!`, 'Close', {
        duration: 2000,
        panelClass: ['success-snackbar']
      });
    }
  }

  buyNow(): void {
    if (this.product) {
      for (let i = 0; i < this.quantity; i++) {
        this.cartService.addToCart(this.product);
      }
      this.router.navigate(['/cart']);
    }
  }

  inStock(){
    return this.product && this.product.availableQuantity >0;
  }
}
