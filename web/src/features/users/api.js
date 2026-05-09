import { apiRequest } from "../../shared/api/client";

export function fetchCurrentUser(token) {
  return apiRequest("/api/v1/user/me", {
    token
  });
}
