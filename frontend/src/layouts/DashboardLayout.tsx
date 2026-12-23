import { useState } from 'react'
import type { ReactNode } from 'react'
import { useNavigate, useLocation } from 'react-router-dom'
import useAuth from '../hooks/useAuth'

import {
  Activity,
  LayoutDashboard,
  Users,
  Stethoscope,
  Building2,
  CalendarDays,
  ClipboardList,
  Pill,
  Receipt,
  Settings,
  Menu,
  X,
  Sun,
  Moon,
  ChevronRight,
  LogOut,
  UserCircle,
} from 'lucide-react'

const navigation = [
  { name: 'Overview', icon: LayoutDashboard, path: '/admin' },
  { name: 'Patients', icon: Users, path: '/admin/patients' },
  { name: 'Doctors', icon: Stethoscope, path: null },
  { name: 'Departments', icon: Building2, path: null },
  { name: 'Appointments', icon: CalendarDays, path: null },
  { name: 'Medical Records', icon: ClipboardList, path: null },
  { name: 'Prescriptions', icon: Pill, path: null },
  { name: 'Billing', icon: Receipt, path: null },
  { name: 'Settings', icon: Settings, path: null },
]

interface DashboardLayoutProps {
  children: ReactNode
}

export default function DashboardLayout({
  children,
}: DashboardLayoutProps) {
  const [sidebarOpen, setSidebarOpen] = useState(false)
  const [darkMode, setDarkMode] = useState(false)

  const navigate = useNavigate()
  const location = useLocation()
  const { user, logout } = useAuth()

  const currentPage =
    navigation.find(
      (item) => item.path === location.pathname,
    )?.name ?? 'Overview'

  function handleLogout() {
    logout()
    navigate('/login', { replace: true })
  }

  return (
    <div className={darkMode ? 'dark' : ''}>
      <div className="min-h-screen bg-slate-50 text-slate-900 dark:bg-slate-950 dark:text-slate-100">

        {sidebarOpen && (
          <button
            aria-label="Close navigation"
            onClick={() => setSidebarOpen(false)}
            className="fixed inset-0 z-30 bg-black/50 lg:hidden"
          />
        )}

        <aside
          className={`fixed inset-y-0 left-0 z-40 flex w-64 flex-col bg-slate-950 text-white transition-transform duration-300 lg:translate-x-0 ${
            sidebarOpen
              ? 'translate-x-0'
              : '-translate-x-full'
          }`}
        >
          <div className="flex h-20 items-center gap-3 border-b border-slate-800 px-6">
            <div className="rounded-xl bg-teal-500/15 p-3">
              <Activity className="text-teal-400" />
            </div>

            <div>
              <h1 className="text-xl font-bold">
                HMS <span className="text-teal-400">2.0</span>
              </h1>

              <p className="text-xs text-slate-400">
                Healthcare Management
              </p>
            </div>

            <button
              aria-label="Close sidebar"
              onClick={() => setSidebarOpen(false)}
              className="ml-auto lg:hidden"
            >
              <X size={20} />
            </button>
          </div>

          <nav className="flex-1 overflow-y-auto px-4 py-6">
            <p className="mb-4 px-3 text-xs font-semibold tracking-widest text-slate-500">
              WORKSPACE
            </p>

            <div className="space-y-2">
              {navigation.map(({ name, icon: Icon, path }) => {
                const active = location.pathname === path

                return (
                  <button
                    key={name}
                    type="button"
                    disabled={!path}
                    aria-current={active ? 'page' : undefined}
                    onClick={() => {
                      if (path) {
                        navigate(path)
                        setSidebarOpen(false)
                      }
                    }}
                    className={`flex w-full items-center gap-3 rounded-lg px-3 py-3 text-left text-sm transition-colors ${
                      active
                        ? 'bg-teal-500/15 text-teal-400'
                        : path
                          ? 'text-slate-300 hover:bg-slate-800'
                          : 'cursor-not-allowed text-slate-500'
                    }`}
                  >
                    <Icon size={19} />

                    <span>{name}</span>

                    {active && (
                      <ChevronRight
                        size={16}
                        className="ml-auto"
                      />
                    )}
                  </button>
                )
              })}
            </div>
          </nav>

          <div className="border-t border-slate-800 p-5">
            <div className="flex items-center gap-3">
              <div className="rounded-full bg-teal-500/10 p-2">
                <UserCircle
                  size={30}
                  className="text-teal-400"
                />
              </div>

              <div className="min-w-0">
                <p className="truncate text-sm font-semibold">
                  {user?.firstname} {user?.lastname}
                </p>

                <p className="mt-1 text-xs text-slate-400">
                  {user?.role}
                </p>
              </div>
            </div>

            <button
              type="button"
              onClick={handleLogout}
              className="mt-5 flex w-full items-center justify-center gap-2 rounded-xl border border-slate-700 px-4 py-3 text-sm text-slate-300 transition-colors hover:border-red-500/40 hover:bg-red-500/10 hover:text-red-400"
            >
              <LogOut size={18} />
              Sign out
            </button>

            <p className="mt-4 text-center text-xs text-slate-600">
              HMS Development Version 2.0
            </p>
          </div>
        </aside>

        <div className="lg:ml-64">
          <header className="sticky top-0 z-20 flex h-20 items-center justify-between border-b border-slate-200 bg-white px-5 dark:border-slate-800 dark:bg-slate-900 lg:px-8">
            <div className="flex items-center gap-4">
              <button
                aria-label="Open sidebar"
                onClick={() => setSidebarOpen(true)}
                className="lg:hidden"
              >
                <Menu size={24} />
              </button>

              <div>
                <h2 className="text-lg font-semibold">
                  Hospital Workspace
                </h2>

                <p className="text-xs text-slate-500 dark:text-slate-400">
                  {currentPage}
                </p>
              </div>
            </div>

            <div className="flex items-center gap-4">
              <button
                aria-label="Toggle color theme"
                onClick={() => setDarkMode(!darkMode)}
                className="rounded-xl border border-slate-200 p-3 hover:bg-slate-100 dark:border-slate-700 dark:hover:bg-slate-800"
              >
                {darkMode ? (
                  <Sun size={20} />
                ) : (
                  <Moon size={20} />
                )}
              </button>

              <div className="hidden items-center gap-3 border-l border-slate-200 pl-4 dark:border-slate-700 sm:flex">
                <div className="flex h-10 w-10 items-center justify-center rounded-full bg-teal-500/10 font-semibold text-teal-600">
                  {user?.firstname.charAt(0)}
                  {user?.lastname.charAt(0)}
                </div>

                <div>
                  <p className="text-sm font-semibold">
                    {user?.firstname} {user?.lastname}
                  </p>

                  <p className="text-xs text-slate-500">
                    Administrator
                  </p>
                </div>
              </div>
            </div>
          </header>

          <main className="p-5 lg:p-8">
            {children}
          </main>
        </div>
      </div>
    </div>
  )
}