import { Component, OnInit } from '@angular/core';
import { Router } from '@angular/router';
import { CartService } from '../../services/cart.service';
import { AuthService } from '../../services/auth.service';
import { User } from '../../models/product.model';
import { ProductService } from 'src/app/services/product.service';
import { MatSnackBar } from '@angular/material/snack-bar';

@Component({
  selector: 'app-navbar',
  templateUrl: './navbar.component.html',
  styleUrls: ['./navbar.component.css']
})
export class NavbarComponent implements OnInit {
  cartCount = 0;
  user: User | null = null;
  searchText: string = '';
  suggestions: string[] = [];
  allProducts: any[] = []; 
  constructor(
    private cartService: CartService,
    private authService: AuthService,
    private productService: ProductService,
    private router: Router,
    private snackBar:MatSnackBar
  ) {}

  ngOnInit(): void {
    this.cartService.cart$.subscribe(() => {
      this.cartCount = this.cartService.getCartCount();
    });
    
    this.authService.user$.subscribe(user => {
      this.user = user;
    });

    this.productService.getProducts(this.searchText).subscribe(res => {
      this.allProducts = res.productList;
    });
  }

  logout(): void {
    this.authService.logout();
    this.router.navigate(['/']);
  }

  onSearchInput() {
  const query = this.searchText.toLowerCase().trim();

  if (!query) {
    this.suggestions = [];
    return;
  }

  this.suggestions = this.allProducts
    .map(p => p.name)
    .filter(name => name.toLowerCase().includes(query))
    .slice(0, 6); 
}

selectSuggestion(name: string) {
  this.searchText = name;
  this.submitSearch();
}

submitSearch() {
 if(!this.searchText.trim() && !this.router.url.startsWith('/products')){
   this.snackBar.open("Please enter a product name to search.", "Close", {
      duration: 2000,
      panelClass: ['warning-snackbar']
    });
    return;
 }
  this.suggestions = []; 

  this.router.navigate(['/products'], {
    queryParams: { search: this.searchText }
  });
}
}
