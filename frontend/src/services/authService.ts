import api from '../api/client'

import type {
  ApiResponse,
  AuthResponse,
  LoginRequest,
  User,
} from '../types/auth'

export async function loginUser(credentials: LoginRequest) {
  const response = await api.post<ApiResponse<AuthResponse>>(
    '/auth/login',
    credentials,
  )

  return response.data.data
}

export async function getCurrentUser(token: string) {
  const response = await api.get<ApiResponse<User>>('/user/me', {
    headers: {
      Authorization: `Bearer ${token}`,
    },
  })

  return response.data.data
}