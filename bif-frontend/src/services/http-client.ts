import { ApiError } from '../dtos/problem-details.dto';
import type { ProblemDetailsDTO } from '../dtos/problem-details.dto';

const BASE_URL = import.meta.env.VITE_API_BASE_URL as string;

function getToken(): string | null {
  return localStorage.getItem('blogif_token');
}

async function handleResponse<T>(response: Response): Promise<T> {
  if (response.status === 204) {
    return undefined as T;
  }

  const contentType = response.headers.get('content-type') ?? '';

  if (!response.ok) {
    if (contentType.includes('application/problem+json') || contentType.includes('application/json')) {
      const problem = (await response.json()) as ProblemDetailsDTO;
      throw new ApiError(problem);
    }
    throw new ApiError({
      type: `https://httpstatuses.com/${response.status}`,
      title: response.statusText,
      status: response.status,
      detail: `Erro HTTP ${response.status}: ${response.statusText}`,
      instance: response.url,
    });
  }

  if (contentType.includes('application/json')) {
    return (await response.json()) as T;
  }

  return undefined as T;
}

function buildHeaders(authenticated: boolean, hasBody: boolean): HeadersInit {
  const headers: Record<string, string> = {};
  if (hasBody) {
    headers['Content-Type'] = 'application/json';
  }
  if (authenticated) {
    const token = getToken();
    if (token) {
      headers['Authorization'] = `Bearer ${token}`;
    }
  }
  return headers;
}

export const httpClient = {
  async get<T>(path: string, authenticated = false): Promise<T> {
    const response = await fetch(`${BASE_URL}${path}`, {
      method: 'GET',
      headers: buildHeaders(authenticated, false),
    });
    return handleResponse<T>(response);
  },

  async post<T>(path: string, body?: string, authenticated = false): Promise<T> {
    const response = await fetch(`${BASE_URL}${path}`, {
      method: 'POST',
      headers: buildHeaders(authenticated, body !== undefined),
      body,
    });
    return handleResponse<T>(response);
  },

  async put<T>(path: string, body: string, authenticated = false): Promise<T> {
    const response = await fetch(`${BASE_URL}${path}`, {
      method: 'PUT',
      headers: buildHeaders(authenticated, true),
      body,
    });
    return handleResponse<T>(response);
  },

  async patch<T>(path: string, authenticated = false): Promise<T> {
    const response = await fetch(`${BASE_URL}${path}`, {
      method: 'PATCH',
      headers: buildHeaders(authenticated, false),
    });
    return handleResponse<T>(response);
  },

  async delete(path: string, authenticated = false): Promise<void> {
    const response = await fetch(`${BASE_URL}${path}`, {
      method: 'DELETE',
      headers: buildHeaders(authenticated, false),
    });
    await handleResponse<void>(response);
  },
};
