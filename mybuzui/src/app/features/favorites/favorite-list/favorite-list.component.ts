import { Component, OnInit, CUSTOM_ELEMENTS_SCHEMA } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ButtonModule } from 'primeng/button';
import { DialogModule } from 'primeng/dialog';
import { InputTextModule } from 'primeng/inputtext';
import { TextareaModule } from 'primeng/textarea';
import { SelectModule } from 'primeng/select';
import { TableModule } from 'primeng/table';
import { TagModule } from 'primeng/tag';
import { ToastModule } from 'primeng/toast';
import { FavoriteService } from '../../../core/services/favorite.service';
import { Favorite } from '../../../core/models/favorite.model';
import { MessageService } from 'primeng/api';
import { Router } from '@angular/router';

@Component({
  selector: 'app-favorite-list',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    ButtonModule,
    DialogModule,
    InputTextModule,
    TextareaModule,
    SelectModule,
    TableModule,
    TagModule,
    ToastModule
  ],
  templateUrl: './favorite-list.component.html',
  styleUrls: ['./favorite-list.component.scss'],
  providers: [MessageService],
  schemas: [CUSTOM_ELEMENTS_SCHEMA]
})
export class FavoriteListComponent implements OnInit {
  favorites: Favorite[] = [];
  loading = false;
  userId: string = '';
  selectedEntityType: string = '';
  entityTypes: string[] = ['', 'Account', 'Contact', 'Lead', 'Opportunity', 'Case', 'Product', 'Quote', 'Invoice'];
  
  displayDialog = false;
  selectedFavorite?: Favorite;
  get mappedEntityTypes() { return this.entityTypes; }

  onTagsInput(event: Event): void {
    if (!this.selectedFavorite) return;
    const value = (event.target as HTMLInputElement)?.value || '';
    this.selectedFavorite.tags = value.split(',').map(t => t.trim()).filter(t => t);
  }

  constructor(
    private favoriteService: FavoriteService,
    private messageService: MessageService,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.userId = localStorage.getItem('userId') || '';
    this.loadFavorites();
  }

  loadFavorites(): void {
    this.loading = true;
    const observable = this.selectedEntityType
      ? this.favoriteService.getUserFavoritesByEntityType(this.userId, this.selectedEntityType)
      : this.favoriteService.getUserFavorites(this.userId);
    
    observable.subscribe({
      next: (favorites) => {
        this.favorites = favorites;
        this.loading = false;
      },
      error: (err) => {
        this.messageService.add({
          severity: 'error',
          summary: 'Error',
          detail: 'Failed to load favorites'
        });
        this.loading = false;
      }
    });
  }

  onEntityTypeChange(): void {
    this.loadFavorites();
  }

  viewFavorite(favorite: Favorite): void {
    const route = `/${favorite.entityType.toLowerCase()}s/${favorite.entityId}`;
    this.router.navigate([route]);
  }

  editFavorite(favorite: Favorite): void {
    this.selectedFavorite = { ...favorite };
    this.displayDialog = true;
  }

  removeFavorite(favorite: Favorite): void {
    if (confirm(`Remove "${favorite.entityName || favorite.entityId}" from favorites?`)) {
      this.favoriteService.removeFavorite(this.userId, favorite.entityType, favorite.entityId).subscribe({
        next: () => {
          this.messageService.add({
            severity: 'success',
            summary: 'Success',
            detail: 'Removed from favorites'
          });
          this.loadFavorites();
        },
        error: (err) => {
          this.messageService.add({
            severity: 'error',
            summary: 'Error',
            detail: 'Failed to remove favorite'
          });
        }
      });
    }
  }

  saveFavorite(): void {
    if (!this.selectedFavorite) return;

    const favorite = { ...this.selectedFavorite };
    
    if (favorite.id) {
      this.favoriteService.updateFavorite(favorite.id, favorite).subscribe({
        next: () => {
          this.messageService.add({
            severity: 'success',
            summary: 'Success',
            detail: 'Favorite updated successfully'
          });
          this.displayDialog = false;
          this.loadFavorites();
        },
        error: (err) => {
          this.messageService.add({
            severity: 'error',
            summary: 'Error',
            detail: 'Failed to update favorite'
          });
        }
      });
    }
  }

  getEntityIcon(entityType: string): string {
    const icons: { [key: string]: string } = {
      'Account': 'pi-building',
      'Contact': 'pi-user',
      'Lead': 'pi-user-plus',
      'Opportunity': 'pi-briefcase',
      'Case': 'pi-ticket',
      'Product': 'pi-box',
      'Quote': 'pi-file',
      'Invoice': 'pi-dollar'
    };
    return icons[entityType] || 'pi-circle';
  }
}


