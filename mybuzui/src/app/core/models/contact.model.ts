export interface Contact {
  id?: string;
  firstName: string;
  lastName: string;
  salutation?: string;
  title?: string;
  department?: string;
  accountId?: string;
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
  altAddressStreet?: string;
  altAddressCity?: string;
  altAddressState?: string;
  altAddressPostalcode?: string;
  altAddressCountry?: string;
  description?: string;
  leadSource?: string;
  birthdate?: string;
  assistant?: string;
  assistantPhone?: string;
  reportsToId?: string;
  assignedUserId?: string;
  createdAt?: string;
  updatedAt?: string;
  fullName?: string;
}

export interface ContactCreateRequest {
  firstName: string;
  lastName: string;
  salutation?: string;
  title?: string;
  department?: string;
  accountId?: string;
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
  altAddressStreet?: string;
  altAddressCity?: string;
  altAddressState?: string;
  altAddressPostalcode?: string;
  altAddressCountry?: string;
  description?: string;
  leadSource?: string;
  birthdate?: string;
  assistant?: string;
  assistantPhone?: string;
  reportsToId?: string;
  assignedUserId?: string;
}


