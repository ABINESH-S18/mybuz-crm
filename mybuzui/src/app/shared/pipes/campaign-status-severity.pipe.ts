import { Pipe, PipeTransform } from '@angular/core';

type TagSeverity = 'success' | 'info' | 'warn' | 'danger' | 'secondary' | 'contrast';

@Pipe({
    name: 'campaignStatusSeverity',
    standalone: true
})
export class CampaignStatusSeverityPipe implements PipeTransform {
    transform(status?: string): TagSeverity {
        if (status === 'Active' || status === 'Complete') return 'success';
        if (status === 'Planning') return 'info';
        if (status === 'Cancelled') return 'danger';
        return 'secondary';
    }
}
