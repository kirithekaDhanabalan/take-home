import { lazy, Suspense, useEffect, useMemo, useState, type FormEvent } from 'react'
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { ApiError, api, setTokenProvider } from './api/client'
import type { IncomeSummary, Shift, ShiftInput, WorkerProfile } from './api/types'
import { initializeKeycloak, keycloak } from './auth/keycloak'
import './App.css'

const IncomeChart = lazy(() => import('./components/IncomeChart'))

type Grouping = IncomeSummary['grouping']
type Range = { from: string; to: string }

function localDate(date: Date) {
  return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')}`
}

function monthRange(): Range {
  const now = new Date()
  return { from: localDate(new Date(now.getFullYear(), now.getMonth(), 1)), to: localDate(now) }
}

const INITIAL_WORK_DATE = localDate(new Date())

function currencyFormat(currency: string, value: number) {
  try {
    return new Intl.NumberFormat('en-IN', { style: 'currency', currency, maximumFractionDigits: 2 }).format(value)
  } catch {
    return `${currency} ${value.toFixed(2)}`
  }
}

function dateFormat(value: string) {
  return new Date(`${value}T12:00:00`).toLocaleDateString('en-IN', { day: '2-digit', month: 'short', year: 'numeric' })
}

function durationHours(start: string, end: string) {
  if (!start || !end) return 0
  const [startHour, startMinute, startSecond] = start.split(':').map(value => Number(value))
  const [endHour, endMinute, endSecond] = end.split(':').map(value => Number(value))
  let seconds = (endHour * 3600 + endMinute * 60 + (endSecond || 0)) - (startHour * 3600 + startMinute * 60 + (startSecond || 0))
  if (seconds < 0) seconds += 24 * 3600
  return Math.round((seconds / 3600) * 1000) / 1000
}

function App() {
  const queryClient = useQueryClient()
  const [authReady, setAuthReady] = useState(false)
  const [authenticated, setAuthenticated] = useState(false)
  const [range, setRange] = useState<Range>(monthRange)
  const [grouping, setGrouping] = useState<Grouping>('DAY')
  const [platformFilter, setPlatformFilter] = useState('all')
  const [platformSearch, setPlatformSearch] = useState('')
  const [sort, setSort] = useState<'newest' | 'oldest' | 'highest'>('newest')
  const [dialogShift, setDialogShift] = useState<Shift | null>(null)
  const [dialogRevision, setDialogRevision] = useState(0)
  const [notice, setNotice] = useState('')
  const rangeIsValid = Boolean(range.from && range.to && range.from <= range.to)

  useEffect(() => {
    if (!notice) return
    const timeout = window.setTimeout(() => setNotice(''), 3200)
    return () => window.clearTimeout(timeout)
  }, [notice])

  useEffect(() => {
    let mounted = true
    initializeKeycloak()
      .then(isAuthenticated => {
        if (!mounted) return
        setTokenProvider(async () => {
          if (!keycloak.authenticated) return undefined
          await keycloak.updateToken(30)
          return keycloak.token
        })
        setAuthenticated(isAuthenticated)
        setAuthReady(true)
      })
      .catch(() => { if (mounted) setAuthReady(true) })
    return () => { mounted = false }
  }, [])

  const profileQuery = useQuery({ queryKey: ['profile'], queryFn: api.getProfile, enabled: authenticated, retry: false })
  const needsProfile = profileQuery.error instanceof ApiError
    && profileQuery.error.status === 409 && profileQuery.error.code === 'profile_setup_required'
  const shiftsQuery = useQuery({
    queryKey: ['shifts', range.from, range.to], queryFn: () => api.listShifts(range.from, range.to),
    enabled: authenticated && Boolean(profileQuery.data) && rangeIsValid,
  })
  const summaryQuery = useQuery({
    queryKey: ['summary', range.from, range.to, grouping],
    queryFn: () => api.getSummary(range.from, range.to, grouping),
    enabled: authenticated && Boolean(profileQuery.data) && rangeIsValid,
  })

  const saveShift = useMutation({
    mutationFn: (input: ShiftInput) => dialogShift ? api.updateShift(dialogShift.id, input) : api.createShift(input),
    onSuccess: () => {
      void queryClient.invalidateQueries({ queryKey: ['shifts'] })
      void queryClient.invalidateQueries({ queryKey: ['summary'] })
      setDialogShift(null)
      document.querySelector<HTMLDialogElement>('#shift-dialog')?.close()
      setNotice(dialogShift ? 'Shift updated.' : 'Shift saved.')
    },
  })
  const deleteShift = useMutation({
    mutationFn: api.deleteShift,
    onSuccess: () => {
      void queryClient.invalidateQueries({ queryKey: ['shifts'] })
      void queryClient.invalidateQueries({ queryKey: ['summary'] })
      setNotice('Shift deleted.')
    },
  })

  const summary = rangeIsValid ? summaryQuery.data : undefined
  const currency = profileQuery.data?.currency || 'INR'
  const totals = useMemo(() => (summary?.periods || []).reduce((sum, period) => ({
    gross: sum.gross + period.grossEarnings,
    hours: sum.hours + period.workedHours,
    distance: sum.distance + period.distanceKm,
  }), { gross: 0, hours: 0, distance: 0 }), [summary])
  const averageHour = totals.hours ? totals.gross / totals.hours : 0
  const allShifts = useMemo(() => rangeIsValid ? (shiftsQuery.data || []) : [], [rangeIsValid, shiftsQuery.data])
  const distanceTotals = allShifts.reduce((sum, shift) => shift.distanceKm == null ? sum : ({
    gross: sum.gross + shift.grossEarnings,
    distance: sum.distance + shift.distanceKm,
  }), { gross: 0, distance: 0 })
  const averageKm = distanceTotals.distance ? distanceTotals.gross / distanceTotals.distance : null

  const visibleShifts = useMemo(() => {
    const search = platformSearch.trim().toLowerCase()
    const filtered = allShifts.filter(shift =>
      (platformFilter === 'all' || shift.platform === platformFilter)
      && (shift.platform || 'Other').toLowerCase().includes(search))
    return filtered.sort((a, b) => sort === 'oldest' ? a.workDate.localeCompare(b.workDate)
      : sort === 'highest' ? b.grossEarnings - a.grossEarnings : b.workDate.localeCompare(a.workDate))
  }, [allShifts, platformFilter, platformSearch, sort])

  const platforms = [...new Set(allShifts.map(shift => shift.platform).filter((value): value is string => Boolean(value)))].sort()
  const chartData = (summary?.periods || []).map(period => ({
    label: dateFormat(period.periodStart), gross: period.grossEarnings,
  }))

  function openAdd() {
    setDialogShift(null)
    setDialogRevision(revision => revision + 1)
    saveShift.reset()
    document.querySelector<HTMLDialogElement>('#shift-dialog')?.showModal()
  }

  function openEdit(shift: Shift) {
    setDialogShift(shift)
    setDialogRevision(revision => revision + 1)
    saveShift.reset()
    document.querySelector<HTMLDialogElement>('#shift-dialog')?.showModal()
  }

  if (!authReady) return <main className="center-state"><div className="loader"/><p>Connecting securely…</p></main>
  if (!authenticated) return <SignIn onSignIn={() => void keycloak.login({ redirectUri: window.location.href })} />
  if (profileQuery.isLoading) return <main className="center-state"><div className="loader"/><p>Loading your income…</p></main>
  if (needsProfile) return <ProfileSetup onSaved={profile => {
    void queryClient.setQueryData(['profile'], profile)
    void queryClient.invalidateQueries({ queryKey: ['profile'] })
  }} />
  if (profileQuery.isError) return <ErrorScreen message={profileQuery.error.message} retry={() => void profileQuery.refetch()} />

  return (
    <div className="app-shell">
      <header className="topbar">
        <a className="brand" href="#income" aria-label="Take Home income overview"><span className="brand-mark">↗</span><span>take home</span></a>
        <nav className="main-nav" aria-label="Main navigation"><a className="active" href="#income">Income</a><a href="#shifts">Shifts</a></nav>
        <div className="account-actions"><span className="currency-pill">{currency}</span><button className="avatar" type="button" aria-label="Sign out" title="Sign out" onClick={() => void keycloak.logout({ redirectUri: window.location.origin })}>↗</button></div>
      </header>

      <main className="page" id="income">
        <section className="page-heading"><div><p className="eyebrow">YOUR MONEY, CLEARLY</p><h1>Income overview</h1><p className="subhead">A clear view of what you’ve earned.</p></div><button className="primary" type="button" onClick={openAdd}><span>＋</span> Add shift</button></section>

        <section className="filters" aria-label="Income filters">
          <div className="quick-ranges" role="group" aria-label="Quick date range">
            {(['day', 'week', 'month', 'year'] as const).map(item => <button key={item} type="button" className={range.from === quickRange(item).from && range.to === quickRange(item).to ? 'selected' : ''} onClick={() => setRange(quickRange(item))}>{item === 'day' ? 'Today' : `This ${item}`}</button>)}
          </div>
          <span className="filter-divider"/>
          <label className="filter-field">From <input type="date" value={range.from} onChange={e => setRange(current => ({ ...current, from: e.target.value }))}/></label>
          <label className="filter-field">To <input type="date" value={range.to} onChange={e => setRange(current => ({ ...current, to: e.target.value }))}/></label>
          <label className="filter-field">Group by <select value={grouping} onChange={e => setGrouping(e.target.value as Grouping)}><option value="DAY">Day</option><option value="WEEK">Week</option><option value="MONTH">Month</option><option value="YEAR">Year</option></select></label>
        </section>

        {!rangeIsValid && <div className="inline-alert error">Choose a valid start and end date. The start date must be on or before the end date.</div>}
        {summaryQuery.isError && <div className="inline-alert error">Couldn’t load the income summary. <button type="button" onClick={() => void summaryQuery.refetch()}>Try again</button></div>}

        <section className="metric-grid" aria-label="Income summary">
          <MetricCard label="Gross earned" value={currencyFormat(currency, totals.gross)} detail="Base + incentives + bonuses" icon="↗"/>
          <MetricCard label="Hours worked" value={`${totals.hours.toFixed(3)} h`} detail="Recorded shift time" icon="◷"/>
          <MetricCard label="Gross per hour" value={totals.hours ? currencyFormat(currency, averageHour) : '—'} detail="Weighted by total hours" icon="⌁"/>
          <MetricCard label="Gross per km" value={averageKm == null ? '—' : currencyFormat(currency, averageKm)} detail="Shifts with distance recorded" icon="↗"/>
          <MetricCard label="Work distance" value={`${new Intl.NumberFormat('en-IN', { maximumFractionDigits: 1 }).format(totals.distance)} km`} detail="Where distance was recorded" icon="⌖"/>
        </section>

        <section className="panel chart-panel">
          <div className="panel-heading"><div><h2>Income over time</h2><p className="panel-subtitle">Historical recorded gross earnings</p></div><span className="chart-legend"><i/> Gross earnings</span></div>
          {summaryQuery.isLoading ? <div className="chart-loading">Loading chart…</div> : chartData.length ? <Suspense fallback={<div className="chart-loading">Loading chart…</div>}><IncomeChart data={chartData} currency={currency}/></Suspense> : <div className="chart-empty">No earnings in this date range yet.</div>}
        </section>

        <section className="panel records-panel" id="shifts">
          <div className="records-heading"><div><h2>Shift records</h2><p className="panel-subtitle">Filter and review shifts in this date range.</p></div><button className="secondary add-small" type="button" onClick={openAdd}>＋ Add shift</button></div>
          <div className="table-controls">
            <label className="search-wrap"><span aria-hidden="true">⌕</span><input type="search" value={platformSearch} onChange={e => setPlatformSearch(e.target.value)} placeholder="Search platform" aria-label="Search platform"/></label>
            <label className="visually-hidden" htmlFor="platform-filter">Filter platform</label><select id="platform-filter" value={platformFilter} onChange={e => setPlatformFilter(e.target.value)}><option value="all">All platforms</option>{platforms.map(platform => <option key={platform}>{platform}</option>)}</select>
            <label className="visually-hidden" htmlFor="shift-sort">Sort shifts</label><select id="shift-sort" value={sort} onChange={e => setSort(e.target.value as typeof sort)}><option value="newest">Newest first</option><option value="oldest">Oldest first</option><option value="highest">Highest gross</option></select>
          </div>
          {shiftsQuery.isError && <div className="inline-alert error">Couldn’t load shifts. <button type="button" onClick={() => void shiftsQuery.refetch()}>Try again</button></div>}
          {deleteShift.isError && <div className="inline-alert error">Couldn’t delete the shift. {deleteShift.error.message}</div>}
          <div className="table-scroll"><table><thead><tr><th>Date / time</th><th>Platform</th><th>Hours</th><th>Distance</th><th>Base</th><th>Incentives</th><th>Bonuses</th><th>Gross</th><th>Gross / hour</th><th>Gross / km</th><th>Actions</th></tr></thead>
            <tbody>{visibleShifts.map(shift => <tr key={shift.id}>
              <td><strong>{dateFormat(shift.workDate)}</strong><span className="table-sub">{shift.startTime && shift.endTime ? `${shift.startTime.slice(0,8)} – ${shift.endTime.slice(0,8)}${shift.endTime < shift.startTime ? ' · next day' : ''}` : 'Time not recorded'}</span></td>
              <td><span className="platform-label"><i>{(shift.platform || 'O').slice(0,1).toUpperCase()}</i>{shift.platform || 'Other'}</span></td>
              <td className="numeric">{shift.workedHours.toFixed(3)} h</td><td className="numeric">{shift.distanceKm == null ? '—' : `${shift.distanceKm} km`}</td>
              <td className="numeric">{currencyFormat(currency, shift.baseEarnings)}</td><td className="numeric">{currencyFormat(currency, shift.incentives)}</td><td className="numeric">{currencyFormat(currency, shift.bonuses)}</td>
              <td className="numeric strong">{currencyFormat(currency, shift.grossEarnings)}</td><td className="numeric rate">{currencyFormat(currency, shift.grossPerHour)}</td><td className="numeric rate">{shift.grossPerKm == null ? '—' : currencyFormat(currency, shift.grossPerKm)}</td>
              <td><div className="row-actions"><button type="button" onClick={() => openEdit(shift)} aria-label={`Edit shift from ${dateFormat(shift.workDate)}`}>Edit</button><button type="button" className="delete-action" onClick={() => { if (window.confirm('Delete this shift?')) deleteShift.mutate(shift.id) }}>Delete</button></div></td>
            </tr>)}</tbody></table>
            {!shiftsQuery.isLoading && visibleShifts.length === 0 && <div className="table-empty">{allShifts.length ? 'No shifts match these filters.' : 'No shifts recorded in this date range.'}</div>}
          </div>
          <div className="table-footer"><span>{shiftsQuery.isLoading ? 'Loading shifts…' : `${visibleShifts.length} shift${visibleShifts.length === 1 ? '' : 's'}`}</span><span>Showing all records · no pagination</span></div>
        </section>
        <p className="page-footnote">Income summaries show recorded gross earnings. Hours may include overlapping app availability.</p>
      </main>

      <ShiftDialog key={dialogRevision} shift={dialogShift} currency={currency} error={saveShift.error} saving={saveShift.isPending}
        onClose={() => { document.querySelector<HTMLDialogElement>('#shift-dialog')?.close(); setDialogShift(null); saveShift.reset() }}
        onSubmit={input => saveShift.mutate(input)} />
      {notice && <div className="toast" role="status">{notice}<button type="button" aria-label="Dismiss" onClick={() => setNotice('')}>×</button></div>}
    </div>
  )
}

function quickRange(kind: 'day' | 'week' | 'month' | 'year'): Range {
  const today = new Date()
  const from = new Date(today)
  if (kind === 'week') from.setDate(today.getDate() - ((today.getDay() + 6) % 7))
  if (kind === 'month') from.setDate(1)
  if (kind === 'year') from.setMonth(0, 1)
  return { from: localDate(from), to: localDate(today) }
}

function MetricCard({ label, value, detail, icon }: { label: string; value: string; detail: string; icon: string }) {
  return <article className="metric-card"><div className="metric-top"><span>{label}</span><i>{icon}</i></div><strong>{value}</strong><small>{detail}</small></article>
}

function SignIn({ onSignIn }: { onSignIn: () => void }) {
  return <main className="sign-in-page"><div className="sign-in-card"><div className="brand"><span className="brand-mark">↗</span><span>take home</span></div><p className="eyebrow">YOUR MONEY, CLEARLY</p><h1>Keep your work income in view.</h1><p>Track shift earnings and see how your income changes over time.</p><button className="primary" type="button" onClick={onSignIn}>Continue with secure sign in <span>→</span></button><small>Your account is protected with secure sign-in.</small></div><span className="sign-in-decoration deco-one"/><span className="sign-in-decoration deco-two"/></main>
}

function ProfileSetup({ onSaved }: { onSaved: (profile: WorkerProfile) => void }) {
  const [currency, setCurrency] = useState('INR')
  const [timeZone, setTimeZone] = useState(Intl.DateTimeFormat().resolvedOptions().timeZone || 'Asia/Kolkata')
  const [error, setError] = useState('')
  const mutation = useMutation({ mutationFn: api.saveProfile, onSuccess: onSaved, onError: e => setError(e.message) })
  return <main className="profile-page"><form className="profile-card" onSubmit={event => { event.preventDefault(); setError(''); mutation.mutate({ currency: currency.toUpperCase(), timeZone }) }}>
    <div className="brand"><span className="brand-mark">↗</span><span>take home</span></div><p className="eyebrow">ONE QUICK SETUP</p><h1>Set up your profile</h1><p>Choose how earnings and dates should appear.</p>
    <label className="form-field">Currency code<input required minLength={3} maxLength={3} pattern="[A-Za-z]{3}" value={currency} onChange={e => setCurrency(e.target.value)} autoCapitalize="characters"/><small>Amounts will be formatted in this currency. INR is the local default.</small></label>
    <label className="form-field">Time zone<input required value={timeZone} onChange={e => setTimeZone(e.target.value)}/><small>Used to label reporting dates and shifts.</small></label>
    {error && <div className="inline-alert error">{error}</div>}<button className="primary full-button" type="submit" disabled={mutation.isPending}>{mutation.isPending ? 'Saving…' : 'Save profile'}</button>
  </form></main>
}

function ErrorScreen({ message, retry }: { message: string; retry: () => void }) {
  return <main className="center-state"><div className="error-mark">!</div><h1>We couldn’t load your profile</h1><p>{message}</p><button className="primary" type="button" onClick={retry}>Try again</button></main>
}

function ShiftDialog({ shift, currency, error, saving, onClose, onSubmit }: {
  shift: Shift | null; currency: string; error: Error | null; saving: boolean; onClose: () => void; onSubmit: (value: ShiftInput) => void
}) {
  const [workDate, setWorkDate] = useState(shift?.workDate ?? INITIAL_WORK_DATE)
  const [startTime, setStartTime] = useState(shift ? shift.startTime ?? '' : '09:00:00')
  const [endTime, setEndTime] = useState(shift ? shift.endTime ?? '' : '17:00:00')
  const [platform, setPlatform] = useState(shift?.platform ?? '')
  const [distanceKm, setDistanceKm] = useState(shift?.distanceKm == null ? '' : String(shift.distanceKm))
  const [base, setBase] = useState(shift ? String(shift.baseEarnings) : '')
  const [incentives, setIncentives] = useState(shift ? String(shift.incentives) : '0')
  const [bonuses, setBonuses] = useState(shift ? String(shift.bonuses) : '0')
  const [validation, setValidation] = useState('')
  const hours = durationHours(startTime, endTime)
  const overnight = Boolean(startTime && endTime && endTime < startTime)

  function submit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    if (hours <= 0 || hours > 24) { setValidation('Shift duration must be more than 0 and no longer than 24 hours.'); return }
    if ([base, incentives || '0', bonuses || '0'].some(value => Number(value) < 0 || !/^\d{1,6}(\.\d{1,4})?$/.test(value))) {
      setValidation('Enter non-negative amounts with up to 4 decimal places.'); return
    }
    const grossMinor = [base, incentives || '0', bonuses || '0'].reduce((sum, value) => sum + toMinorUnits(value), 0n)
    if (grossMinor > 1000000000n) { setValidation(`Gross per shift cannot exceed ${currencyFormat(currency, 100000)}.`); return }
    if (distanceKm && (!/^\d{1,9}(\.\d{1,3})?$/.test(distanceKm) || Number(distanceKm) < 0)) { setValidation('Distance must be non-negative with up to 3 decimal places.'); return }
    setValidation('')
    onSubmit({ workDate, startTime, endTime, distanceKm: distanceKm ? Number(distanceKm) : null, platform: platform.trim() || null,
      baseEarnings: Number(base), incentives: Number(incentives || 0), bonuses: Number(bonuses || 0) })
  }

  return <dialog id="shift-dialog" className="shift-dialog" onClick={event => { if (event.target === event.currentTarget) onClose() }}>
    <form onSubmit={submit}>
      <div className="dialog-heading"><div><p className="eyebrow">SHIFT DETAILS</p><h2>{shift ? 'Edit shift' : 'Add shift'}</h2><p className="panel-subtitle">Enter the shift timing and earnings.</p></div><button className="icon-button" type="button" onClick={onClose} aria-label="Close dialog">×</button></div>
      <div className="dialog-fields">
        <label className="form-field">Reporting date<input type="date" required value={workDate} onChange={e => setWorkDate(e.target.value)}/><small>Choose which day this shift belongs to.</small></label>
        <div className="time-fields"><label className="form-field">Start time<input type="time" step="1" required value={startTime} onChange={e => setStartTime(e.target.value)}/></label><label className="form-field">End time<input type="time" step="1" required value={endTime} onChange={e => setEndTime(e.target.value)}/></label></div>
        <div className="duration-preview"><span>Calculated duration</span><strong>{hours.toFixed(3)} hours</strong>{overnight && <small>Ends the following day</small>}<small>Rounded to the nearest 0.001 hour (3.6 seconds).</small></div>
        <label className="form-field">Platform (optional)<input maxLength={120} value={platform} onChange={e => setPlatform(e.target.value)} placeholder="e.g. Zomato"/></label>
        <label className="form-field">Work distance in km (optional)<input type="number" min="0" max="999999999.999" step="0.001" value={distanceKm} onChange={e => setDistanceKm(e.target.value)} placeholder="0"/></label>
        <div className="amount-grid"><label className="form-field">Base earnings<input inputMode="decimal" required value={base} onChange={e => setBase(e.target.value)} placeholder="0.00"/></label><label className="form-field">Incentives<input inputMode="decimal" required value={incentives} onChange={e => setIncentives(e.target.value)} placeholder="0.00"/></label><label className="form-field">Bonuses<input inputMode="decimal" required value={bonuses} onChange={e => setBonuses(e.target.value)} placeholder="0.00"/></label></div>
        <div className="gross-preview"><span>Shift gross</span><strong>{currencyFormat(currency, (Number(base) || 0) + (Number(incentives) || 0) + (Number(bonuses) || 0))}</strong><small>Maximum gross per shift: {currencyFormat(currency, 100000)}</small></div>
        {(validation || error) && <div className="inline-alert error">{validation || error?.message}</div>}
      </div>
      <div className="dialog-footer"><span className="currency-note">Currency · {currency}</span><div><button className="secondary" type="button" onClick={onClose}>Cancel</button><button className="primary" type="submit" disabled={saving}>{saving ? 'Saving…' : 'Save shift'}</button></div></div>
    </form>
  </dialog>
}

function toMinorUnits(value: string) {
  const [whole, fraction = ''] = value.split('.')
  return BigInt(whole || '0') * 10000n + BigInt((fraction + '0000').slice(0, 4))
}

export default App
