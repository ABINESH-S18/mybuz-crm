import { Pipe, PipeTransform } from '@angular/core';
import { Product } from '../../core/models/product.model';

@Pipe({
    name: 'lowStock',
    standalone: true
})
export class LowStockPipe implements PipeTransform {
    transform(product: Product): boolean {
        if (product.reorderLevel && product.quantityInStock !== undefined) {
            return product.quantityInStock <= product.reorderLevel;
        }
        return false;
    }
}
