export interface BillingStatistics {
  fromDate: string
  toDate: string
  grossPayments: number
  refunds: number
  netRevenue: number
  outstandingBalance: number
  invoiceCount: number
}

export type AppointmentStatus =
  | 'PENDING'
  | 'CONFIRMED'
  | 'CHECKED_IN'
  | 'IN_PROGRESS'
  | 'COMPLETED'
  | 'CANCELLED'
  | 'NO_SHOW'

export type AppointmentStatistics = Record<AppointmentStatus, number>

export interface DepartmentStatistics {
  totalDepartments: number
  activeDepartments: number
  inactiveDepartments: number
  underMaintenanceDepartments: number
  closedDepartments: number
  departmentsWithHead: number
  departmentsWithoutHead: number
}