import { ProductResponse } from "./product.model";

export interface ProductPagination {
  
  productList:ProductResponse[];
  pageSize:number;
  pageNumber:number;
  totalProducts:number,
  isLast:boolean;
  totalPages:number;
}