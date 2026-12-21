import axios from 'axios'
import { useState } from 'react'
import type { FormEvent } from 'react'
import { Navigate, useNavigate } from 'react-router-dom'
import useAuth from '../../hooks/useAuth'
import { roleRoutes } from '../../utils/roleRoutes'
import {
  Activity,
  Mail,
  LockKeyhole,
  Eye,
  EyeOff,
  ShieldCheck,
  ArrowRight,
  LoaderCircle,
} from 'lucide-react'

export default function LoginPage() {
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [showPassword, setShowPassword] = useState(false)
  const [message, setMessage] = useState('')
  const [loading, setLoading] = useState(false)

  const { login, user } = useAuth()
  const navigate = useNavigate()

  async function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()

    if (loading) return

    setMessage('')
    setLoading(true)

    try {
      const authenticatedUser = await login({
        email: email.trim(),
        password,
      })

      setPassword('')

      navigate(roleRoutes[authenticatedUser.role], {
        replace: true,
      })
    } catch (error) {
      if (axios.isAxiosError(error)) {
        if (error.response?.status === 429) {
          setMessage(
            'Too many login attempts. Please try again later.',
          )
        } else if (error.response?.status === 401) {
          setMessage(
            'Invalid credentials or account unavailable.',
          )
        } else if (error.response?.status === 403) {
          setMessage(
            'Access denied. Please contact your administrator.',
          )
        } else if (error.response?.status === 400) {
          setMessage('Please check your email and password.')
        } else {
          setMessage('Unable to connect. Please try again.')
        }
      } else {
        setMessage('An unexpected error occurred.')
      }
    } finally {
      setLoading(false)
    }
  }

  if (user) {
    return <Navigate to={roleRoutes[user.role]} replace />
  }

  return (
    <main className="grid min-h-screen bg-white lg:grid-cols-2">
      <section className="hidden flex-col justify-between bg-slate-950 p-12 text-white lg:flex">
        <div className="flex items-center gap-3">
          <div className="rounded-xl bg-teal-500/15 p-3">
            <Activity size={30} className="text-teal-400" />
          </div>

          <h1 className="text-2xl font-bold">
            HMS <span className="text-teal-400">2.0</span>
          </h1>
        </div>

        <div className="max-w-lg">
          <p className="mb-5 text-sm font-semibold tracking-widest text-teal-400">
            HEALTHCARE MANAGEMENT PLATFORM
          </p>

          <h2 className="text-5xl font-bold leading-tight">
            Better healthcare.
            <br />
            Smarter management.
          </h2>

          <p className="mt-6 text-lg leading-relaxed text-slate-400">
            A centralized workspace for hospital administration,
            doctors, receptionists and patients.
          </p>

          <div className="mt-10 flex items-center gap-3 text-slate-300">
            <ShieldCheck className="text-teal-400" />
            Role-based healthcare management
          </div>
        </div>

        <p className="text-sm text-slate-500">
          HMS 2.0 · Hospital Management System
        </p>
      </section>

      <section className="flex items-center justify-center p-6 sm:p-12">
        <div className="w-full max-w-md">
          <div className="mb-8 flex items-center gap-3 lg:hidden">
            <Activity className="text-teal-600" />
            <span className="text-xl font-bold">HMS 2.0</span>
          </div>

          <h2 className="text-3xl font-bold text-slate-900">
            Welcome back
          </h2>

          <p className="mt-2 text-slate-500">
            Sign in to your hospital workspace.
          </p>

          <form
            onSubmit={handleSubmit}
            className="mt-8 space-y-6"
            aria-busy={loading}
          >
            <div>
              <label
                htmlFor="email"
                className="mb-2 block text-sm font-medium"
              >
                Email address
              </label>

              <div className="relative">
                <Mail
                  size={19}
                  className="absolute left-4 top-4 text-slate-400"
                />

                <input
                  id="email"
                  type="email"
                  value={email}
                  onChange={(event) => setEmail(event.target.value)}
                  placeholder="Enter your email"
                  autoComplete="username"
                  required
                  disabled={loading}
                  className="w-full rounded-xl border border-slate-200 py-4 pl-12 pr-4 outline-none focus:border-teal-500 focus:ring-2 focus:ring-teal-500/20 disabled:opacity-60"
                />
              </div>
            </div>

            <div>
              <label
                htmlFor="password"
                className="mb-2 block text-sm font-medium"
              >
                Password
              </label>

              <div className="relative">
                <LockKeyhole
                  size={19}
                  className="absolute left-4 top-4 text-slate-400"
                />

                <input
                  id="password"
                  type={showPassword ? 'text' : 'password'}
                  value={password}
                  onChange={(event) => setPassword(event.target.value)}
                  placeholder="Enter your password"
                  autoComplete="current-password"
                  required
                  disabled={loading}
                  className="w-full rounded-xl border border-slate-200 py-4 pl-12 pr-12 outline-none focus:border-teal-500 focus:ring-2 focus:ring-teal-500/20 disabled:opacity-60"
                />

                <button
                  type="button"
                  aria-label={
                    showPassword ? 'Hide password' : 'Show password'
                  }
                  onClick={() => setShowPassword(!showPassword)}
                  disabled={loading}
                  className="absolute right-4 top-4 text-slate-400"
                >
                  {showPassword ? (
                    <EyeOff size={20} />
                  ) : (
                    <Eye size={20} />
                  )}
                </button>
              </div>
            </div>

            {message && (
              <p
                role="alert"
                className="rounded-lg border border-red-200 bg-red-50 p-3 text-sm text-red-700"
              >
                {message}
              </p>
            )}

            <button
              type="submit"
              disabled={loading}
              className="flex w-full items-center justify-center gap-3 rounded-xl bg-teal-600 py-4 font-semibold text-white transition-colors hover:bg-teal-700 disabled:cursor-not-allowed disabled:opacity-60"
            >
              {loading ? (
                <>
                  <LoaderCircle size={20} className="animate-spin" />
                  Signing in...
                </>
              ) : (
                <>
                  Sign in
                  <ArrowRight size={20} />
                </>
              )}
            </button>
          </form>

          <p className="mt-8 text-center text-xs text-slate-400">
            Authorized hospital users only
          </p>
        </div>
      </section>
    </main>
  )
}