import { Pipe, PipeTransform } from '@angular/core';

type TagSeverity = 'success' | 'info' | 'warn' | 'danger' | 'secondary' | 'contrast';

@Pipe({
    name: 'statusSeverity',
    standalone: true
})
export class StatusSeverityPipe implements PipeTransform {
    transform(status: string | undefined): TagSeverity {
        if (status === 'Active') return 'success';
        if (status === 'Inactive') return 'warn';
        if (status === 'Discontinued') return 'danger';
        return 'secondary';
    }
}
