import type { Role } from '../types/auth'

export const roleRoutes: Record<Role, string> = {
  ADMIN: '/admin',
  DOCTOR: '/doctor',
  RECEPTIONIST: '/receptionist',
  PATIENT: '/patient',
}