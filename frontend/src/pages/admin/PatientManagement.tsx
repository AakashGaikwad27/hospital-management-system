import { useState } from 'react'

import {
  Users,
  Search,
  RefreshCw,
  UserCheck,
  UserMinus,
  LoaderCircle,
  AlertCircle,
  ChevronLeft,
  ChevronRight,
  Eye,
  X,
  Plus,
  Pencil,
  Power,
  CheckCircle2,
  Link2,
} from 'lucide-react'

import PatientForm from '../../components/patient/PatientForm'
import PatientStatusDialog from '../../components/patient/PatientStatusDialog'
import PatientAccountDialog from '../../components/patient/PatientAccountDialog'

import { getApiError } from '../../utils/apiError'
import { usePatients } from '../../hooks/usePatients'

import {
  bloodGroupLabels,
  type PatientRequest,
  type PatientProfileUpdateRequest,
  type PatientResponse,
  type PatientStatus,
} from '../../types/patient'

const PAGE_SIZE = 10

export default function PatientManagement() {
  const {
    patients,
    addPatient,
    editPatient,
    changePatientStatus,
    linkAccount,
  } = usePatients()

  const [search, setSearch] = useState('')

  const [status, setStatus] =
    useState<PatientStatus | 'ALL'>('ALL')

  const [page, setPage] = useState(1)

  const [selectedPatient, setSelectedPatient] =
    useState<PatientResponse | null>(null)

  const [formOpen, setFormOpen] = useState(false)

  const [editingPatient, setEditingPatient] =
    useState<PatientResponse | undefined>(undefined)

  const [statusPatient, setStatusPatient] =
    useState<PatientResponse | null>(null)

  const [accountPatient, setAccountPatient] =
    useState<PatientResponse | null>(null)

  const [actionError, setActionError] = useState('')

  const [successMessage, setSuccessMessage] = useState('')

  const allPatients = patients.data ?? []

  const linkedUserIds = allPatients.flatMap((patient) =>
    patient.userId == null ? [] : [patient.userId],
  )

  const activePatients = allPatients.filter(
    (patient) => patient.status === 'ACTIVE',
  ).length

  const inactivePatients = allPatients.filter(
    (patient) => patient.status === 'INACTIVE',
  ).length

  const keyword = search.trim().toLowerCase()

  const filteredPatients = allPatients
    .filter((patient) => {
      const matchesSearch = [
        patient.firstname,
        patient.lastname,
        `${patient.firstname} ${patient.lastname}`,
        patient.patientcode,
        patient.email,
        String(patient.mobile),
      ].some((value) =>
        value.toLowerCase().includes(keyword),
      )

      const matchesStatus =
        status === 'ALL' || patient.status === status

      return matchesSearch && matchesStatus
    })
    .sort((a, b) => b.id - a.id)

  const totalPages = Math.max(
    1,
    Math.ceil(filteredPatients.length / PAGE_SIZE),
  )

  const currentPage = Math.min(page, totalPages)

  const visiblePatients = filteredPatients.slice(
    (currentPage - 1) * PAGE_SIZE,
    currentPage * PAGE_SIZE,
  )

  const panelClass =
    'rounded-2xl border border-slate-200 bg-white shadow-sm dark:border-slate-800 dark:bg-slate-900'

  const inputClass =
    'rounded-xl border border-slate-200 bg-white px-4 py-3 text-sm outline-none focus:border-teal-500 dark:border-slate-700 dark:bg-slate-950'

  const details = selectedPatient
    ? [
        ['Patient Code', selectedPatient.patientcode],
        ['First Name', selectedPatient.firstname],
        ['Last Name', selectedPatient.lastname],
        ['Age', selectedPatient.age],
        ['Gender', selectedPatient.gender],
        ['Email', selectedPatient.email],
        ['Mobile', String(selectedPatient.mobile)],
        [
          'Blood Group',
          bloodGroupLabels[selectedPatient.bloodgroup],
        ],
        ['Address', selectedPatient.address],
        [
          'Emergency Contact',
          selectedPatient.emergencycontact,
        ],
        ['Admission Date', selectedPatient.admitdate],
        ['Status', selectedPatient.status],
        [
          'Account',
          selectedPatient.accountLinked
            ? 'Linked'
            : 'Not linked',
        ],
      ]
    : []

  function openAddForm() {
    setSelectedPatient(null)
    setEditingPatient(undefined)
    setActionError('')
    setSuccessMessage('')
    setFormOpen(true)
  }

  function openEditForm(patient: PatientResponse) {
    setSelectedPatient(null)
    setEditingPatient(patient)
    setActionError('')
    setSuccessMessage('')
    setFormOpen(true)
  }

  function closeForm() {
    setFormOpen(false)
    setEditingPatient(undefined)
    setActionError('')
    addPatient.reset()
    editPatient.reset()
  }

  function openStatusDialog(patient: PatientResponse) {
    setSelectedPatient(null)
    setActionError('')
    setSuccessMessage('')
    setStatusPatient(patient)
  }

  function closeStatusDialog() {
    setStatusPatient(null)
    setActionError('')
    changePatientStatus.reset()
  }

  async function handlePatientSubmit(
    request: PatientRequest | PatientProfileUpdateRequest,
  ) {
    setActionError('')

    try {
      if (editingPatient) {
        await editPatient.mutateAsync({
          id: editingPatient.id,
          request,
        })

        setSuccessMessage(
          'Patient profile updated successfully.',
        )
      } else {
        if (!('aadhar' in request) || !('status' in request)) {
          setActionError('Patient registration data is incomplete.')
          return
        }

        await addPatient.mutateAsync(request)

        setSuccessMessage(
          'Patient registered successfully.',
        )

        setSearch('')
        setStatus('ALL')
        setPage(1)
      }

      closeForm()
    } catch (error) {
      setActionError(getApiError(error))
      addPatient.reset()
      editPatient.reset()
    }
  }

  async function handleStatusChange() {
    if (!statusPatient) return

    setActionError('')

    const nextStatus: PatientStatus =
      statusPatient.status === 'ACTIVE'
        ? 'INACTIVE'
        : 'ACTIVE'

    try {
      await changePatientStatus.mutateAsync({
        id: statusPatient.id,
        status: nextStatus,
      })

      setSuccessMessage(
        nextStatus === 'ACTIVE'
          ? 'Patient reactivated successfully.'
          : 'Patient deactivated successfully.',
      )

      closeStatusDialog()
    } catch (error) {
      setActionError(getApiError(error))
      changePatientStatus.reset()
    }
  }

  function openAccountDialog(patient: PatientResponse) {
    setSelectedPatient(null)
    setActionError('')
    setSuccessMessage('')
    setAccountPatient(patient)
  }

  function closeAccountDialog() {
    setAccountPatient(null)
    setActionError('')
    linkAccount.reset()
  }

  async function handleAccountLink(userId: number) {
    if (!accountPatient) return

    setActionError('')

    try {
      await linkAccount.mutateAsync({
        patientId: accountPatient.id,
        userId,
      })

      setSuccessMessage('Patient account linked successfully.')
      closeAccountDialog()
    } catch (error) {
      setActionError(getApiError(error))
      linkAccount.reset()
    }
  }

  return (
    <div className="space-y-6">
      <section className="flex flex-wrap items-center justify-between gap-4">
        <div>
          <p className="text-sm font-semibold text-teal-600">
            Hospital Administration
          </p>

          <h1 className="mt-2 text-3xl font-bold">
            Patient Management
          </h1>

          <p className="mt-2 text-sm text-slate-500">
            View and manage hospital patient profiles.
          </p>
        </div>

        <div className="flex flex-wrap gap-3">
          <button
            type="button"
            disabled={patients.isFetching}
            onClick={() => void patients.refetch()}
            className="flex items-center gap-2 rounded-xl border border-slate-200 bg-white px-5 py-3 text-sm transition-colors hover:bg-slate-100 disabled:opacity-50 dark:border-slate-700 dark:bg-slate-900 dark:hover:bg-slate-800"
          >
            <RefreshCw
              size={17}
              className={
                patients.isFetching ? 'animate-spin' : ''
              }
            />

            Refresh
          </button>

          <button
            type="button"
            onClick={openAddForm}
            className="flex items-center gap-2 rounded-xl bg-teal-600 px-5 py-3 text-sm font-semibold text-white transition-colors hover:bg-teal-700"
          >
            <Plus size={18} />

            Add Patient
          </button>
        </div>
      </section>

      {successMessage && (
        <div
          role="status"
          className="flex items-center justify-between gap-4 rounded-xl border border-emerald-500/20 bg-emerald-500/10 p-4 text-sm text-emerald-600"
        >
          <div className="flex items-center gap-3">
            <CheckCircle2 size={20} />

            {successMessage}
          </div>

          <button
            type="button"
            aria-label="Dismiss notification"
            onClick={() => setSuccessMessage('')}
          >
            <X size={18} />
          </button>
        </div>
      )}

      <section className="grid gap-5 sm:grid-cols-3">
        {[
          {
            title: 'Total Patients',
            value: allPatients.length,
            icon: Users,
          },
          {
            title: 'Active Patients',
            value: activePatients,
            icon: UserCheck,
          },
          {
            title: 'Inactive Patients',
            value: inactivePatients,
            icon: UserMinus,
          },
        ].map(({ title, value, icon: Icon }) => (
          <div
            key={title}
            className={`${panelClass} p-5`}
          >
            <div className="flex items-center justify-between">
              <span className="text-sm text-slate-500">
                {title}
              </span>

              <div className="rounded-xl bg-teal-500/10 p-3 text-teal-500">
                <Icon size={22} />
              </div>
            </div>

            <p className="mt-3 text-3xl font-bold">
              {patients.isLoading || patients.isError
                ? '—'
                : value}
            </p>
          </div>
        ))}
      </section>

      <section className={panelClass}>
        <div className="flex flex-wrap items-center gap-4 border-b border-slate-200 p-5 dark:border-slate-800">
          <div className="relative min-w-0 flex-1">
            <Search
              size={18}
              className="absolute left-4 top-3.5 text-slate-400"
            />

            <input
              aria-label="Search patients"
              value={search}
              onChange={(event) => {
                setSearch(event.target.value)
                setPage(1)
              }}
              placeholder="Search name, code, email or mobile..."
              className={`${inputClass} w-full pl-11`}
            />
          </div>

          <select
            aria-label="Filter patient status"
            value={status}
            onChange={(event) => {
              setStatus(
                event.target.value as PatientStatus | 'ALL',
              )

              setPage(1)
            }}
            className={inputClass}
          >
            <option value="ALL">All Statuses</option>
            <option value="ACTIVE">Active</option>
            <option value="INACTIVE">Inactive</option>
          </select>
        </div>

        {patients.isLoading ? (
          <div className="flex h-64 items-center justify-center gap-3 text-slate-500">
            <LoaderCircle className="animate-spin text-teal-500" />

            Loading patients...
          </div>
        ) : patients.isError ? (
          <div
            role="alert"
            className="flex h-64 flex-col items-center justify-center gap-3 text-red-500"
          >
            <AlertCircle size={32} />

            {getApiError(patients.error)}

            <button
              type="button"
              onClick={() => void patients.refetch()}
              className="text-sm underline"
            >
              Try again
            </button>
          </div>
        ) : filteredPatients.length === 0 ? (
          <div className="flex h-64 flex-col items-center justify-center gap-3 text-slate-500">
            <Users size={36} />

            <p>No matching patients found.</p>

            <button
              type="button"
              onClick={() => {
                setSearch('')
                setStatus('ALL')
                setPage(1)
              }}
              className="text-sm font-medium text-teal-600"
            >
              Clear filters
            </button>
          </div>
        ) : (
          <>
            <div className="overflow-x-auto">
              <table className="w-full whitespace-nowrap text-left text-sm">
                <thead className="bg-slate-50 text-xs uppercase text-slate-500 dark:bg-slate-950">
                  <tr>
                    {[
                      'Patient',
                      'Patient Code',
                      'Age',
                      'Gender',
                      'Blood Group',
                      'Mobile',
                      'Status',
                      'Account',
                      'Actions',
                    ].map((heading) => (
                      <th
                        key={heading}
                        scope="col"
                        className="px-5 py-4 font-semibold"
                      >
                        {heading}
                      </th>
                    ))}
                  </tr>
                </thead>

                <tbody className="divide-y divide-slate-100 dark:divide-slate-800">
                  {visiblePatients.map((patient) => (
                    <tr
                      key={patient.id}
                      className="transition-colors hover:bg-slate-50 dark:hover:bg-slate-800/50"
                    >
                      <td className="px-5 py-4">
                        <div className="flex items-center gap-3">
                          <div className="flex h-10 w-10 shrink-0 items-center justify-center rounded-full bg-teal-500/10 font-semibold uppercase text-teal-600">
                            {patient.firstname.charAt(0)}
                            {patient.lastname.charAt(0)}
                          </div>

                          <div>
                            <p className="font-semibold">
                              {patient.firstname}{' '}
                              {patient.lastname}
                            </p>

                            <p className="mt-1 text-xs text-slate-500">
                              {patient.email}
                            </p>
                          </div>
                        </div>
                      </td>

                      <td className="px-5 py-4">
                        {patient.patientcode}
                      </td>

                      <td className="px-5 py-4">
                        {patient.age}
                      </td>

                      <td className="px-5 py-4 capitalize">
                        {patient.gender}
                      </td>

                      <td className="px-5 py-4">
                        {bloodGroupLabels[patient.bloodgroup]}
                      </td>

                      <td className="px-5 py-4">
                        {patient.mobile}
                      </td>

                      <td className="px-5 py-4">
                        <span
                          className={`rounded-full px-3 py-1 text-xs font-medium ${
                            patient.status === 'ACTIVE'
                              ? 'bg-emerald-500/10 text-emerald-600'
                              : 'bg-slate-500/10 text-slate-500'
                          }`}
                        >
                          {patient.status}
                        </span>
                      </td>

                      <td className="px-5 py-4">
                        <span
                          className={`rounded-full px-3 py-1 text-xs font-medium ${
                            patient.accountLinked
                              ? 'bg-blue-500/10 text-blue-600'
                              : 'bg-slate-500/10 text-slate-500'
                          }`}
                        >
                          {patient.accountLinked
                            ? 'Linked'
                            : 'Not linked'}
                        </span>
                      </td>

                      <td className="px-5 py-4">
                        <div className="flex items-center gap-2">
                          <button
                            type="button"
                            title="View patient"
                            aria-label={`View ${patient.patientcode}`}
                            onClick={() =>
                              setSelectedPatient(patient)
                            }
                            className="rounded-lg bg-teal-500/10 p-2 text-teal-600 transition-colors hover:bg-teal-500/20"
                          >
                            <Eye size={17} />
                          </button>

                          <button
                            type="button"
                            title="Edit patient"
                            aria-label={`Edit ${patient.patientcode}`}
                            onClick={() =>
                              openEditForm(patient)
                            }
                            className="rounded-lg bg-blue-500/10 p-2 text-blue-600 transition-colors hover:bg-blue-500/20"
                          >
                            <Pencil size={17} />
                          </button>

                          <button
                            type="button"
                            title={
                              patient.status === 'ACTIVE'
                                ? 'Deactivate patient'
                                : 'Reactivate patient'
                            }
                            aria-label={`${
                              patient.status === 'ACTIVE'
                                ? 'Deactivate'
                                : 'Reactivate'
                            } ${patient.patientcode}`}
                            onClick={() =>
                              openStatusDialog(patient)
                            }
                            className={`rounded-lg p-2 transition-colors ${
                              patient.status === 'ACTIVE'
                                ? 'bg-red-500/10 text-red-600 hover:bg-red-500/20'
                                : 'bg-emerald-500/10 text-emerald-600 hover:bg-emerald-500/20'
                            }`}
                          >
                            <Power size={17} />
                          </button>

                          {!patient.accountLinked && (
                            <button
                              type="button"
                              title="Link patient account"
                              aria-label={`Link account for ${patient.patientcode}`}
                              onClick={() => openAccountDialog(patient)}
                              className="rounded-lg bg-violet-500/10 p-2 text-violet-600 transition-colors hover:bg-violet-500/20"
                            >
                              <Link2 size={17} />
                            </button>
                          )}
                        </div>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>

            <div className="flex flex-wrap items-center justify-between gap-4 border-t border-slate-200 p-5 dark:border-slate-800">
              <p className="text-sm text-slate-500">
                Showing {(currentPage - 1) * PAGE_SIZE + 1}–
                {Math.min(
                  currentPage * PAGE_SIZE,
                  filteredPatients.length,
                )}{' '}
                of {filteredPatients.length} patients
              </p>

              <div className="flex items-center gap-3">
                <button
                  type="button"
                  aria-label="Previous page"
                  disabled={currentPage === 1}
                  onClick={() =>
                    setPage(currentPage - 1)
                  }
                  className="rounded-lg border border-slate-200 p-2 disabled:opacity-30 dark:border-slate-700"
                >
                  <ChevronLeft size={18} />
                </button>

                <span className="text-sm">
                  {currentPage} / {totalPages}
                </span>

                <button
                  type="button"
                  aria-label="Next page"
                  disabled={currentPage === totalPages}
                  onClick={() =>
                    setPage(currentPage + 1)
                  }
                  className="rounded-lg border border-slate-200 p-2 disabled:opacity-30 dark:border-slate-700"
                >
                  <ChevronRight size={18} />
                </button>
              </div>
            </div>
          </>
        )}
      </section>

      {selectedPatient && (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/60 p-4">
          <section
            role="dialog"
            aria-modal="true"
            aria-labelledby="patient-details-title"
            className={`${panelClass} max-h-[90vh] w-full max-w-2xl overflow-y-auto p-6`}
          >
            <div className="flex items-center justify-between">
              <h2
                id="patient-details-title"
                className="text-xl font-bold"
              >
                Patient Details
              </h2>

              <button
                type="button"
                aria-label="Close patient details"
                onClick={() => setSelectedPatient(null)}
                className="rounded-lg p-2 hover:bg-slate-100 dark:hover:bg-slate-800"
              >
                <X size={22} />
              </button>
            </div>

            <div className="mt-6 flex items-center gap-4 rounded-xl bg-slate-50 p-4 dark:bg-slate-950">
              <div className="flex h-14 w-14 shrink-0 items-center justify-center rounded-full bg-teal-500/10 text-xl font-bold uppercase text-teal-600">
                {selectedPatient.firstname.charAt(0)}
                {selectedPatient.lastname.charAt(0)}
              </div>

              <div>
                <p className="text-lg font-semibold">
                  {selectedPatient.firstname}{' '}
                  {selectedPatient.lastname}
                </p>

                <p className="mt-1 text-sm text-slate-500">
                  {selectedPatient.patientcode}
                </p>
              </div>
            </div>

            <div className="mt-6 grid gap-5 sm:grid-cols-2">
              {details.map(([label, value]) => (
                <div
                  key={label}
                  className="min-w-0 rounded-xl border border-slate-100 p-3 dark:border-slate-800"
                >
                  <p className="text-xs text-slate-500">
                    {label}
                  </p>

                  <p className="mt-1 break-words text-sm font-medium">
                    {value}
                  </p>
                </div>
              ))}
            </div>

            <div className="mt-6 flex flex-wrap justify-end gap-3 border-t border-slate-200 pt-5 dark:border-slate-800">
              <button
                type="button"
                onClick={() => setSelectedPatient(null)}
                className="rounded-xl border border-slate-200 px-5 py-3 text-sm dark:border-slate-700"
              >
                Close
              </button>

              <button
                type="button"
                onClick={() =>
                  openEditForm(selectedPatient)
                }
                className="flex items-center gap-2 rounded-xl bg-teal-600 px-5 py-3 text-sm font-semibold text-white hover:bg-teal-700"
              >
                <Pencil size={17} />

                Edit Patient
              </button>
            </div>
          </section>
        </div>
      )}

      {formOpen && (
        <PatientForm
          key={editingPatient?.id ?? 'new-patient'}
          patient={editingPatient}
          busy={
            addPatient.isPending ||
            editPatient.isPending
          }
          error={actionError}
          onClose={closeForm}
          onSubmit={handlePatientSubmit}
        />
      )}

      {statusPatient && (
        <PatientStatusDialog
          patient={statusPatient}
          busy={changePatientStatus.isPending}
          error={actionError}
          onClose={closeStatusDialog}
          onConfirm={handleStatusChange}
        />
      )}
      {accountPatient && (
        <PatientAccountDialog
          key={accountPatient.id}
          patient={accountPatient}
          linkedUserIds={linkedUserIds}
          busy={linkAccount.isPending}
          error={actionError}
          onClose={closeAccountDialog}
          onConfirm={handleAccountLink}
        />
      )}
    </div>
  )
}