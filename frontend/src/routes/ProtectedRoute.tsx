import type { ReactNode } from 'react'
import { Navigate } from 'react-router-dom'

import useAuth from '../hooks/useAuth'
import type { Role } from '../types/auth'
import { roleRoutes } from '../utils/roleRoutes'

interface ProtectedRouteProps {
  children: ReactNode
  allowedRoles: Role[]
}

export default function ProtectedRoute({
  children,
  allowedRoles,
}: ProtectedRouteProps) {
  const { user, token } = useAuth()

  if (!user || !token) {
    return <Navigate to="/login" replace />
  }

  if (!allowedRoles.includes(user.role)) {
    return <Navigate to={roleRoutes[user.role]} replace />
  }

  return <>{children}</>
}