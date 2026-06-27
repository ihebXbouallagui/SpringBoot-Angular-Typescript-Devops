import { Pipe, PipeTransform } from '@angular/core';
import { JobOffer } from './job-offers.model';

@Pipe({
  name: 'filter',
  standalone: true
})
export class FilterPipe implements PipeTransform {
  transform(items: JobOffer[], status: string): JobOffer[] {
    if (!items || !status) return items;
    return items.filter(item => item.offerStatus === status);
  }
}
