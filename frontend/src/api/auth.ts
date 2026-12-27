import api from "./client";
import type { AuthResponse } from "../types";

export const registerUser = async (payload: {
  name: string;
  email: string;
  password: string;
  phone: string;
  college: string;
}) => {
  const { data } = await api.post<AuthResponse>("/auth/register", payload);
  return data;
};

export const loginUser = async (payload: {
  email: string;
  password: string;
}) => {
  const { data } = await api.post<AuthResponse>("/auth/login", payload);
  return data;
};

export const fetchProfile = async () => {
  const { data } = await api.get("/users/me");
  return data;
};

export const updateProfile = async (payload: {
  name: string;
  phone: string;
  college: string;
}) => {
  const { data } = await api.put("/users/me", payload);
  return data;
};
