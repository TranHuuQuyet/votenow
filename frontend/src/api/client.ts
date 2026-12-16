import type { ApiErrorPayload } from './types';

export const API_BASE_URL = (import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080').replace(/\/+$/, '');
export const MAILPIT_URL = import.meta.env.VITE_MAILPIT_URL || 'http://localhost:8025';
const TOKEN_STORAGE_KEY = 'votenow_access_token';

export class ApiClientError extends Error {
  status: number;
  code: string;
  fieldErrors: Record<string, string>;

  constructor(payload: ApiErrorPayload) {
    super(payload.message || 'Request failed');
    this.name = 'ApiClientError';
    this.status = payload.status;
    this.code = payload.code || 'ERROR';
    this.fieldErrors = payload.fieldErrors || {};
  }
}

export function getStoredToken(): string | null {
  return localStorage.getItem(TOKEN_STORAGE_KEY);
}

export function setStoredToken(token: string | null): void {
  if (token) {
    localStorage.setItem(TOKEN_STORAGE_KEY, token);
  } else {
    localStorage.removeItem(TOKEN_STORAGE_KEY);
  }
}

export async function apiRequest<T>(path: string, options: RequestInit = {}): Promise<T> {
  const token = getStoredToken();
  const headers = new Headers(options.headers || {});
  if (!headers.has('Accept')) {
    headers.set('Accept', 'application/json');
  }
  if (options.body && !headers.has('Content-Type')) {
    headers.set('Content-Type', 'application/json');
  }
  if (token && !headers.has('Authorization')) {
    headers.set('Authorization', `Bearer ${token}`);
  }

  let response: Response;
  try {
    response = await fetch(`${API_BASE_URL}${path}`, {
      ...options,
      headers,
    });
  } catch {
    throw new ApiClientError({
      timestamp: new Date().toISOString(),
      status: 0,
      code: 'NETWORK_ERROR',
      message: `Cannot reach backend at ${API_BASE_URL}. Confirm the Java backend is running.`,
      fieldErrors: {},
    });
  }

  if (response.status === 204) {
    return undefined as T;
  }

  const contentType = response.headers.get('content-type') || '';
  const data = contentType.includes('application/json') ? await response.json() : null;

  if (!response.ok) {
    if (data && typeof data === 'object' && 'message' in data) {
      throw new ApiClientError(data as ApiErrorPayload);
    }
    throw new ApiClientError({
      timestamp: new Date().toISOString(),
      status: response.status,
      code: `HTTP_${response.status}`,
      message: `Request failed with status ${response.status}`,
      fieldErrors: {},
    });
  }

  return data as T;
}
