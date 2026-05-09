import { apiRequest } from "../../shared/api/client";

export function registerUser(data) {
  return apiRequest("/api/v1/auth/register", {
    method: "POST",
    body: data
  });
}

export function loginUser(data) {
  return apiRequest("/api/v1/auth/login", {
    method: "POST",
    body: data
  });
}

export function logoutUser({ accessToken, refreshToken }) {
  return apiRequest("/api/v1/auth/logout", {
    method: "POST",
    token: accessToken,
    body: { refreshToken }
  });
}
