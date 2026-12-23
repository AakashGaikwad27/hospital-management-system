import api from '../api/client'
import type { ApiResponse } from '../types/auth'
import type {
    PatientProfileUpdateRequest,
  PatientRequest,
  PatientResponse,
  PatientStatus,
} from '../types/patient'

function authHeaders(token: string) {
  return {
    Authorization: `Bearer ${token}`,
  }
}

export async function getPatients(
  token: string,
  signal?: AbortSignal,
) {
  const response = await api.get<ApiResponse<PatientResponse[]>>(
    '/patient/all',
    {
      headers: authHeaders(token),
      signal,
    },
  )

  return response.data.data
}

export async function getPatientById(
  id: number,
  token: string,
  signal?: AbortSignal,
) {
  const response = await api.get<ApiResponse<PatientResponse>>(
    `/patient/${id}`,
    {
      headers: authHeaders(token),
      signal,
    },
  )

  return response.data.data
}

export async function createPatient(
  request: PatientRequest,
  token: string,
) {
  const response = await api.post<ApiResponse<PatientResponse>>(
    '/patient/add',
    request,
    {
      headers: authHeaders(token),
    },
  )

  return response.data.data
}

export async function updatePatient(
  id: number,
  request: PatientRequest,
  token: string,
) {
  const response = await api.put<ApiResponse<PatientResponse>>(
    `/patient/update/${id}`,
    request,
    {
      headers: authHeaders(token),
    },
  )

  return response.data.data
}

export async function getCurrentPatient(
  token: string,
  signal?: AbortSignal,
) {
  const response = await api.get<ApiResponse<PatientResponse>>(
    '/patient/me',
    {
      headers: authHeaders(token),
      signal,
    },
  )

  return response.data.data
}

export async function updatePatientStatus(
  id: number,
  status: PatientStatus,
  token: string,
) {
  const response = await api.patch<ApiResponse<PatientResponse>>(
    `/patient/${id}/status`,
    { status },
    {
      headers: authHeaders(token),
    },
  )

  return response.data.data
}

export async function linkPatientAccount(
  patientId: number,
  userId: number,
  token: string,
) {
  const response = await api.patch<ApiResponse<PatientResponse>>(
    `/patient/${patientId}/link-user/${userId}`,
    null,
    {
      headers: authHeaders(token),
    },
  )

  return response.data.data
}

export async function updatePatientProfile(
  id: number,
  request: PatientProfileUpdateRequest,
  token: string,
) {
  const response = await api.put<ApiResponse<PatientResponse>>(
    `/patient/${id}/profile`,
    request,
    {
      headers: authHeaders(token),
    },
  )

  return response.data.data
}