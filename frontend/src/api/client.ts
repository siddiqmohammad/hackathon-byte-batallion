import axios, { AxiosError, type AxiosRequestConfig } from "axios";
import type { ApiResponse, ErrorResponse } from "../types";

const useProxy = import.meta.env.VITE_USE_PROXY === "true";
export const API_BASE_URL = useProxy
  ? "" // same origin -> Vite dev proxy forwards /api to the backend (no CORS)
  : (import.meta.env.VITE_API_BASE_URL as string) || "http://localhost:8082";

export const TOKEN_KEY = "hackathon_token";
export const USER_KEY = "hackathon_user";

export const tokenStore = {
  get: () => localStorage.getItem(TOKEN_KEY),
  set: (token: string) => localStorage.setItem(TOKEN_KEY, token),
  clear: () => {
    localStorage.removeItem(TOKEN_KEY);
    localStorage.removeItem(USER_KEY);
  },
};

export const api = axios.create({
  baseURL: API_BASE_URL,
  headers: { "Content-Type": "application/json", Accept: "application/json" },
  // Backend sets allowCredentials(true); JWT travels in the Authorization header,
  // so cookies are not required. Flip to true only if you move to cookie auth.
  withCredentials: false,
  timeout: 20000,
});

// Attach the JWT issued by /api/auth/login or /api/auth/register.
api.interceptors.request.use((config) => {
  const token = tokenStore.get();
  if (token) {
    config.headers = config.headers ?? {};
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

export class ApiError extends Error {
  status: number;
  payload?: ErrorResponse;
  constructor(message: string, status: number, payload?: ErrorResponse) {
    super(message);
    this.name = "ApiError";
    this.status = status;
    this.payload = payload;
  }
}

let onUnauthorized: (() => void) | null = null;
export const setUnauthorizedHandler = (fn: () => void) => {
  onUnauthorized = fn;
};

api.interceptors.response.use(
  (response) => response,
  (error: AxiosError<ErrorResponse & Partial<ApiResponse<unknown>>>) => {
    // No response at all => network failure, backend down, or a CORS preflight
    // rejection (the browser hides the real reason).
    if (!error.response) {
      return Promise.reject(
        new ApiError(
          `Cannot reach the API at ${API_BASE_URL || window.location.origin}. ` +
            "Check that the Spring Boot app is running and that this origin is listed in CorsConfig.",
          0,
        ),
      );
    }

    const { status, data } = error.response;
    if (status === 401) {
      tokenStore.clear();
      onUnauthorized?.();
    }

    const message =
      (data && (data.message as string)) ||
      (status === 401
        ? "Session expired. Please sign in again."
        : status === 403
          ? "You do not have permission to perform this action."
          : `Request failed with status ${status}.`);

    return Promise.reject(new ApiError(message, status, data as ErrorResponse));
  },
);

// Every controller wraps its payload in ApiResponse<T>; unwrap it once here.
export async function request<T>(config: AxiosRequestConfig): Promise<T> {
  const res = await api.request<ApiResponse<T>>(config);
  return res.data?.data as T;
}

export const http = {
  get: <T>(url: string, params?: Record<string, unknown>) =>
    request<T>({ method: "GET", url, params }),
  post: <T>(url: string, data?: unknown) => request<T>({ method: "POST", url, data }),
  put: <T>(url: string, data?: unknown) => request<T>({ method: "PUT", url, data }),
  del: <T>(url: string) => request<T>({ method: "DELETE", url }),
};
