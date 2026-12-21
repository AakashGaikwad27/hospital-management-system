import { useQuery } from '@tanstack/react-query'
import useAuth from './useAuth'

import {
  getPatientCount,
  getDoctorCount,
  getDepartmentStatistics,
  getAppointmentStatistics,
  getBillingStatistics,
  getHospitalDate,
} from '../services/dashboardService'

export function useAdminDashboard() {
  const { token, user } = useAuth()

  const enabled = Boolean(token && user?.role === 'ADMIN')
  const date = getHospitalDate()

  const patients = useQuery({
    queryKey: ['admin-dashboard', user?.id, 'patients'],
    queryFn: ({ signal }) => getPatientCount(token!, signal),
    enabled,
    gcTime: 0,
  })

  const doctors = useQuery({
    queryKey: ['admin-dashboard', user?.id, 'doctors'],
    queryFn: ({ signal }) => getDoctorCount(token!, signal),
    enabled,
    gcTime: 0,
  })

  const departments = useQuery({
    queryKey: ['admin-dashboard', user?.id, 'departments'],
    queryFn: ({ signal }) =>
      getDepartmentStatistics(token!, signal),
    enabled,
    gcTime: 0,
  })

  const appointments = useQuery({
    queryKey: ['admin-dashboard', user?.id, 'appointments', date],
    queryFn: ({ signal }) =>
      getAppointmentStatistics(token!, date, signal),
    enabled,
    gcTime: 0,
  })

  const billing = useQuery({
    queryKey: ['admin-dashboard', user?.id, 'billing', date],
    queryFn: ({ signal }) =>
      getBillingStatistics(token!, date, signal),
    enabled,
    gcTime: 0,
  })

  const queries = [
    patients,
    doctors,
    departments,
    appointments,
    billing,
  ]

  const isLoading = queries.some((query) => query.isLoading)
  const isFetching = queries.some((query) => query.isFetching)
  const isError = queries.some((query) => query.isError)

  async function refresh() {
    await Promise.all(queries.map((query) => query.refetch()))
  }

  return {
    date,
    patients,
    doctors,
    departments,
    appointments,
    billing,
    isLoading,
    isFetching,
    isError,
    refresh,
  }
}