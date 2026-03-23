import { Component, OnInit } from '@angular/core';
import { FormBuilder, Validators } from '@angular/forms';
import { MatSnackBar } from '@angular/material/snack-bar';
import { ActivatedRoute, Router } from '@angular/router';
import { ProductService } from 'src/app/services/product.service';

@Component({
  selector: 'app-add-product',
  templateUrl: './add-product.component.html',
  styleUrls: ['./add-product.component.css']
})
export class AddProductComponent {

  isEditMode = false;
  productId!: number;

  categories = [
    { id: 1, name: 'Electronics' },
    { id: 2, name: 'Clothing' },
    {id:3,name:'Books'},
    { id: 4, name: 'Home Appliances' },
    {id: 5, name: 'Sports'}
  ];

  productForm = this.fb.group({
    name: ['', Validators.required],
    description: ['', Validators.required],
    availableQuantity: [0, Validators.min(1)],
    price: [0, Validators.min(1)],
    categoryId: [null, Validators.required],
    rating: [0, Validators.min(0)],
  });

  selectedImage:File|null=null;

  constructor(private fb: FormBuilder,
              private productService:ProductService,
              private route: ActivatedRoute,
              private router: Router,
              private snackBar:MatSnackBar) {}

  ngOnInit(): void {
    this.productId = Number(this.route.snapshot.paramMap.get("id"));

    if (this.productId) {
      this.isEditMode = true;
      this.loadProductData(this.productId);
    }
  }

   
  loadProductData(id: number) {
    this.productService.getProduct(id).subscribe(product => {
      this.productForm.patchValue({
        name: product.name,
        description: product.description,
        availableQuantity: product.availableQuantity,
        price: product.price,
        categoryId: product.categoryId,
        rating: product.rating,
      });
    });
  }

  onImageChange(event: any) {
    const file = event.target.files[0];
    if (!file) return;
    this.selectedImage = file;
  }

  onSubmit() {
    if (this.productForm.invalid) return;

    const formData = new FormData();

    formData.append(
      'productRequest',
      new Blob(
        [JSON.stringify(this.productForm.value)],
        { type: 'application/json' }
      )
    );

    if (this.selectedImage) {
      formData.append('image', this.selectedImage);
    }

    if (!this.isEditMode) {
      this.productService.addProduct(formData).subscribe({
        next: () => {
          alert("Product created successfully");
          this.router.navigate(['/products']);
        }
      });
    } else {
      this.productService.updateProduct(this.productId, formData).subscribe({
        next: (response) => {
          console.log(response);
          this.snackBar.open('Product Updated Successfully','Close',{ 
            duration:3000,
            panelClass: ['success-snackbar']
          })
          this.router.navigate(['/admin']);
        },
        error:(err)=>{
          this.snackBar.open('Product Updated Successfully','Close',{ 
            duration:3000,
            panelClass: ['error-snackbar']
          })
        }
      });
    }
  }
}

