export enum ArticleStatus {
  DRAFT = 'DRAFT',
  PUBLISHED = 'PUBLISHED',
  ARCHIVED = 'ARCHIVED'
}

export interface Article {
  id?: string;
  title: string;
  slug?: string;
  summary?: string;
  content: string;
  categoryId?: string;
  categoryName?: string;
  status?: ArticleStatus;
  isPublished?: boolean;
  publishedAt?: string;
  authorId?: string;
  authorName?: string;
  viewCount?: number;
  helpfulCount?: number;
  notHelpfulCount?: number;
  tags?: string[];
  metaKeywords?: string;
  metaDescription?: string;
  createdAt?: string;
  updatedAt?: string;
}

export interface Category {
  id?: string;
  name: string;
  slug?: string;
  description?: string;
  parentId?: string;
  parentName?: string;
  displayOrder?: number;
  icon?: string;
  isActive?: boolean;
  articleCount?: number;
  createdAt?: string;
  updatedAt?: string;
  children?: Category[];
}


