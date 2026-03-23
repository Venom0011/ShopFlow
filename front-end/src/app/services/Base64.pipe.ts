import { Pipe, PipeTransform } from '@angular/core';

@Pipe({
  name: 'base64',
})
export class Base64Pipe implements PipeTransform {
  transform(value: string): string {
    if (!value) return '';
    return `data:image/webp;base64,${value}`;
  }
}