import api from '../api/client'
import type { ApiResponse, User } from '../types/auth'

export async function getUsers(
  token: string,
  signal?: AbortSignal,
) {
  const response = await api.get<ApiResponse<User[]>>(
    '/user/all',
    {
      headers: {
        Authorization: `Bearer ${token}`,
      },
      signal,
    },
  )

  return response.data.data
}