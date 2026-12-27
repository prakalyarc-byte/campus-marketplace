export type User = {
  id: number;
  name: string;
  email: string;
  phone: string;
  college: string;
  createdAt: string;
  admin: boolean;
};

export type AuthResponse = {
  token: string | null;
  user: User | null;
  verificationRequired: boolean;
};

export type Category = {
  id: number;
  name: string;
};

export type Item = {
  id: number;
  title: string;
  description: string;
  price: number;
  condition: string;
  status: string;
  createdAt: string;
  sellerId: number;
  sellerName: string;
  sellerCollege: string;
  categoryId: number;
  categoryName: string;
  imageUrls: string[];
};

export type WishlistEntry = {
  id: number;
  createdAt: string;
  item: Item;
};

export type PageResponse<T> = {
  content: T[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
  last: boolean;
};

export type ItemFormValues = {
  title: string;
  description: string;
  price: string;
  condition: string;
  categoryId: string;
  imageUrls: string;
};

export type ProfileFormValues = {
  name: string;
  phone: string;
  college: string;
};
