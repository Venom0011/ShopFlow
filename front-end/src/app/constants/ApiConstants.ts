import { Injectable } from "@angular/core";

@Injectable()
export class ApiConstants{
    static URL={
        BASE_URL: "http://localhost:8222/api/v1"
    }

    static pageSizeConstants={
        PAGE_SIZE_OPTIONS: [4,8,12,16,24]
    }
}