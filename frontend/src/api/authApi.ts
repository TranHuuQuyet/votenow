import { apiRequest } from './client';
import type { LoginResponse, UserProfile } from './types';

export const authApi = {
  register: (payload: { email: string; password: string; displayName?: string }) =>
    apiRequest<{ message: string }>('/api/v1/auth/register', {
      method: 'POST',
      body: JSON.stringify(payload),
    }),

  verifyEmail: (token: string) =>
    apiRequest<{ message: string }>('/api/v1/auth/verify-email', {
      method: 'POST',
      body: JSON.stringify({ token }),
    }),

  resendVerification: (email: string) =>
    apiRequest<{ message: string }>('/api/v1/auth/resend-verification', {
      method: 'POST',
      body: JSON.stringify({ email }),
    }),

  login: (payload: { email: string; password: string }) =>
    apiRequest<LoginResponse>('/api/v1/auth/login', {
      method: 'POST',
      body: JSON.stringify(payload),
    }),

  logout: () =>
    apiRequest<{ message: string }>('/api/v1/auth/logout', {
      method: 'POST',
    }),

  me: () => apiRequest<UserProfile>('/api/v1/auth/me'),

  updateProfile: (displayName: string) =>
    apiRequest<UserProfile>('/api/v1/auth/me', {
      method: 'PATCH',
      body: JSON.stringify({ displayName }),
    }),

  changePassword: (payload: { currentPassword: string; newPassword: string }) =>
    apiRequest<{ message: string }>('/api/v1/auth/change-password', {
      method: 'POST',
      body: JSON.stringify(payload),
    }),
};
