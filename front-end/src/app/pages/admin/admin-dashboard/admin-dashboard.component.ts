import { Component, OnInit } from '@angular/core';
import { ChartDataset, ChartOptions, ChartType } from 'chart.js';
import { forkJoin } from 'rxjs';
import { ProductSale } from 'src/app/models/productSale.model';
import { AuthService } from 'src/app/services/auth.service';
import { CategoryService } from 'src/app/services/category.service';
import { DateConverter } from 'src/app/services/dateConverter';
import { OrderService } from 'src/app/services/order.service';
import { ProductService } from 'src/app/services/product.service';

@Component({
  selector: 'app-admin-dashboard',
  templateUrl: './admin-dashboard.component.html',
  styleUrls: ['./admin-dashboard.component.css']
})
export class AdminDashboardComponent implements OnInit {
   summaryData:any={
    userCount:0,
    productCount:0,
    categoryCount:0,
    orderCount:0
  }

  fromDate!: Date;
  toDate!: Date;
  isLoading=true;

 topProductChartData: ChartDataset[]=[];
 topProductLabels: string[] = [];
 productSales:ProductSale[]=[];

 chartType: ChartType = 'bar';
 
 chartOptions: ChartOptions = {
    responsive: true,
  };

  tableData: {
    productName: string;
    quantity: number;
  }[] = [];
  
  constructor(private orderService:OrderService,
              private authService:AuthService,
              private categoryService:CategoryService,
              private productService:ProductService,
  ) { }
 
  ngOnInit(): void {
    this.loadSummaryData();
  }

  loadSummaryData(){
    this.isLoading = true;

    forkJoin({
      orders: this.orderService.getCount(),
      users: this.authService.getCount(),
      products: this.productService.getCount(),
      categories: this.categoryService.getCount(),
      productSale: this.orderService.getProductSales(DateConverter.toISO(this.fromDate),DateConverter.toISO(this.toDate)),
    }).subscribe({
      next: (res) => {
        this.summaryData.orderCount = res.orders;
        this.summaryData.userCount = res.users;
        this.summaryData.productCount = res.products;
        this.summaryData.categoryCount = res.categories;
        this.productSales=res.productSale;
        this.loadProductSaleReport();
        this.isLoading = false;
      },
      error: () => {
        this.isLoading = false;
      }
    });
  }

  loadProductSaleReport(){
    this.topProductLabels = [];
    this.topProductChartData = [];
    if(!this.productSales.length) return;

    const top5ProductSales= this.productSales.slice(0,5);
    const otherProductSales=this.productSales.slice(5);

    const otherProductQuantity = otherProductSales.reduce(
      (sum,p)=> sum + p.quantity, 0
    )

    const chartProducts = [...top5ProductSales];
     if (otherProductQuantity > 0) {
        chartProducts.push({
          productId: -1,
          quantity: otherProductQuantity
        } as ProductSale);
      }

    const productIds=this.productSales.map(p=>p.productId);
      this.productService.getProductNameByIds(productIds).subscribe({
        next:(result:any)=>{
          console.log(result);
          this.topProductLabels= top5ProductSales.map(
            p=>result[p.productId] || "Unknown"
          );

          this.topProductChartData=[{
            data: top5ProductSales.map(p=>p.quantity),
            label: "Units Sold"
          }]

          this.tableData = this.productSales.map(p => ({
          productName: result[p.productId] || 'Unknown',
          quantity: p.quantity
        }));
        }
      })
  }

}
