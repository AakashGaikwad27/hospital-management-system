import { useState } from 'react'
import { useQuery } from '@tanstack/react-query'
import {
  X,
  Link2,
  LoaderCircle,
  AlertCircle,
  UserCircle,
} from 'lucide-react'

import useAuth from '../../hooks/useAuth'
import { getUsers } from '../../services/userService'
import { getApiError } from '../../utils/apiError'
import type { PatientResponse } from '../../types/patient'

interface PatientAccountDialogProps {
  patient: PatientResponse
  linkedUserIds: number[]
  busy: boolean
  error: string
  onClose: () => void
  onConfirm: (userId: number) => Promise<void>
}

export default function PatientAccountDialog({
  patient,
  linkedUserIds,
  busy,
  error,
  onClose,
  onConfirm,
}: PatientAccountDialogProps) {
  const { token, user } = useAuth()

  const [selectedUserId, setSelectedUserId] =
    useState<number | null>(null)

  const users = useQuery({
    queryKey: ['patient-account-users', user?.id],
    queryFn: ({ signal }) => getUsers(token!, signal),
    enabled: Boolean(token && user?.role === 'ADMIN'),
    gcTime: 0,
  })

  const matchingUsers = (users.data ?? []).filter(
    (account) =>
      account.role === 'PATIENT' &&
      !linkedUserIds.includes(account.id) &&
      account.email.trim().toLowerCase() ===
        patient.email.trim().toLowerCase() &&
      String(account.mobile).trim() ===
        String(patient.mobile).trim(),
  )

  const selectedAccount = matchingUsers.find(
    (account) => account.id === selectedUserId,
  )

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/60 p-4">
      <section
        role="dialog"
        aria-modal="true"
        aria-labelledby="link-account-title"
        className="max-h-[90vh] w-full max-w-lg overflow-y-auto rounded-2xl bg-white p-6 shadow-xl dark:bg-slate-900"
      >
        <div className="flex items-center justify-between">
          <div className="rounded-xl bg-teal-500/10 p-3 text-teal-600">
            <Link2 size={24} />
          </div>

          <button
            type="button"
            aria-label="Close account linking"
            disabled={busy}
            onClick={onClose}
            className="rounded-lg p-2 hover:bg-slate-100 dark:hover:bg-slate-800"
          >
            <X size={22} />
          </button>
        </div>

        <h2
          id="link-account-title"
          className="mt-4 text-xl font-bold"
        >
          Link Patient Account
        </h2>

        <p className="mt-2 text-sm text-slate-500">
          Connect an existing patient login account to this
          hospital profile.
        </p>

        <div className="mt-5 rounded-xl bg-slate-50 p-4 dark:bg-slate-950">
          <p className="font-semibold">
            {patient.firstname} {patient.lastname}
          </p>

          <p className="mt-1 text-sm text-slate-500">
            {patient.patientcode}
          </p>

          <p className="mt-2 break-all text-sm">
            {patient.email}
          </p>

          <p className="mt-1 text-sm">
            {patient.mobile}
          </p>
        </div>

        <div className="mt-5">
          {users.isLoading ? (
            <div className="flex items-center gap-3 py-5 text-sm text-slate-500">
              <LoaderCircle
                size={20}
                className="animate-spin text-teal-600"
              />
              Finding matching accounts...
            </div>
          ) : users.isError ? (
            <div
              role="alert"
              className="rounded-xl bg-red-500/10 p-4 text-sm text-red-600"
            >
              {getApiError(users.error)}

              <button
                type="button"
                onClick={() => void users.refetch()}
                className="mt-2 block underline"
              >
                Try again
              </button>
            </div>
          ) : matchingUsers.length === 0 ? (
            <div className="rounded-xl bg-amber-500/10 p-4 text-sm text-amber-600">
              <AlertCircle size={20} />

              <p className="mt-2">
                No matching unlinked patient account found.
                The account must have the same email and
                mobile number as this patient profile.
              </p>
            </div>
          ) : (
            <div className="space-y-3">
              <p className="text-sm font-semibold">
                Matching Accounts
              </p>

              {matchingUsers.map((account) => (
                <label
                  key={account.id}
                  className={`flex cursor-pointer items-center gap-3 rounded-xl border p-4 ${
                    selectedUserId === account.id
                      ? 'border-teal-500 bg-teal-500/5'
                      : 'border-slate-200 dark:border-slate-700'
                  }`}
                >
                  <input
                    type="radio"
                    name="patient-account"
                    disabled={busy}
                    checked={selectedUserId === account.id}
                    onChange={() =>
                      setSelectedUserId(account.id)
                    }
                  />

                  <UserCircle
                    size={30}
                    className="shrink-0 text-teal-600"
                  />

                  <div className="min-w-0">
                    <p className="font-semibold">
                      {account.firstname}{' '}
                      {account.lastname}
                    </p>

                    <p className="break-all text-xs text-slate-500">
                      {account.email}
                    </p>

                    <p className="mt-1 text-xs text-slate-500">
                      {account.status}
                    </p>
                  </div>
                </label>
              ))}
            </div>
          )}
        </div>

        {error && (
          <p
            role="alert"
            className="mt-4 rounded-xl bg-red-500/10 p-4 text-sm text-red-600"
          >
            {error}
          </p>
        )}

        <div className="mt-6 flex justify-end gap-3">
          <button
            type="button"
            disabled={busy}
            onClick={onClose}
            className="rounded-xl border border-slate-200 px-5 py-3 text-sm dark:border-slate-700"
          >
            Cancel
          </button>

          <button
            type="button"
            disabled={busy || !selectedAccount}
            onClick={() => {
              if (selectedAccount) {
                void onConfirm(selectedAccount.id)
              }
            }}
            className="flex items-center gap-2 rounded-xl bg-teal-600 px-5 py-3 text-sm font-semibold text-white hover:bg-teal-700 disabled:opacity-50"
          >
            {busy ? (
              <LoaderCircle
                size={18}
                className="animate-spin"
              />
            ) : (
              <Link2 size={18} />
            )}

            {busy ? 'Linking...' : 'Link Account'}
          </button>
        </div>
      </section>
    </div>
  )
}