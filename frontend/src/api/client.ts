import axios from "axios";
import { notify } from "../components/Notice";

const api = axios.create({
  baseURL: import.meta.env.VITE_API_URL || "/api",
});

api.interceptors.request.use((config) => {
  const token = localStorage.getItem("campus-marketplace-token");
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

api.interceptors.response.use(
  (response) => response,
  (error) => {
    const body = error.response?.data;
    const details = body?.details
      ?.map(
        (d: { field: string; message: string }) => `${d.field}: ${d.message}`,
      )
      .join("; ");
    notify(details || body?.message || "Unable to connect. Please try again.");
    if (
      error.response?.status === 401 &&
      !error.config?.url?.startsWith("/auth")
    ) {
      localStorage.removeItem("campus-marketplace-token");
      window.dispatchEvent(new Event("session-expired"));
    }
    return Promise.reject(error);
  },
);
export default api;
