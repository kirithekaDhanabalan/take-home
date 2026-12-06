export type WorkerProfile = {
  currency: string
  timeZone: string
}

export type Shift = {
  id: string
  workDate: string
  startTime: string | null
  endTime: string | null
  workedHours: number
  distanceKm: number | null
  platform: string | null
  baseEarnings: number
  incentives: number
  bonuses: number
  grossEarnings: number
  grossPerHour: number
  grossPerKm: number | null
  currency: string
}

export type ShiftInput = {
  workDate: string
  startTime: string
  endTime: string
  distanceKm: number | null
  platform: string | null
  baseEarnings: number
  incentives: number
  bonuses: number
}

export type Period = {
  periodStart: string
  periodEnd: string
  baseEarnings: number
  incentives: number
  bonuses: number
  grossEarnings: number
  workedHours: number
  distanceKm: number
  grossPerHour: number | null
  grossPerKm: number | null
}

export type IncomeSummary = {
  from: string
  to: string
  grouping: 'DAY' | 'WEEK' | 'MONTH' | 'YEAR'
  currency: string
  periods: Period[]
}

export type ApiProblem = {
  title?: string
  detail?: string
  code?: string
}
