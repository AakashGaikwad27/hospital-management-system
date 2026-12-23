export type Gender = 'male' | 'female' | 'other'

export type BloodGroup =
  | 'A_positive'
  | 'A_NEGATIVE'
  | 'B_POSITIVE'
  | 'B_NEGATIVE'
  | 'AB_POSITIVE'
  | 'AB_NEGATIVE'
  | 'O_POSITIVE'
  | 'O_NEGATIVE'

export type PatientStatus = 'ACTIVE' | 'INACTIVE'

export interface PatientRequest {
  patientcode: string
  firstname: string
  lastname: string
  age: string
  gender: Gender
  mobile: number
  email: string
  bloodgroup: BloodGroup
  aadhar: number
  address: string
  emergencycontact: string
  admitdate: string
  status: PatientStatus
}

export interface PatientResponse {
  id: number
  patientcode: string
  firstname: string
  lastname: string
  age: string
  gender: Gender
  email: string
  mobile: number
  bloodgroup: BloodGroup
  address: string
  emergencycontact: string
  admitdate: string
  status: PatientStatus
  userId: number | null
  accountLinked: boolean
}

export const bloodGroupLabels: Record<BloodGroup, string> = {
  A_positive: 'A+',
  A_NEGATIVE: 'A-',
  B_POSITIVE: 'B+',
  B_NEGATIVE: 'B-',
  AB_POSITIVE: 'AB+',
  AB_NEGATIVE: 'AB-',
  O_POSITIVE: 'O+',
  O_NEGATIVE: 'O-',
}

export type PatientProfileUpdateRequest = Omit<
  PatientRequest,
  'aadhar' | 'status'
>