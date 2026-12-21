import { useEffect, useState } from 'react'
import type { ReactNode } from 'react'

import { AuthContext } from './AuthContext'
import { loginUser } from '../services/authService'
import type { LoginRequest, User } from '../types/auth'

interface Session {
  user: User
  token: string
  expiresAt: number
}

export default function AuthProvider({
  children,
}: {
  children: ReactNode
}) {
  const [session, setSession] = useState<Session | null>(null)

  async function login(credentials: LoginRequest) {
    const response = await loginUser(credentials)

    setSession({
      user: response.user,
      token: response.accesstoken,
      expiresAt: Date.now() + response.expiresin * 1000,
    })

    return response.user
  }

  function logout() {
    setSession(null)
  }

  useEffect(() => {
    if (!session) return

    const remaining = session.expiresAt - Date.now()

    const timer = window.setTimeout(
      () => setSession(null),
      Math.max(0, remaining),
    )

    return () => window.clearTimeout(timer)
  }, [session])

  return (
    <AuthContext.Provider
      value={{
        user: session?.user ?? null,
        token: session?.token ?? null,
        login,
        logout,
      }}
    >
      {children}
    </AuthContext.Provider>
  )
}