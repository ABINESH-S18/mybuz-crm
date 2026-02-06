export interface Lead {
  id?: string;
  firstName?: string;
  lastName?: string;
  salutation?: string;
  title?: string;
  department?: string;
  email1?: string;
  email2?: string;
  phoneMobile?: string;
  phoneWork?: string;
  phoneHome?: string;
  phoneOther?: string;
  phoneFax?: string;
  primaryAddressStreet?: string;
  primaryAddressCity?: string;
  primaryAddressState?: string;
  primaryAddressPostalcode?: string;
  primaryAddressCountry?: string;
  description?: string;
  leadSource: string;
  status: string;
  productId?: string;
  productName?: string;
  accountName?: string;
  accountDescription?: string;
  opportunityName?: string;
  opportunityAmount?: number;
  converted?: boolean;
  convertedDate?: string;
  convertedContactId?: string;
  convertedOpportunityId?: string;
  assignedUserId?: string;
  createdAt?: string;
  updatedAt?: string;
  fullName?: string;
}

export interface LeadCreateRequest {
  firstName?: string;
  lastName?: string;
  salutation?: string;
  title?: string;
  department?: string;
  email1?: string;
  email2?: string;
  phoneMobile?: string;
  phoneWork?: string;
  phoneHome?: string;
  phoneOther?: string;
  phoneFax?: string;
  primaryAddressStreet?: string;
  primaryAddressCity?: string;
  primaryAddressState?: string;
  primaryAddressPostalcode?: string;
  primaryAddressCountry?: string;
  description?: string;
  leadSource: string;
  status?: string;
  productId?: string;
  accountName?: string;
  accountDescription?: string;
  opportunityName?: string;
  opportunityAmount?: number;
  assignedUserId?: string;
}

export interface LeadConversionRequest {
  accountId?: string;
  accountName?: string;
  opportunityName?: string;
  opportunityAmount?: number;
  createContact?: boolean;
  createOpportunity?: boolean;
}


