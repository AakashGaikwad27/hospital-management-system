import {
  Users,
  Stethoscope,
  CalendarDays,
  IndianRupee,
  Activity,
  Database,
} from 'lucide-react'

import StatCard from '../../components/dashboard/StatCard'

export default function AdminDashboard() {
  return (
    <div className="space-y-8">
      <section className="rounded-2xl bg-slate-950 p-8 text-white">
        <div className="flex items-center gap-2 text-sm text-teal-400">
          <Activity size={18} />
          Hospital Management Platform
        </div>

        <h1 className="mt-4 text-3xl font-bold">
          Admin Dashboard
        </h1>

        <p className="mt-3 text-slate-400">
          Manage hospital operations from one centralized workspace.
        </p>

        <div className="mt-6 inline-flex rounded-full border border-teal-500/30 bg-teal-500/10 px-4 py-2 text-xs text-teal-400">
          Frontend Preview
        </div>
      </section>

      <section className="grid grid-cols-1 gap-5 sm:grid-cols-2 xl:grid-cols-4">
        <StatCard
          title="Total Patients"
          value="—"
          description="Registered patients"
          icon={Users}
        />

        <StatCard
          title="Total Doctors"
          value="—"
          description="Hospital medical staff"
          icon={Stethoscope}
        />

        <StatCard
          title="Appointments"
          value="—"
          description="Today's appointments"
          icon={CalendarDays}
        />

        <StatCard
          title="Revenue"
          value="—"
          description="Today's net revenue"
          icon={IndianRupee}
        />
      </section>

      <section className="grid gap-6 xl:grid-cols-3">
        <div className="rounded-2xl border border-slate-200 bg-white p-6 dark:border-slate-800 dark:bg-slate-900 xl:col-span-2">
          <h2 className="text-lg font-semibold">
            Appointment Overview
          </h2>

          <div className="flex h-64 flex-col items-center justify-center text-slate-500">
            <CalendarDays size={40} />
            <p className="mt-4 text-sm">
              Appointment data will appear after API integration.
            </p>
          </div>
        </div>

        <div className="rounded-2xl border border-slate-200 bg-white p-6 dark:border-slate-800 dark:bg-slate-900">
          <h2 className="text-lg font-semibold">
            System Integration
          </h2>

          <div className="mt-6 space-y-5">
            <div className="flex items-center gap-3">
              <Activity className="text-teal-500" />
              <div>
                <p className="text-sm font-medium">React Frontend</p>
                <p className="text-xs text-teal-600 dark:text-teal-400">
                  Running
                </p>
              </div>
            </div>

            <div className="flex items-center gap-3">
              <Database className="text-amber-500" />
              <div>
                <p className="text-sm font-medium">Spring Boot API</p>
                <p className="text-xs text-amber-600 dark:text-amber-400">
                  Integration pending
                </p>
              </div>
            </div>
          </div>
        </div>
      </section>
    </div>
  )
}