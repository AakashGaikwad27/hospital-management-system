import {
  useQuery,
  useMutation,
  useQueryClient,
} from '@tanstack/react-query'

import useAuth from './useAuth'

import {
  getPatients,
  createPatient,
  updatePatientProfile,
  updatePatientStatus,
  linkPatientAccount,
} from '../services/patientService'

import type {
  PatientRequest,
  PatientProfileUpdateRequest,
  PatientStatus,
} from '../types/patient'

export function usePatients() {
  const { token, user } = useAuth()
  const queryClient = useQueryClient()

  const queryKey = ['patients', user?.id]

  const enabled = Boolean(
    token && user?.role === 'ADMIN',
  )

  const patients = useQuery({
    queryKey,
    queryFn: ({ signal }) => getPatients(token!, signal),
    enabled,
    gcTime: 0,
  })

  async function invalidatePatientData() {
    await Promise.all([
      queryClient.invalidateQueries({
        queryKey,
      }),
      queryClient.invalidateQueries({
        queryKey: ['admin-dashboard', user?.id],
      }),
    ])
  }

  const addPatient = useMutation({
    mutationFn: (request: PatientRequest) =>
      createPatient(request, token!),
    onSuccess: invalidatePatientData,
    gcTime: 0,
  })

  const editPatient = useMutation({
    mutationFn: ({
      id,
      request,
    }: {
      id: number
      request: PatientProfileUpdateRequest
    }) => updatePatientProfile(id, request, token!),
    onSuccess: invalidatePatientData,
    gcTime: 0,
  })

  const changePatientStatus = useMutation({
    mutationFn: ({
      id,
      status,
    }: {
      id: number
      status: PatientStatus
    }) => updatePatientStatus(id, status, token!),
    onSuccess: invalidatePatientData,
    gcTime: 0,
  })

  const linkAccount = useMutation({
    mutationFn: ({
      patientId,
      userId,
    }: {
      patientId: number
      userId: number
    }) => linkPatientAccount(patientId, userId, token!),
    onSuccess: invalidatePatientData,
    gcTime: 0,
  })

  return {
    patients,
    addPatient,
    editPatient,
    changePatientStatus,
    linkAccount,
  }
}