export interface ProductResponse {
  id: number;
  name: string;
  description: string;
  availableQuantity:number;
  price: number;
  categoryId:number;
  categoryName:string;
  categoryDescription:string;
  image: string;
  rating: number;
}

export interface Category{
  id:number;
  name:string;
  description:string;
}

export interface CartItem {
  product: ProductResponse;
  quantity: number;
}

export interface User {
  id: number;
  email: string;
  firstName: string;
  lastName: string;
}
