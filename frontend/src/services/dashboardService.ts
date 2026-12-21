import axios from 'axios'
import type { ApiResponse } from '../types/auth'
import type {
  AppointmentStatistics,
  BillingStatistics,
  DepartmentStatistics,
} from '../types/dashboard'

async function getData<T>(
  endpoint: string,
  token: string,
  signal?: AbortSignal,
  params?: Record<string, string>,
) {
  const response = await axios.get<ApiResponse<T>>(
    `/api${endpoint}`,
    {
      headers: {
        Authorization: `Bearer ${token}`,
      },
      timeout: 15000,
      signal,
      params,
    },
  )

  return response.data.data
}

export function getHospitalDate(): string {
  const parts = new Intl.DateTimeFormat('en-GB', {
    timeZone: 'Asia/Kolkata',
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
  }).formatToParts(new Date())

  const year = parts.find((part) => part.type === 'year')?.value
  const month = parts.find((part) => part.type === 'month')?.value
  const day = parts.find((part) => part.type === 'day')?.value

  return `${year}-${month}-${day}`
}

export async function getPatientCount(
  token: string,
  signal?: AbortSignal,
) {
  const patients = await getData<unknown[]>(
    '/patient/all',
    token,
    signal,
  )

  return patients.length
}

export async function getDoctorCount(
  token: string,
  signal?: AbortSignal,
) {
  const doctors = await getData<unknown[]>(
    '/doctor/all',
    token,
    signal,
  )

  return doctors.length
}

export function getDepartmentStatistics(
  token: string,
  signal?: AbortSignal,
) {
  return getData<DepartmentStatistics>(
    '/department/statistics',
    token,
    signal,
  )
}

export function getAppointmentStatistics(
  token: string,
  date: string,
  signal?: AbortSignal,
) {
  return getData<AppointmentStatistics>(
    '/appointments/statistics',
    token,
    signal,
    {
      from: date,
      to: date,
    },
  )
}

export function getBillingStatistics(
  token: string,
  date: string,
  signal?: AbortSignal,
) {
  return getData<BillingStatistics>(
    '/billing/statistics',
    token,
    signal,
    {
      from: date,
      to: date,
    },
  )
}