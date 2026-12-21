import { createContext } from 'react'
import type { LoginRequest, User } from '../types/auth'

export interface AuthContextValue {
  user: User | null
  token: string | null
  login: (credentials: LoginRequest) => Promise<User>
  logout: () => void
}

export const AuthContext =
  createContext<AuthContextValue | undefined>(undefined)