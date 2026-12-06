import axios from "axios";

export const api = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL,
  headers: {
    "Content-Type": "application/json"
  },
  timeout: 15000
});

api.interceptors.request.use((config) => {
  const token = localStorage.getItem("vertex_access_token");

  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }

  return config;
});

api.interceptors.response.use(
  (response) => response,
  (error) => {
    const status = error.response?.status;
    const requestUrl = String(error.config?.url ?? "");

    const isPublicAuthRequest =
      requestUrl.includes("/auth/login") ||
      requestUrl.includes("/users/register");

    if (status === 401 && !isPublicAuthRequest) {
      localStorage.removeItem("vertex_access_token");

      if (window.location.pathname !== "/login") {
        window.location.assign("/login");
      }
    }

    return Promise.reject(error);
  }
);
