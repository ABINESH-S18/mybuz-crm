import { Component, Input, OnInit, OnChanges, SimpleChanges } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ButtonModule } from 'primeng/button';
import { TooltipModule } from 'primeng/tooltip';
import { FavoriteService } from '../../../core/services/favorite.service';
import { MessageService } from 'primeng/api';

@Component({
  selector: 'app-favorite-button',
  standalone: true,
  imports: [CommonModule, ButtonModule, TooltipModule],
  templateUrl: './favorite-button.component.html',
  styleUrls: ['./favorite-button.component.scss']
})
export class FavoriteButtonComponent implements OnInit, OnChanges {
  @Input() entityType: string = '';
  @Input() entityId: string = '';
  @Input() entityName?: string;
  
  isFavorite = false;
  loading = false;
  userId: string = '';

  constructor(
    private favoriteService: FavoriteService,
    private messageService: MessageService
  ) {}

  ngOnInit(): void {
    this.userId = localStorage.getItem('userId') || '';
    this.checkFavorite();
  }

  ngOnChanges(changes: SimpleChanges): void {
    if (changes['entityId'] && !changes['entityId'].firstChange) {
      this.checkFavorite();
    }
  }

  checkFavorite(): void {
    if (!this.userId || !this.entityType || !this.entityId) return;
    
    this.favoriteService.isFavorite(this.userId, this.entityType, this.entityId).subscribe({
      next: (isFav) => {
        this.isFavorite = isFav;
      },
      error: () => {
        // Silently fail for check
      }
    });
  }

  toggleFavorite(): void {
    if (!this.userId || !this.entityType || !this.entityId) return;
    
    this.loading = true;
    
    if (this.isFavorite) {
      this.favoriteService.removeFavorite(this.userId, this.entityType, this.entityId).subscribe({
        next: () => {
          this.isFavorite = false;
          this.loading = false;
          this.messageService.add({
            severity: 'info',
            summary: 'Removed',
            detail: 'Removed from favorites'
          });
        },
        error: () => {
          this.loading = false;
          this.messageService.add({
            severity: 'error',
            summary: 'Error',
            detail: 'Failed to remove favorite'
          });
        }
      });
    } else {
      const favorite = {
        userId: this.userId,
        entityType: this.entityType,
        entityId: this.entityId,
        entityName: this.entityName
      };
      
      this.favoriteService.addFavorite(favorite).subscribe({
        next: () => {
          this.isFavorite = true;
          this.loading = false;
          this.messageService.add({
            severity: 'success',
            summary: 'Added',
            detail: 'Added to favorites'
          });
        },
        error: () => {
          this.loading = false;
          this.messageService.add({
            severity: 'error',
            summary: 'Error',
            detail: 'Failed to add favorite'
          });
        }
      });
    }
  }
}
