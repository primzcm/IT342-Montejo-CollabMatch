import { apiRequest } from "../../shared/api/client";

export function fetchProjects(token) {
  return apiRequest("/api/v1/projects", {
    token
  });
}

export function createProject(token, data) {
  return apiRequest("/api/v1/projects", {
    method: "POST",
    token,
    body: data
  });
}

export function requestJoinProject(token, projectId, data) {
  return apiRequest(`/api/v1/projects/${projectId}/requests`, {
    method: "POST",
    token,
    body: data
  });
}
