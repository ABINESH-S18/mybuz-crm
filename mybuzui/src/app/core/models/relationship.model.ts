export enum RelationshipStrength {
  WEAK = 'WEAK',
  MEDIUM = 'MEDIUM',
  STRONG = 'STRONG'
}

export interface Relationship {
  id?: string;
  sourceEntityType: string;
  sourceEntityId: string;
  sourceEntityName?: string;
  targetEntityType: string;
  targetEntityId: string;
  targetEntityName?: string;
  relationshipType: string;
  description?: string;
  strength?: RelationshipStrength;
  isActive?: boolean;
  isBidirectional?: boolean;
  startDate?: string;
  endDate?: string;
  createdBy?: string;
  createdAt?: string;
  updatedAt?: string;
  sourceEntity?: any;
  targetEntity?: any;
}


