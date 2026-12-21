import {
  Users,
  Stethoscope,
  CalendarDays,
  IndianRupee,
  Activity,
  RefreshCw,
  AlertCircle,
  Building2,
  LoaderCircle,
  Wallet,
  Receipt,
} from 'lucide-react'

import {
  BarChart,
  Bar,
  XAxis,
  YAxis,
  Tooltip,
  ResponsiveContainer,
  CartesianGrid,
} from 'recharts'

import StatCard from '../../components/dashboard/StatCard'
import { useAdminDashboard } from '../../hooks/useAdminDashboard'
import useAuth from '../../hooks/useAuth'

const numberFormat = new Intl.NumberFormat('en-IN')

const currencyFormat = new Intl.NumberFormat('en-IN', {
  style: 'currency',
  currency: 'INR',
  maximumFractionDigits: 2,
})

function formatNumber(value: number | undefined) {
  return value === undefined ? '—' : numberFormat.format(value)
}

function formatCurrency(value: number | undefined) {
  return value === undefined ? '—' : currencyFormat.format(value)
}

export default function AdminDashboard() {
  const { user } = useAuth()

  const {
    date,
    patients,
    doctors,
    appointments,
    billing,
    departments,
    isLoading,
    isFetching,
    isError,
    refresh,
  } = useAdminDashboard()

  const appointmentData = appointments.data

  const totalAppointments = appointmentData
    ? Object.values(appointmentData).reduce(
        (total, count) => total + count,
        0,
      )
    : undefined

  const chartData = appointmentData
    ? [
        { name: 'Pending', count: appointmentData.PENDING },
        { name: 'Confirmed', count: appointmentData.CONFIRMED },
        { name: 'Checked In', count: appointmentData.CHECKED_IN },
        { name: 'In Progress', count: appointmentData.IN_PROGRESS },
        { name: 'Completed', count: appointmentData.COMPLETED },
        { name: 'Cancelled', count: appointmentData.CANCELLED },
        { name: 'No Show', count: appointmentData.NO_SHOW },
      ]
    : []

  const departmentData = departments.data

  const departmentRows = [
    {
      label: 'Total Departments',
      value: departmentData?.totalDepartments,
    },
    {
      label: 'Active',
      value: departmentData?.activeDepartments,
    },
    {
      label: 'Inactive',
      value: departmentData?.inactiveDepartments,
    },
    {
      label: 'Under Maintenance',
      value: departmentData?.underMaintenanceDepartments,
    },
    {
      label: 'Closed',
      value: departmentData?.closedDepartments,
    },
    {
      label: 'With Department Head',
      value: departmentData?.departmentsWithHead,
    },
    {
      label: 'Without Department Head',
      value: departmentData?.departmentsWithoutHead,
    },
  ]

  const panelClass =
    'rounded-2xl border border-slate-200 bg-white p-6 shadow-sm dark:border-slate-800 dark:bg-slate-900'

  return (
    <div className="space-y-8">
      <section className="rounded-2xl bg-slate-950 p-8 text-white">
        <div className="flex flex-wrap items-center justify-between gap-4">
          <div className="flex items-center gap-2 text-sm text-teal-400">
            <Activity size={18} />
            Hospital Management Platform
          </div>

          <button
            type="button"
            disabled={isFetching}
            onClick={() => void refresh()}
            className="flex items-center gap-2 rounded-xl border border-slate-700 px-4 py-2 text-sm hover:bg-slate-800 disabled:opacity-50"
          >
            <RefreshCw
              size={16}
              className={isFetching ? 'animate-spin' : ''}
            />
            Refresh
          </button>
        </div>

        <h1 className="mt-4 text-3xl font-bold">
          Admin Dashboard
        </h1>

        <p className="mt-3 text-slate-400">
          Welcome, {user?.firstname}. Monitor hospital operations
          from one centralized workspace.
        </p>

        <div className="mt-6 flex flex-wrap items-center gap-3">
          <span className="rounded-full border border-teal-500/30 bg-teal-500/10 px-4 py-2 text-xs text-teal-400">
            {date} · IST
          </span>

          <span
            className={`rounded-full px-4 py-2 text-xs ${
              isError
                ? 'bg-amber-500/10 text-amber-400'
                : 'bg-teal-500/10 text-teal-400'
            }`}
          >
            {isLoading
              ? 'Connecting to API'
              : isError
                ? 'Some data unavailable'
                : 'Live Hospital Data'}
          </span>
        </div>
      </section>

      {isError && (
        <div
          role="alert"
          className="flex items-center gap-3 rounded-xl border border-red-200 bg-red-50 p-4 text-sm text-red-700 dark:border-red-900 dark:bg-red-950/30 dark:text-red-400"
        >
          <AlertCircle size={20} />
          Some hospital statistics could not be loaded.
          Check the backend connection and refresh.
        </div>
      )}

      <section className="grid grid-cols-1 gap-5 sm:grid-cols-2 xl:grid-cols-4">
        <StatCard
          title="Total Patients"
          value={
            patients.isLoading
              ? 'Loading...'
              : formatNumber(patients.data)
          }
          description="Registered patient profiles"
          icon={Users}
        />

        <StatCard
          title="Total Doctors"
          value={
            doctors.isLoading
              ? 'Loading...'
              : formatNumber(doctors.data)
          }
          description="Hospital medical staff"
          icon={Stethoscope}
        />

        <StatCard
          title="Appointments"
          value={
            appointments.isLoading
              ? 'Loading...'
              : formatNumber(totalAppointments)
          }
          description="Today's appointments across all statuses"
          icon={CalendarDays}
        />

        <StatCard
          title="Revenue"
          value={
            billing.isLoading
              ? 'Loading...'
              : formatCurrency(billing.data?.netRevenue)
          }
          description="Today's payments minus refunds"
          icon={IndianRupee}
        />
      </section>

      <section className="grid gap-6 xl:grid-cols-3">
        <div className={`${panelClass} xl:col-span-2`}>
          <h2 className="text-lg font-semibold">
            Appointment Overview
          </h2>

          <p className="mt-1 text-sm text-slate-500">
            Today's appointment status distribution
          </p>

          {appointments.isLoading ? (
            <div className="flex h-72 items-center justify-center">
              <LoaderCircle className="animate-spin text-teal-500" />
            </div>
          ) : appointments.isError ? (
            <div className="flex h-72 items-center justify-center text-sm text-red-500">
              Unable to load appointments.
            </div>
          ) : totalAppointments === 0 ? (
            <div className="flex h-72 flex-col items-center justify-center text-slate-500">
              <CalendarDays size={40} />
              <p className="mt-4 text-sm">
                No appointments scheduled for today.
              </p>
            </div>
          ) : (
            <div className="mt-6 h-72 w-full">
              <ResponsiveContainer width="100%" height="100%">
                <BarChart data={chartData}>
                  <CartesianGrid
                    strokeDasharray="3 3"
                    vertical={false}
                    strokeOpacity={0.2}
                  />

                  <XAxis
                    dataKey="name"
                    tick={{ fontSize: 10 }}
                    interval={0}
                    angle={-20}
                    textAnchor="end"
                    height={60}
                  />

                  <YAxis allowDecimals={false} />

                  <Tooltip
                    contentStyle={{
                      borderRadius: '12px',
                      backgroundColor: '#ffffff',
                      color: '#0f172a',
                    }}
                  />

                  <Bar
                    dataKey="count"
                    name="Appointments"
                    fill="#14b8a6"
                    radius={[6, 6, 0, 0]}
                  />
                </BarChart>
              </ResponsiveContainer>
            </div>
          )}
        </div>

        <div className={panelClass}>
          <div className="flex items-center gap-3">
            <Building2 className="text-teal-500" />
            <h2 className="text-lg font-semibold">
              Department Overview
            </h2>
          </div>

          <div className="mt-6 space-y-4">
            {departmentRows.map((row) => (
              <div
                key={row.label}
                className="flex items-center justify-between border-b border-slate-100 pb-3 dark:border-slate-800"
              >
                <span className="text-sm text-slate-500 dark:text-slate-400">
                  {row.label}
                </span>

                <span className="font-semibold">
                  {formatNumber(row.value)}
                </span>
              </div>
            ))}
          </div>
        </div>
      </section>

      <section>
        <h2 className="mb-4 text-lg font-semibold">
          Financial Overview
        </h2>

        <div className="grid gap-5 sm:grid-cols-2 xl:grid-cols-4">
          <StatCard
            title="Gross Payments"
            value={formatCurrency(billing.data?.grossPayments)}
            description="Payments received today"
            icon={Wallet}
          />

          <StatCard
            title="Refunds"
            value={formatCurrency(billing.data?.refunds)}
            description="Refunds recorded today"
            icon={RefreshCw}
          />

          <StatCard
            title="Outstanding Balance"
            value={formatCurrency(billing.data?.outstandingBalance)}
            description="Total pending invoice balance"
            icon={IndianRupee}
          />

          <StatCard
            title="Invoices"
            value={formatNumber(billing.data?.invoiceCount)}
            description="Invoices counted for today's date range"
            icon={Receipt}
          />
        </div>
      </section>
    </div>
  )
}