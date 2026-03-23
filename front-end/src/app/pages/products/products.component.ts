import { Component, OnInit } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { ProductService } from '../../services/product.service';
import { CartService } from '../../services/cart.service';
import { Category, ProductResponse } from '../../models/product.model';
import { MatSnackBar } from '@angular/material/snack-bar';
import { CategoryService } from 'src/app/services/category.service';
import { BehaviorSubject } from 'rxjs';
import { ProductPagination } from 'src/app/models/productPagination.model';
import { PageEvent } from '@angular/material/paginator';
import { ApiConstants } from 'src/app/constants/ApiConstants';

@Component({
  selector: 'app-products',
  templateUrl: './products.component.html',
  styleUrls: ['./products.component.css']
})
export class ProductsComponent implements OnInit {
  products: ProductResponse[] = [];
  productPaginationResponse: any;
  filteredProducts: ProductResponse[] = [];
  categories: Category[] = [];
  selectedCategory = 'all';
  loading = true;
  private currentPageSubject = new BehaviorSubject<number>(0);
  currentPage$ = this.currentPageSubject.asObservable();
  search='';
  pageSizeOptions:number[]=[];
  constructor(
    private productService: ProductService,
    private cartService: CartService,
    private snackBar: MatSnackBar,
    private router: Router,
    private route: ActivatedRoute,
    private categoryService: CategoryService
  ) {}

  ngOnInit(): void {
      this.route.queryParams.subscribe(params => {
      this.search = params['search']?.toLowerCase() || '';
      this.loadProducts(1,8);
  });

  this.categoryService.getAllCategory().subscribe({
    next:(result=>{
      this.categories=result;
    })
  })
  this.pageSizeOptions=ApiConstants.pageSizeConstants.PAGE_SIZE_OPTIONS;
}

  loadProducts(pageIndex: number,pageSize:number) {
    this.loading =true;
    this.productService.getProducts(this.search,pageIndex,pageSize).subscribe({
      next: (products) => {
        this.productPaginationResponse=products;
        console.log(this.productPaginationResponse);
        this.products = products.productList
        this.filteredProducts = products.productList;

      if (!this.search) {
        this.router.navigate([], {
        relativeTo: this.route,
        queryParams: { search: null }, 
        queryParamsHandling: 'merge'
        });
      }
      

        this.loading = false;
      },
      error: () => {
        this.loading = false;
      }
    });
  }

  filterByCategory(category: string): void {
    this.selectedCategory = category;
    if (category === 'all') {
      this.filteredProducts = this.products;
    } else {
      this.filteredProducts = this.products.filter(p => p.categoryName === category);
    }
  }

  addToCart(product: ProductResponse): void {
    this.cartService.addToCart(product);
    this.snackBar.open(`${product.name} added to cart!`, 'Close', {
      duration: 2000,
      panelClass: ['success-snackbar']
    });
  }

  viewProduct(product: ProductResponse): void {
    this.router.navigate(['/products', product.id]);
  }

  onPageChange(event: PageEvent) {
    this.loadProducts(event.pageIndex+1,event.pageSize);
  }
  
}
