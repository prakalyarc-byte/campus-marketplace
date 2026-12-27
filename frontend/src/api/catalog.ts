import api from "./client";
import type { Category, Item, PageResponse, WishlistEntry } from "../types";

export const fetchCategories = async () => {
  const { data } = await api.get<Category[]>("/categories");
  return data;
};

export const searchItems = async (params: {
  title?: string;
  keyword?: string;
  categoryId?: string;
  minPrice?: string;
  maxPrice?: string;
  sort?: string;
  page?: number;
  size?: number;
}) => {
  const { data } = await api.get<PageResponse<Item>>("/items", { params });
  return data;
};

export const fetchItem = async (id: string) => {
  const { data } = await api.get<Item>(`/items/${id}`);
  return data;
};

export const createItem = async (payload: {
  title: string;
  description: string;
  price: string;
  condition: string;
  categoryId: string;
  imageUrls: string[];
}) => {
  const { data } = await api.post<Item>("/items", payload);
  return data;
};

export const updateItem = async (
  id: string,
  payload: {
    title: string;
    description: string;
    price: string;
    condition: string;
    categoryId: string;
    imageUrls: string[];
  },
) => {
  const { data } = await api.put<Item>(`/items/${id}`, payload);
  return data;
};

export const deleteItem = async (id: string) => {
  await api.delete(`/items/${id}`);
};

export const markItemSold = async (id: string) => {
  const { data } = await api.patch<Item>(`/items/${id}/sold`);
  return data;
};

export const fetchMyListings = async (params: {
  sort?: string;
  page?: number;
  size?: number;
}) => {
  const { data } = await api.get<PageResponse<Item>>("/items/me", { params });
  return data;
};

export const fetchWishlist = async () => {
  const { data } = await api.get<WishlistEntry[]>("/wishlist");
  return data;
};

export const addToWishlist = async (itemId: string) => {
  const { data } = await api.post<WishlistEntry>(`/wishlist/${itemId}`);
  return data;
};

export const removeFromWishlist = async (itemId: string) => {
  await api.delete(`/wishlist/${itemId}`);
};
