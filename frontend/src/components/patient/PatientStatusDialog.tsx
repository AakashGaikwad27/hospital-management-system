import { AlertTriangle, LoaderCircle } from 'lucide-react'
import type { PatientResponse } from '../../types/patient'

interface PatientStatusDialogProps {
  patient: PatientResponse
  busy: boolean
  error: string
  onClose: () => void
  onConfirm: () => Promise<void>
}

export default function PatientStatusDialog({
  patient,
  busy,
  error,
  onClose,
  onConfirm,
}: PatientStatusDialogProps) {
  const deactivate = patient.status === 'ACTIVE'

  const action = deactivate ? 'Deactivate' : 'Reactivate'

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/60 p-4">
      <section
        role="dialog"
        aria-modal="true"
        aria-labelledby="patient-status-title"
        className="w-full max-w-md rounded-2xl bg-white p-6 shadow-xl dark:bg-slate-900"
      >
        <div className="inline-flex rounded-xl bg-amber-500/10 p-3 text-amber-600">
          <AlertTriangle size={26} />
        </div>

        <h2 id="patient-status-title" className="mt-4 text-xl font-bold">
          {action} Patient
        </h2>

        <p className="mt-3 text-sm leading-6 text-slate-500">
          Are you sure you want to {action.toLowerCase()}{' '}
          <strong>
            {patient.firstname} {patient.lastname}
          </strong>
          ?
        </p>

        <p className="mt-3 text-sm text-slate-500">
          This changes the patient profile status without deleting
          existing hospital records or changing the linked login account.
        </p>

        {error && (
          <p
            role="alert"
            className="mt-4 rounded-xl bg-red-500/10 p-3 text-sm text-red-600"
          >
            {error}
          </p>
        )}

        <div className="mt-6 flex justify-end gap-3">
          <button
            disabled={busy}
            onClick={onClose}
            className="rounded-xl border border-slate-200 px-4 py-3 text-sm dark:border-slate-700"
          >
            Cancel
          </button>

          <button
            disabled={busy}
            onClick={() => void onConfirm()}
            className={`flex items-center gap-2 rounded-xl px-5 py-3 text-sm font-semibold text-white disabled:opacity-50 ${
              deactivate
                ? 'bg-red-600 hover:bg-red-700'
                : 'bg-emerald-600 hover:bg-emerald-700'
            }`}
          >
            {busy && (
              <LoaderCircle size={18} className="animate-spin" />
            )}

            {busy ? 'Updating...' : action}
          </button>
        </div>
      </section>
    </div>
  )
}