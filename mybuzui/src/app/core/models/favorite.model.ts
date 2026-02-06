export interface Favorite {
  id?: string;
  userId: string;
  entityType: string;
  entityId: string;
  entityName?: string;
  notes?: string;
  tags?: string[];
  displayOrder?: number;
  createdAt?: string;
  updatedAt?: string;
  entityData?: any; // Full entity data if needed
}


