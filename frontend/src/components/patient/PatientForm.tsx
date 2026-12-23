import { useState } from 'react'
import type { FormEvent } from 'react'
import { X, LoaderCircle } from 'lucide-react'

import {
  bloodGroupLabels,
  type PatientRequest,
  type PatientProfileUpdateRequest,
  type PatientResponse,
  type BloodGroup,
  type Gender,
  type PatientStatus,
} from '../../types/patient'

interface PatientFormProps {
  patient?: PatientResponse
  busy: boolean
  error: string
  onClose: () => void
  onSubmit: (
    request: PatientRequest | PatientProfileUpdateRequest,
  ) => Promise<void>
}

function hospitalDate() {
  return new Intl.DateTimeFormat('en-CA', {
    timeZone: 'Asia/Kolkata',
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
  }).format(new Date())
}

export default function PatientForm({
  patient,
  busy,
  error,
  onClose,
  onSubmit,
}: PatientFormProps) {
  const [form, setForm] = useState({
    patientcode: patient?.patientcode ?? '',
    firstname: patient?.firstname ?? '',
    lastname: patient?.lastname ?? '',
    age: patient?.age ?? '',
    gender: patient?.gender ?? 'male',
    mobile: patient ? String(patient.mobile) : '',
    email: patient?.email ?? '',
    bloodgroup: patient?.bloodgroup ?? 'O_POSITIVE',
    aadhar: '',
    address: patient?.address ?? '',
    emergencycontact: patient?.emergencycontact ?? '',
    admitdate: patient?.admitdate ?? hospitalDate(),
    status: patient?.status ?? 'ACTIVE',
  })

  const [validationError, setValidationError] = useState('')

  const inputClass =
    'mt-2 w-full rounded-xl border border-slate-200 bg-white px-4 py-3 text-sm outline-none focus:border-teal-500 disabled:opacity-60 dark:border-slate-700 dark:bg-slate-950'

  const labelClass = 'block text-sm font-medium'

  function update<K extends keyof typeof form>(
    key: K,
    value: (typeof form)[K],
  ) {
    setForm((previous) => ({
      ...previous,
      [key]: value,
    }))

    setValidationError('')
  }

  async function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()

    if (busy) return

    if (
      !form.firstname.trim() ||
      !form.lastname.trim() ||
      !form.patientcode.trim() ||
      !form.address.trim()
    ) {
      setValidationError('Please complete all required fields.')
      return
    }

    if (!/^(0|[1-9][0-9]?|1[01][0-9]|120)$/.test(form.age)) {
      setValidationError('Age must be between 0 and 120.')
      return
    }

    if (!/^[6-9][0-9]{9}$/.test(form.mobile)) {
      setValidationError('Enter a valid mobile number.')
      return
    }

    if (!patient && !/^[2-9][0-9]{11}$/.test(form.aadhar)) {
      setValidationError('Enter a valid 12-digit Aadhaar number.')
      return
    }

    if (!/^[6-9][0-9]{9}$/.test(form.emergencycontact)) {
      setValidationError('Enter a valid emergency contact.')
      return
    }

    const profileRequest: PatientProfileUpdateRequest = {
      patientcode: form.patientcode.trim(),
      firstname: form.firstname.trim(),
      lastname: form.lastname.trim(),
      age: form.age,
      gender: form.gender,
      mobile: Number(form.mobile),
      email: form.email.trim(),
      bloodgroup: form.bloodgroup,
      address: form.address.trim(),
      emergencycontact: form.emergencycontact,
      admitdate: form.admitdate,
    }

    const request: PatientRequest | PatientProfileUpdateRequest = patient
      ? profileRequest
      : { ...profileRequest, aadhar: Number(form.aadhar), status: form.status }

    try {
      await onSubmit(request)
    } catch {
      return
    }
  }

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/60 p-4">
      <section
        role="dialog"
        aria-modal="true"
        aria-labelledby="patient-form-title"
        className="max-h-[92vh] w-full max-w-3xl overflow-y-auto rounded-2xl bg-white shadow-xl dark:bg-slate-900"
      >
        <div className="sticky top-0 z-10 flex items-center justify-between border-b border-slate-200 bg-white p-6 dark:border-slate-800 dark:bg-slate-900">
          <div>
            <h2 id="patient-form-title" className="text-xl font-bold">
              {patient ? 'Edit Patient' : 'Register Patient'}
            </h2>

            <p className="mt-1 text-sm text-slate-500">
              Enter the required patient information.
            </p>
          </div>

          <button
            type="button"
            aria-label="Close patient form"
            disabled={busy}
            onClick={onClose}
            className="rounded-lg p-2 hover:bg-slate-100 dark:hover:bg-slate-800"
          >
            <X size={22} />
          </button>
        </div>

        <form onSubmit={handleSubmit} className="space-y-6 p-6">
          {(error || validationError) && (
            <div
              role="alert"
              className="rounded-xl border border-red-500/20 bg-red-500/10 p-4 text-sm text-red-600"
            >
              {validationError || error}
            </div>
          )}

          <fieldset disabled={busy} className="grid gap-5 sm:grid-cols-2">
            <label className={labelClass}>
              Patient Code
              <input
                required
                maxLength={30}
                value={form.patientcode}
                onChange={(e) => update('patientcode', e.target.value)}
                className={inputClass}
              />
            </label>

            <label className={labelClass}>
              Admission Date
              <input
                required
                type="date"
                value={form.admitdate}
                onChange={(e) => update('admitdate', e.target.value)}
                className={inputClass}
              />
            </label>

            <label className={labelClass}>
              First Name
              <input
                required
                maxLength={50}
                value={form.firstname}
                onChange={(e) => update('firstname', e.target.value)}
                className={inputClass}
              />
            </label>

            <label className={labelClass}>
              Last Name
              <input
                required
                maxLength={50}
                value={form.lastname}
                onChange={(e) => update('lastname', e.target.value)}
                className={inputClass}
              />
            </label>

            <label className={labelClass}>
              Age
              <input
                required
                type="number"
                min={0}
                max={120}
                value={form.age}
                onChange={(e) => update('age', e.target.value)}
                className={inputClass}
              />
            </label>

            <label className={labelClass}>
              Gender
              <select
                value={form.gender}
                onChange={(e) => update('gender', e.target.value as Gender)}
                className={inputClass}
              >
                <option value="male">Male</option>
                <option value="female">Female</option>
                <option value="other">Other</option>
              </select>
            </label>

            <label className={labelClass}>
              Email
              <input
                required
                type="email"
                maxLength={255}
                disabled={patient?.accountLinked}
                value={form.email}
                onChange={(e) => update('email', e.target.value)}
                className={inputClass}
              />
            </label>

            <label className={labelClass}>
              Mobile Number
              <input
                required
                type="tel"
                maxLength={10}
                disabled={patient?.accountLinked}
                value={form.mobile}
                onChange={(e) => update('mobile', e.target.value)}
                className={inputClass}
              />
            </label>

            <label className={labelClass}>
              Blood Group
              <select
                value={form.bloodgroup}
                onChange={(e) =>
                  update('bloodgroup', e.target.value as BloodGroup)
                }
                className={inputClass}
              >
                {Object.entries(bloodGroupLabels).map(([value, label]) => (
                  <option key={value} value={value}>
                    {label}
                  </option>
                ))}
              </select>
            </label>

            {!patient && (
              <label className={labelClass}>
                Aadhaar Number
                <input
                  required
                  type="password"
                  inputMode="numeric"
                  autoComplete="off"
                  maxLength={12}
                  value={form.aadhar}
                  onChange={(e) => update('aadhar', e.target.value)}
                  className={inputClass}
                />
              </label>
            )}

            <label className={labelClass}>
              Emergency Contact
              <input
                required
                type="tel"
                maxLength={10}
                value={form.emergencycontact}
                onChange={(e) =>
                  update('emergencycontact', e.target.value)
                }
                className={inputClass}
              />
            </label>

            {!patient && (
              <label className={labelClass}>
                Patient Status
                <select
                  value={form.status}
                  onChange={(e) =>
                    update('status', e.target.value as PatientStatus)
                  }
                  className={inputClass}
                >
                  <option value="ACTIVE">Active</option>
                  <option value="INACTIVE">Inactive</option>
                </select>
              </label>
            )}

            <label className={`${labelClass} sm:col-span-2`}>
              Address
              <textarea
                required
                rows={3}
                maxLength={255}
                value={form.address}
                onChange={(e) => update('address', e.target.value)}
                className={inputClass}
              />
            </label>
          </fieldset>

          {patient?.accountLinked && (
            <p className="rounded-xl bg-teal-500/10 p-4 text-sm text-teal-600">
              Email and mobile cannot be changed directly because this
              patient has a linked user account.
            </p>
          )}

          <div className="flex justify-end gap-3 border-t border-slate-200 pt-5 dark:border-slate-800">
            <button
              type="button"
              disabled={busy}
              onClick={onClose}
              className="rounded-xl border border-slate-200 px-5 py-3 text-sm dark:border-slate-700"
            >
              Cancel
            </button>

            <button
              type="submit"
              disabled={busy}
              className="flex items-center gap-2 rounded-xl bg-teal-600 px-6 py-3 text-sm font-semibold text-white hover:bg-teal-700 disabled:opacity-50"
            >
              {busy && <LoaderCircle size={18} className="animate-spin" />}

              {busy
                ? 'Saving...'
                : patient
                  ? 'Save Changes'
                  : 'Register Patient'}
            </button>
          </div>
        </form>
      </section>
    </div>
  )
}