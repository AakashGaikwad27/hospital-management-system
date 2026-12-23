import {
  BrowserRouter,
  Routes,
  Route,
  Navigate,
  Outlet,
} from 'react-router-dom'

import AuthProvider from './context/AuthProvider'
import ProtectedRoute from './routes/ProtectedRoute'
import LoginPage from './pages/auth/LoginPage'
import DashboardLayout from './layouts/DashboardLayout'
import AdminDashboard from './pages/admin/AdminDashboard'
import PatientManagement from './pages/admin/PatientManagement'
import useAuth from './hooks/useAuth'

function WorkspacePreview({ title }: { title: string }) {
  const { user, logout } = useAuth()

  return (
    <main className="flex min-h-screen items-center justify-center bg-slate-50 p-6">
      <div className="w-full max-w-lg rounded-2xl border border-slate-200 bg-white p-8 shadow-sm">
        <p className="text-sm font-semibold text-teal-600">
          HMS 2.0
        </p>

        <h1 className="mt-4 text-3xl font-bold">
          {title}
        </h1>

        <p className="mt-3 text-slate-600">
          Welcome, {user?.firstname} {user?.lastname}
        </p>

        <p className="mt-4 text-sm text-slate-500">
          Your dashboard is currently under development.
        </p>

        <button
          onClick={logout}
          className="mt-8 rounded-xl bg-slate-950 px-6 py-3 text-white"
        >
          Sign out
        </button>
      </div>
    </main>
  )
}

function AdminWorkspace() {
  return (
    <ProtectedRoute allowedRoles={['ADMIN']}>
      <DashboardLayout>
        <Outlet />
      </DashboardLayout>
    </ProtectedRoute>
  )
}

function App() {
  return (
    <AuthProvider>
      <BrowserRouter>
        <Routes>
          <Route
            path="/"
            element={<Navigate to="/login" replace />}
          />

          <Route
            path="/login"
            element={<LoginPage />}
          />

          <Route
            path="/admin"
            element={<AdminWorkspace />}
          >
            <Route
              index
              element={<AdminDashboard />}
            />

            <Route
              path="patients"
              element={<PatientManagement />}
            />
          </Route>

          <Route
            path="/doctor"
            element={
              <ProtectedRoute allowedRoles={['DOCTOR']}>
                <WorkspacePreview title="Doctor Dashboard" />
              </ProtectedRoute>
            }
          />

          <Route
            path="/receptionist"
            element={
              <ProtectedRoute allowedRoles={['RECEPTIONIST']}>
                <WorkspacePreview title="Receptionist Dashboard" />
              </ProtectedRoute>
            }
          />

          <Route
            path="/patient"
            element={
              <ProtectedRoute allowedRoles={['PATIENT']}>
                <WorkspacePreview title="Patient Dashboard" />
              </ProtectedRoute>
            }
          />

          <Route
            path="*"
            element={<Navigate to="/login" replace />}
          />
        </Routes>
      </BrowserRouter>
    </AuthProvider>
  )
}

export default App