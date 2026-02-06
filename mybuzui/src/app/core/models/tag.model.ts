export interface Tag {
  id?: string;
  name: string;
  description?: string;
  color?: string;
  entityType?: string;
  isActive?: boolean;
  usageCount?: number;
  createdBy?: string;
  createdAt?: string;
  updatedAt?: string;
}

export interface Category {
  id?: string;
  name: string;
  description?: string;
  entityType?: string;
  parentId?: string;
  parentName?: string;
  displayOrder?: number;
  isActive?: boolean;
  usageCount?: number;
  children?: Category[];
  createdBy?: string;
  createdAt?: string;
  updatedAt?: string;
}


