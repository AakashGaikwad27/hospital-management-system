export type Role =
  | 'ADMIN'
  | 'DOCTOR'
  | 'RECEPTIONIST'
  | 'PATIENT'

export interface ApiResponse<T> {
  status: number
  success: boolean
  message: string
  timestamp: string
  data: T
}

export interface User {
  id: number
  firstname: string
  lastname: string
  email: string
  mobile: string
  role: Role
  status: string
  emailverified: boolean
  lastlogin: string | null
  createdat: string
}

export interface LoginRequest {
  email: string
  password: string
}

export interface AuthResponse {
  accesstoken: string
  tokentype: string
  expiresin: number
  user: User
}