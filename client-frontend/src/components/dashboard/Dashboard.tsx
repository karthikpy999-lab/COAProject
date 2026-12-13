import type { CSSProperties } from 'react'
import { useEffect, useMemo, useRef, useState } from 'react'
import type { Route } from '../../App'
import { STATION_SUGGESTIONS, timetablePreviewRows } from './timetableData'
import { LocomotiveHero } from './LocomotiveHero'
import { api } from '../../services/api'
import type { AvailabilityResponse, BookingResponse, RefundResponse, TrainSearchResult } from '../../types/client'
import './Dashboard.css'

type Props = { route: Route; onNavigate: (route: Route) => void; reveal: boolean; reducedMotion: boolean }
const navItems: { id: Route; label: string; icon: string }[] = [
  { id: 'home', label: 'Home', icon: 'home' }, { id: 'search', label: 'Train Search', icon: 'search' }, { id: 'availability', label: 'Seat Availability', icon: 'seat' },
  { id: 'booking', label: 'Booking', icon: 'book' }, { id: 'pnr', label: 'PNR Enquiry', icon: 'pnr' }, { id: 'refund', label: 'Refund', icon: 'refund' },
  { id: 'bookings', label: 'My Bookings', icon: 'ticket' }, { id: 'help', label: 'Help & Support', icon: 'help' }, { id: 'about', label: 'About RAILCORE', icon: 'about' },
]

function Icon({ name }: { name: string }) {
  const c = { width: 18, height: 18, viewBox: '0 0 24 24', 'aria-hidden': true as const, focusable: 'false' as const }
  switch (name) {
    case 'home': return <svg {...c}><path d="M3 10.5 12 3l9 7.5"/><path d="M5 9.5V21h14V9.5"/></svg>
    case 'search': return <svg {...c}><circle cx="11" cy="11" r="7"/><path d="m20 20-3.5-3.5"/></svg>
    case 'seat': return <svg {...c}><path d="M7 3h7a3 3 0 0 1 3 3v7H7z"/><path d="M7 13h12v4H7a2 2 0 0 1-2-2v-1a1 1 0 0 1 1-1Z"/><path d="M9 17v4M17 17v4"/></svg>
    case 'book': return <svg {...c}><path d="M7 3h10l2 2v16H7a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2Z"/><path d="M9 12h6M9 16h6M9 8h4"/></svg>
    case 'pnr': return <svg {...c}><rect x="3" y="5" width="18" height="14" rx="2"/><path d="M7 9h4M7 13h2M15 9h2M14 13h3"/></svg>
    case 'refund': return <svg {...c}><path d="M3 7h12a4 4 0 0 1 0 8H7"/><path d="m7 11-4 4 4 4"/></svg>
    case 'ticket': return <svg {...c}><path d="M3 8h18v3a2 2 0 0 0 0 4v3H3v-3a2 2 0 0 0 0-4Z"/><path d="M9 8v8"/></svg>
    case 'help': return <svg {...c}><circle cx="12" cy="12" r="9"/><path d="M9.5 9a2.8 2.8 0 0 1 5 .8c0 1.8-2.5 2.2-2.5 4"/><circle cx="12" cy="17" r=".8" fill="currentColor" stroke="none"/></svg>
    case 'about': return <svg {...c}><circle cx="12" cy="12" r="9"/><path d="M12 7v.01M12 11v6"/></svg>
    case 'menu': return <svg {...c}><path d="M4 7h16M4 12h16M4 17h16"/></svg>
    case 'bell': return <svg {...c}><path d="M12 4a3 3 0 0 0-3 3v2.5c0 .8-.3 1.6-.9 2.2L7 13h10l-1.1-1.3c-.6-.6-.9-1.4-.9-2.2V7a3 3 0 0 0-3-3Z"/><path d="M9.5 17a2.7 2.7 0 0 0 5 0"/></svg>
    case 'user': return <svg {...c}><path d="M20 21a8 8 0 0 0-16 0"/><circle cx="12" cy="8" r="4"/></svg>
    case 'settings': return <svg {...c}><path d="M12 8.5a3.5 3.5 0 1 0 0 7 3.5 3.5 0 0 0 0-7Z"/><path d="M19 12a7 7 0 0 0-.1-1l2-1.5-1.8-3.1-2.3.8a7 7 0 0 0-1.7-1l-.3-2.4h-3.6l-.3 2.4a7 7 0 0 0-1.7 1l-2.3-.8L5.1 9.5l2 1.5a7.2 7.2 0 0 0 0 2l-2 1.5 1.8 3.1 2.3-.8c.5.4 1.1.8 1.7 1l.3 2.4h3.6l.3-2.4c.6-.2 1.2-.6 1.7-1l2.3.8 1.8-3.1-2-1.5c.1-.3.1-.7.1-1Z"/></svg>
    case 'swap': return <svg {...c}><path d="M7 7h11l-3-3M18 17H7l3 3"/></svg>
    default: return <svg {...c}><circle cx="12" cy="12" r="8"/></svg>
  }
}

type FormState = { from: string; to: string; date: string; travelClass: string; quota: string; passengers: string; preference: string; concession: string; accessibility: string[] }
const initialForm: FormState = { from: 'MAS - MGR Chennai Central', to: 'SBC - KSR Bengaluru', date: '', travelClass: 'Chair Car (CC)', quota: 'General', passengers: '1', preference: 'General', concession: 'None', accessibility: [] }
function getScopeKey() { const k = 'railcore_demo_scope'; let v = localStorage.getItem(k); if (!v) { v = 'demo-' + Math.random().toString(36).slice(2, 10); localStorage.setItem(k, v); } return v }
function useIstClock() { const [now, setNow] = useState(() => new Date()); useEffect(() => { const t = window.setInterval(() => setNow(new Date()), 1000); return () => window.clearInterval(t) }, []); return useMemo(() => { const time = new Intl.DateTimeFormat('en-IN', { timeZone: 'Asia/Kolkata', hour: '2-digit', minute: '2-digit', second: '2-digit', hour12: false }).format(now); const date = new Intl.DateTimeFormat('en-IN', { timeZone: 'Asia/Kolkata', weekday: 'long', day: '2-digit', month: 'long', year: 'numeric' }).format(now); return { time, date } }, [now]) }
function statusClass(s: string) { const v = (s || '').toUpperCase(); if (['AVAILABLE', 'CONFIRMED', 'COMPLETED'].includes(v)) return 'ok'; if (['LIMITED', 'RAC', 'WL', 'INITIATED'].includes(v)) return 'warn'; if (['NOT_AVAILABLE', 'CANCELLED', 'REJECTED', 'REFUNDED'].includes(v)) return 'bad'; return 'neutral' }

export function Dashboard({ route, onNavigate, reveal, reducedMotion }: Props) {
  const revealClass = reveal ? 'is-revealed' : 'will-reveal'
  const d = (ms: number): CSSProperties => (reveal || reducedMotion ? {} : ({ ['--delay' as string]: `${ms}ms` } as CSSProperties))
  const ist = useIstClock()
  const [sidebarOpen, setSidebarOpen] = useState(false)
  const [desktopCompact, setDesktopCompact] = useState(false)
  const [openPanel, setOpenPanel] = useState<'none' | 'notifications' | 'account' | 'preferences'>('none')
  const [form, setForm] = useState<FormState>({ ...initialForm, date: new Date(Date.now() + 86400000).toISOString().slice(0, 10) })
  const [formErrors, setFormErrors] = useState<string[]>([])
  const [formNotice, setFormNotice] = useState<string | null>(null)
  const [mobile, setMobile] = useState(() => typeof window !== 'undefined' ? window.innerWidth <= 980 : false)
  const headerRef = useRef<HTMLDivElement>(null)

  const [searchResults, setSearchResults] = useState<TrainSearchResult[]>([])
  const [availability, setAvailability] = useState<AvailabilityResponse | null>(null)
  const [booking, setBooking] = useState<BookingResponse | null>(null)
  const [pnrResult, setPnrResult] = useState<BookingResponse | null>(null)
  const [refundResult, setRefundResult] = useState<RefundResponse | null>(null)
  const [history, setHistory] = useState<BookingResponse[]>([])
  const [selectedTrain, setSelectedTrain] = useState<TrainSearchResult | null>(null)
  const [loading, setLoading] = useState<string | null>(null)
  const [error, setError] = useState<string | null>(null)
  const [pnrInput, setPnrInput] = useState('')
  const [passengerName, setPassengerName] = useState('Demo Passenger')
  const scopeKey = useMemo(getScopeKey, [])

  useEffect(() => { const onResize = () => setMobile(window.innerWidth <= 980); window.addEventListener('resize', onResize); return () => window.removeEventListener('resize', onResize) }, [])
  useEffect(() => { const onDoc = (e: MouseEvent) => { if (!headerRef.current?.contains(e.target as Node)) setOpenPanel('none') }; const onKey = (e: KeyboardEvent) => { if (e.key === 'Escape') { setOpenPanel('none'); setSidebarOpen(false) } }; document.addEventListener('mousedown', onDoc); document.addEventListener('keydown', onKey); return () => { document.removeEventListener('mousedown', onDoc); document.removeEventListener('keydown', onKey) } }, [])
  useEffect(() => { if (mobile) setSidebarOpen(false) }, [route, mobile])
  useEffect(() => { if (route === 'bookings') void loadHistory() }, [route])

  const toggleSidebar = () => { if (mobile) setSidebarOpen((v) => !v); else setDesktopCompact((v) => !v) }
  const go = (r: Route) => { onNavigate(r); setOpenPanel('none'); if (mobile) setSidebarOpen(false); setError(null) }
  const updateField = (k: keyof FormState, value: string) => { setForm((p) => ({ ...p, [k]: value })); setFormErrors([]); setFormNotice(null); setError(null) }
  const toggleAccess = (value: string) => { setForm((p) => ({ ...p, accessibility: p.accessibility.includes(value) ? p.accessibility.filter((x) => x !== value) : [...p.accessibility, value] })) }
  const swapStations = () => { setForm((p) => ({ ...p, from: p.to, to: p.from })); setFormErrors([]); setFormNotice(null) }
  const today = new Date().toISOString().slice(0, 10)

  function validateSearch() {
    const errs: string[] = []
    if (!form.from.trim()) errs.push('From station is required.')
    if (!form.to.trim()) errs.push('To station is required.')
    if (form.from.trim() && form.to.trim() && form.from.trim().toLowerCase() === form.to.trim().toLowerCase()) errs.push('From and To stations must be different.')
    if (!form.date) errs.push('Journey date is required.')
    if (!form.passengers || Number(form.passengers) < 1) errs.push('Passenger count must be at least 1.')
    setFormErrors(errs); return errs.length === 0
  }

  async function runSearch(e?: React.FormEvent) {
    e?.preventDefault(); if (!validateSearch()) return
    setLoading('search'); setError(null); setFormNotice(null)
    try {
      const res = await api.search({ fromStation: form.from, toStation: form.to, journeyDate: form.date, travelClass: form.travelClass, quota: form.quota, passengers: Number(form.passengers) })
      setSearchResults(res.data); setAvailability(null); setBooking(null)
      setFormNotice(res.data.length ? `Found ${res.data.length} illustrative train option(s). Results are simulated demo data.` : 'No illustrative trains matched. Try MAS to SBC (CC/2S) or SBC to NDLS (SL/3A/2A/1A).')
      if (route === 'home') onNavigate('search')
    } catch (err: any) { setError(err.message || 'Search failed') } finally { setLoading(null) }
  }

  async function checkAvailability(train?: TrainSearchResult) {
    const t = train || selectedTrain; if (!t) { setError('Select a train first.'); return }
    setSelectedTrain(t); setLoading('availability'); setError(null)
    try {
      const res = await api.availability({ trainServiceId: t.trainServiceId, journeyDate: form.date, travelClass: form.travelClass, quota: form.quota, passengers: Number(form.passengers) })
      setAvailability(res.data); onNavigate('availability')
    } catch (err: any) { setError(err.message || 'Availability check failed') } finally { setLoading(null) }
  }

  async function doBook(e?: React.FormEvent) {
    e?.preventDefault(); if (!selectedTrain) { setError('Select a train from search results first.'); return }
    if (!passengerName.trim()) { setError('Passenger name is required.'); return }
    setLoading('booking'); setError(null)
    try {
      const res = await api.book({ clientScopeKey: scopeKey, trainServiceId: selectedTrain.trainServiceId, journeyDate: form.date, travelClass: form.travelClass, quota: form.quota, passengerCount: Number(form.passengers), passengerName: passengerName.trim() })
      setBooking(res.data); setPnrInput(res.data.pnr); setPnrResult(res.data); onNavigate('booking')
      await loadHistory()
    } catch (err: any) { setError(err.message || 'Booking failed') } finally { setLoading(null) }
  }

  async function lookupPnr(e?: React.FormEvent) {
    e?.preventDefault(); if (!pnrInput.trim()) { setError('Enter a PNR.'); return }
    setLoading('pnr'); setError(null)
    try { const res = await api.pnr(pnrInput.trim()); setPnrResult(res.data); onNavigate('pnr') } catch (err: any) { setError(err.message || 'PNR lookup failed'); setPnrResult(null) } finally { setLoading(null) }
  }

  async function doRefund(e?: React.FormEvent) {
    e?.preventDefault(); const p = (pnrInput.trim() || booking?.pnr || '').trim(); if (!p) { setError('Enter a PNR to cancel/refund.'); return }
    setLoading('refund'); setError(null)
    try {
      const res = await api.refund({ pnr: p, reason: 'Passenger requested simulated cancellation/refund' })
      setRefundResult(res.data); setPnrInput(p); try { const pnr = await api.pnr(p); setPnrResult(pnr.data); } catch { /* ignore */ }
      await loadHistory(); onNavigate('refund')
    } catch (err: any) { setError(err.message || 'Refund failed') } finally { setLoading(null) }
  }

  async function loadHistory() {
    setLoading('history'); setError(null)
    try { const res = await api.history(scopeKey); setHistory(res.data) } catch (err: any) { setError(err.message || 'Could not load booking history') } finally { setLoading(null) }
  }

  function beginBooking(train: TrainSearchResult) { setSelectedTrain(train); onNavigate('booking'); setError(null) }

  const workflow = <div className="workflow-strip reveal-item" style={d(200)} aria-label="Passenger workflow"><span className="workflow-step"><strong>1.</strong> Search</span><span className="workflow-step"><strong>2.</strong> Availability</span><span className="workflow-step"><strong>3.</strong> Simulated booking</span><span className="workflow-step"><strong>4.</strong> PNR lookup</span><span className="workflow-step"><strong>5.</strong> Refund / history</span><span className="sim-pill">Simulated only — no real tickets/payments</span></div>

  const searchForm = (showTitle: boolean) => (
    <section className="search-panel reveal-item" style={d(260)} aria-labelledby="search-title">
      <div className="panel-head">
        <div>{showTitle && <p className="panel-kicker">BOOK TICKETS</p>}<h3 id="search-title" className="panel-head__title">Search trains</h3><p className="panel-head__sub">Find illustrative demo trains by station, date, class, quota, and passenger needs.</p></div>
        <span className="sim-badge">Simulated search</span>
      </div>
      <form className="search-form" onSubmit={runSearch}>
        <div className="search-grid search-grid--pro">
          <label className="field"><span className="field__label">From station</span><input className="field__input" list="station-list" placeholder="Source station" value={form.from} onChange={(e) => updateField('from', e.target.value)} autoComplete="off" /></label>
          <div className="swap-wrap"><button type="button" className="swap-btn" aria-label="Swap source and destination stations" onClick={swapStations}><Icon name="swap" /></button></div>
          <label className="field"><span className="field__label">To station</span><input className="field__input" list="station-list" placeholder="Destination station" value={form.to} onChange={(e) => updateField('to', e.target.value)} autoComplete="off" /></label>
          <label className="field"><span className="field__label">Journey date</span><input className="field__input" type="date" min={today} value={form.date} onChange={(e) => updateField('date', e.target.value)} /></label>
          <label className="field"><span className="field__label">Travel class</span><select className="field__input" value={form.travelClass} onChange={(e) => updateField('travelClass', e.target.value)}><option>Chair Car (CC)</option><option>Second Sitting (2S)</option><option>Sleeper (SL)</option><option>AC 3 Tier (3A)</option><option>AC 2 Tier (2A)</option><option>AC First Class (1A)</option></select></label>
          <label className="field"><span className="field__label">Quota</span><select className="field__input" value={form.quota} onChange={(e) => updateField('quota', e.target.value)}><option>General</option><option>Tatkal</option><option>Premium Tatkal</option><option>Ladies</option><option>Senior Citizen</option></select></label>
          <label className="field"><span className="field__label">Passenger count</span><input className="field__input" type="number" min={1} max={6} value={form.passengers} onChange={(e) => updateField('passengers', e.target.value)} /></label>
          <label className="field"><span className="field__label">Passenger preference</span><select className="field__input" value={form.preference} onChange={(e) => updateField('preference', e.target.value)}><option>General</option><option>Senior Citizen</option><option>Divyangjan / Persons with Disabilities</option><option>Ladies</option></select></label>
          <label className="field"><span className="field__label">Pass / concession</span><select className="field__input" value={form.concession} onChange={(e) => updateField('concession', e.target.value)}><option>None</option><option>Railway pass (selection)</option><option>Concession category (selection)</option></select></label>
        </div>
        <datalist id="station-list">{STATION_SUGGESTIONS.map((s) => <option key={s} value={s} />)}</datalist>
        <details className="access-panel"><summary>Accessibility and assistance requests (optional)</summary><div className="access-panel__grid">{['Wheelchair assistance requested', 'Accessible boarding assistance', 'Lower-berth preference request', 'Other accessibility requirements'].map((opt) => (<label key={opt} className="check-row"><input type="checkbox" checked={form.accessibility.includes(opt)} onChange={() => toggleAccess(opt)} /><span>{opt}</span></label>))}</div><p className="search-hint">Requests are captured as preferences only. Availability/eligibility is not guaranteed in this demo.</p></details>
        {formErrors.length > 0 && <div className="form-errors" role="alert">{formErrors.map((er) => <div key={er}>{er}</div>)}</div>}
        <div className="search-actions"><button type="submit" className="btn-primary" disabled={loading === 'search'}>{loading === 'search' ? 'Searching…' : 'Search trains'}</button><p className="search-hint">Simulated demo search. No real IRCTC/live schedule is used.</p></div>
      </form>
    </section>
  )

  const resultsBlock = (searchResults.length > 0 || route === 'search') && (
    <section className="panel reveal-item" style={d(340)} aria-labelledby="results-title">
      <div className="panel-head"><div><p className="panel-kicker">SEARCH RESULTS</p><h3 id="results-title" className="panel-head__title">Illustrative train options</h3><p className="panel-head__sub">Select a train to check simulated availability or proceed to simulated booking.</p></div><span className="sim-badge">Illustrative only</span></div>
      {searchResults.length === 0 ? <div className="empty-block"><p className="muted">No results yet. Run a search to see illustrative demo trains.</p></div> : (
        <div className="table-wrap"><table className="table"><thead><tr><th>Train</th><th>Route</th><th>Dep</th><th>Arr</th><th>Duration</th><th>Classes</th><th>Fare (demo)</th><th>Action</th></tr></thead><tbody>
          {searchResults.map((t) => (
            <tr key={t.trainServiceId}>
              <td><div>{t.trainName}</div><div className="mono muted">{t.trainNumber}</div></td>
              <td className="mono">{t.sourceStationCode} → {t.destinationStationCode}</td>
              <td className="mono">{t.departureTime}</td><td className="mono">{t.arrivalTime}</td><td className="mono">{Math.floor(t.durationMinutes / 60)}h {t.durationMinutes % 60}m</td>
              <td>{(t.classes || []).join(', ')}</td><td className="mono">₹{t.baseFareInr}</td>
              <td><button type="button" className="table-btn" onClick={() => checkAvailability(t)}>Check availability</button><button type="button" className="table-btn" onClick={() => beginBooking(t)}>Book</button></td>
            </tr>
          ))}
        </tbody></table></div>
      )}
      <p className="search-hint">Labels: illustrative/simulated data. No real seat inventory or live train status.</p>
    </section>
  )

  return (
    <div className={`dashboard ${reveal ? 'dashboard--ready' : ''}`}>
      <div className="ambient" aria-hidden="true"><span className="ambient__photo" /><span className="ambient__overlay" /><span className="ambient__grid" /></div>
      {mobile && sidebarOpen && <button className="drawer-backdrop" aria-label="Close navigation menu" onClick={() => setSidebarOpen(false)} />}
      <aside className={`sidebar reveal-item ${mobile ? (sidebarOpen ? 'is-open' : '') : (desktopCompact ? 'is-compact' : '')}`} style={d(100)} aria-label="Primary navigation">
        <div className="brand"><div className="brand__row"><div className="brand__name">RAILCORE</div><div className="brand__dotmatrix" aria-hidden="true"><span className="accent" /><span /><span /><span /><span /><span className="accent" /><span /><span /><span /><span /><span /><span className="accent" /></div></div><div className="brand__sub">PASSENGER PORTAL</div><div className="brand__badge"><span className="brand__badge-dot" />ACADEMIC DEMO</div></div>
        <nav className="nav" aria-label="Client sections">
          {navItems.map((item) => (<button key={item.id} type="button" className={`nav__item ${route === item.id ? 'is-active' : ''}`} onClick={() => go(item.id)} aria-current={route === item.id ? 'page' : undefined} title={item.label}><span className="nav__icon"><Icon name={item.icon} /></span><span className="nav__label">{item.label}</span></button>))}
        </nav>
        <div className="sidebar__footer"><div className="conn" aria-label="Backend connection status"><span className="conn__dot is-online" aria-hidden="true" /><span className="conn__label nav__label">Backend</span><span className="conn__value nav__label">{api.base.replace('http://', '')}</span></div></div>
      </aside>

      <main className={`main ${revealClass}`}>
        <header className="topbar reveal-item" style={d(180)} ref={headerRef}>
          <div className="topbar__left"><button type="button" className="icon-btn menu-btn" aria-label={mobile ? (sidebarOpen ? 'Close menu' : 'Open menu') : (desktopCompact ? 'Expand sidebar' : 'Collapse sidebar')} aria-expanded={mobile ? sidebarOpen : !desktopCompact} onClick={toggleSidebar}><Icon name="menu" /></button><div><div className="topbar__eyebrow">RAILCORE / INDIAN RAILWAY PASSENGER PORTAL</div><h1 className="topbar__title">Plan your journey</h1></div></div>
          <div className="topbar__right">
            <div className="ist-clock" aria-label="Indian Standard Time"><span className="ist-clock__label">IST</span><span className="ist-clock__time mono">{ist.time}</span></div>
            <div className="header-actions">
              <div className="popover-wrap"><button type="button" className={`icon-btn ${openPanel === 'notifications' ? 'is-active' : ''}`} aria-label="Notifications" aria-haspopup="dialog" aria-expanded={openPanel === 'notifications'} onClick={() => setOpenPanel((p) => p === 'notifications' ? 'none' : 'notifications')}><Icon name="bell" /><span className="notif-dot" aria-hidden="true" /></button>{openPanel === 'notifications' && (<div className="popover popover--wide" role="dialog" aria-label="Notifications"><div className="popover__head"><strong>Notifications</strong><span className="popover__meta">Demo</span></div><div className="popover__body"><div className="notice-item"><span className="notice-dot notice-dot--info" /><div><div className="notice-item__title">Simulated portal active</div><div className="notice-item__text">Search, availability, booking, PNR and refund are connected to the local simulation backend.</div></div></div><div className="notice-item"><span className="notice-dot notice-dot--neutral" /><div><div className="notice-item__title">No real ticketing</div><div className="notice-item__text">All booking/PNR/refund actions are academic simulations only.</div></div></div></div></div>)}</div>
              <div className="popover-wrap"><button type="button" className={`icon-btn ${openPanel === 'account' ? 'is-active' : ''}`} aria-label="My Account" aria-haspopup="menu" aria-expanded={openPanel === 'account'} onClick={() => setOpenPanel((p) => p === 'account' ? 'none' : 'account')}><Icon name="user" /></button>{openPanel === 'account' && (<div className="popover" role="menu" aria-label="My Account"><div className="popover__head"><strong>My Account</strong><span className="popover__meta">Demo</span></div><div className="popover__body popover__body--menu"><button type="button" className="menu-action" role="menuitem" onClick={() => { setFormNotice(`Demo scope key: ${scopeKey}`); setOpenPanel('none') }}>Show demo scope key</button><button type="button" className="menu-action" role="menuitem" onClick={() => go('bookings')}>My Bookings</button></div></div>)}</div>
              <div className="popover-wrap"><button type="button" className={`icon-btn ${openPanel === 'preferences' ? 'is-active' : ''}`} aria-label="Preferences" aria-haspopup="dialog" aria-expanded={openPanel === 'preferences'} onClick={() => setOpenPanel((p) => p === 'preferences' ? 'none' : 'preferences')}><Icon name="settings" /></button>{openPanel === 'preferences' && (<div className="popover popover--wide" role="dialog" aria-label="Preferences"><div className="popover__head"><strong>Preferences</strong><span className="popover__meta">Local</span></div><div className="popover__body"><label className="pref-row"><span>Appearance</span><select className="pref-select" defaultValue="Light glass"><option>Light glass</option></select></label><label className="pref-row"><span>Backend</span><span className="mono muted">{api.base}</span></label></div></div>)}</div>
            </div>
          </div>
        </header>

        <div className="content">
          {formNotice && <div className="inline-note reveal-item" style={d(220)} role="status">{formNotice}</div>}
          {error && <div className="banner err reveal-item" style={d(220)} role="alert">{error}</div>}
          {workflow}

          {(route === 'home' || route === 'search') && (<>
            {route === 'home' && <section className="hero-grid reveal-item" style={d(260)}><div className="hero-copy"><p className="topbar__eyebrow">WELCOME TO RAILCORE</p><h2 className="welcome__title">A calmer way to plan rail travel.</h2><p className="welcome__text">Search illustrative trains, check simulated availability, make a simulated booking, get a synthetic PNR, and manage demo refunds/history.</p><div className="hero-meta"><span className="meta-pill"><span>Portal</span><strong>Passenger</strong></span><span className="meta-pill"><span>Mode</span><strong>Simulated demo</strong></span></div></div><LocomotiveHero reducedMotion={reducedMotion} /></section>}
            {searchForm(route === 'home')}
            {resultsBlock}
            {route === 'home' && <div className="two-col two-col--home"><section className="panel reveal-item" style={d(470)} aria-labelledby="quick-title"><div className="panel-head"><div><h3 id="quick-title" className="panel-head__title">Quick services</h3><p className="panel-head__sub">Common passenger actions.</p></div></div><div className="quick-grid quick-grid--inside"><button type="button" className="action-card" onClick={() => go('availability')}><div className="action-card__icon"><Icon name="seat" /></div><div className="action-card__title">Check availability</div><div className="action-card__desc">View simulated seat availability by train and class.</div></button><button type="button" className="action-card" onClick={() => go('pnr')}><div className="action-card__icon"><Icon name="pnr" /></div><div className="action-card__title">PNR enquiry</div><div className="action-card__desc">Check simulated booking status using PNR.</div></button><button type="button" className="action-card" onClick={() => go('refund')}><div className="action-card__icon"><Icon name="refund" /></div><div className="action-card__title">Refund</div><div className="action-card__desc">Request simulated cancellation/refund.</div></button><button type="button" className="action-card" onClick={() => go('bookings')}><div className="action-card__icon"><Icon name="ticket" /></div><div className="action-card__title">My bookings</div><div className="action-card__desc">See demo booking history for this browser.</div></button></div></section><section className="panel reveal-item" style={d(540)} aria-labelledby="clock-title"><div className="panel-head"><div><p className="panel-kicker">INDIAN RAILWAY TIME</p><h3 id="clock-title" className="panel-head__title">Current IST</h3><p className="panel-head__sub">System clock (Asia/Kolkata). Not train departure/arrival status.</p></div></div><div className="clock-card"><div className="clock-card__time mono">{ist.time}</div><div className="clock-card__date">{ist.date}</div><div className="clock-card__zone">Indian Standard Time (UTC+05:30)</div></div><div className="clock-note">Train times shown are illustrative schedule fields in demo data.</div></section></div>}
            {route === 'home' && <section className="panel reveal-item" style={d(640)} aria-labelledby="tt-title"><div className="panel-head"><div><p className="panel-kicker">TRAIN TIMETABLE</p><h3 id="tt-title" className="panel-head__title">Illustrative timetable preview</h3><p className="panel-head__sub">Sample records for interface preview only. Not live running status.</p></div><span className="sim-badge">Preview data</span></div><div className="table-wrap"><table className="table"><thead><tr><th>Train no.</th><th>Train name</th><th>From</th><th>To</th><th>Departure</th><th>Arrival</th><th>Duration</th><th>Running days</th></tr></thead><tbody>{timetablePreviewRows.map((r) => (<tr key={r.number + r.name}><td className="mono">{r.number}</td><td>{r.name}</td><td className="mono">{r.from}</td><td className="mono">{r.to}</td><td className="mono">{r.departure}</td><td className="mono">{r.arrival}</td><td className="mono">{r.duration}</td><td>{r.days}</td></tr>))}</tbody></table></div></section>}
          </>)}

          {route === 'availability' && <section className="panel reveal-item" style={d(260)}><div className="panel-head"><div><p className="panel-kicker">AVAILABILITY</p><h3 className="panel-head__title">Simulated seat availability</h3><p className="panel-head__sub">Check simulated availability for a selected illustrative train.</p></div><span className="sim-badge">Simulated</span></div>
            {!selectedTrain ? <div className="empty-block"><p className="muted">No train selected yet. Go to Train Search and choose a train.</p><div className="btn-row"><button className="btn-primary" type="button" onClick={() => go('search')}>Go to Search</button></div></div> : (
              <div className="stack">
                <div className="detail-grid">
                  <div className="detail-item"><span className="detail-label">Selected train</span><div className="detail-value">{selectedTrain.trainName} <span className="mono-inline">({selectedTrain.trainNumber})</span></div></div>
                  <div className="detail-item"><span className="detail-label">Route</span><div className="detail-value mono-inline">{selectedTrain.sourceStationCode} → {selectedTrain.destinationStationCode}</div></div>
                  <div className="detail-item"><span className="detail-label">Journey date</span><div className="detail-value">{form.date}</div></div>
                  <div className="detail-item"><span className="detail-label">Class / Quota / Passengers</span><div className="detail-value">{form.travelClass} / {form.quota} / {form.passengers}</div></div>
                </div>
                <div className="btn-row"><button className="btn-primary" type="button" onClick={() => checkAvailability()} disabled={loading === 'availability'}>{loading === 'availability' ? 'Checking…' : 'Check simulated availability'}</button><button className="btn-secondary" type="button" onClick={() => beginBooking(selectedTrain)}>Proceed to booking</button></div>
                {availability && <div className="banner info"><div className="result-head"><div><p className="result-head__title">Availability result <span className={`status-pill ${statusClass(availability.status)}`}>{availability.status}</span></p><p className="result-head__sub">{availability.message}</p></div><span className="sim-pill">Simulated</span></div><div className="detail-grid"><div className="detail-item"><span className="detail-label">Seats (simulated)</span><div className="detail-value">{availability.seatsAvailable}</div></div><div className="detail-item"><span className="detail-label">Train</span><div className="detail-value">{availability.trainName} ({availability.trainNumber})</div></div></div></div>}
              </div>
            )}
          </section>}

          {route === 'booking' && <section className="panel reveal-item" style={d(260)}><div className="panel-head"><div><p className="panel-kicker">BOOKING</p><h3 className="panel-head__title">Simulated booking</h3><p className="panel-head__sub">Create a simulated booking and receive a synthetic PNR. No real ticket is issued.</p></div><span className="sim-badge">Simulated</span></div>
            {!selectedTrain ? <div className="empty-block"><p className="muted">No train selected. Search and select a train first.</p><div className="btn-row"><button className="btn-primary" type="button" onClick={() => go('search')}>Go to Search</button></div></div> : (
              <form className="stack" onSubmit={doBook}>
                <div className="detail-grid">
                  <div className="detail-item"><span className="detail-label">Train</span><div className="detail-value">{selectedTrain.trainName} <span className="mono-inline">({selectedTrain.trainNumber})</span></div></div>
                  <div className="detail-item"><span className="detail-label">Route / Date</span><div className="detail-value">{selectedTrain.sourceStationCode} → {selectedTrain.destinationStationCode} / {form.date}</div></div>
                  <div className="detail-item"><span className="detail-label">Class / Quota</span><div className="detail-value">{form.travelClass} / {form.quota}</div></div>
                  <div className="detail-item"><span className="detail-label">Passengers</span><div className="detail-value">{form.passengers}</div></div>
                </div>
                <div className="form-grid-2"><label className="field field-span-2"><span className="field__label">Passenger name (demo)</span><input className="field__input" value={passengerName} onChange={e => setPassengerName(e.target.value)} maxLength={120} placeholder="Demo passenger name" /></label></div>
                <div className="banner info">This creates a <strong>simulated booking</strong> in the local demo backend. No real payment, ticket, or railway PNR is created.</div>
                <div className="btn-row"><button className="btn-primary" type="submit" disabled={loading === 'booking'}>{loading === 'booking' ? 'Booking…' : 'Confirm simulated booking'}</button><button className="btn-secondary" type="button" onClick={() => checkAvailability(selectedTrain)}>Check availability first</button></div>
              </form>
            )}
            {booking && <div className="banner ok" style={{ marginTop: 16 }}><div className="result-head"><div><p className="result-head__title">Booking confirmed (simulated) <span className={`status-pill ${statusClass(booking.bookingStatus)}`}>{booking.bookingStatus}</span></p><p className="result-head__sub">{booking.message}</p></div><span className="sim-pill">Synthetic PNR</span></div><div className="detail-grid"><div className="detail-item"><span className="detail-label">PNR</span><div className="detail-value mono-inline">{booking.pnr}</div></div><div className="detail-item"><span className="detail-label">Fare (simulated)</span><div className="detail-value">₹{booking.fareAmountInr} {booking.currency}</div></div><div className="detail-item"><span className="detail-label">Passenger</span><div className="detail-value">{booking.passengerName} ({booking.passengerCount})</div></div><div className="detail-item"><span className="detail-label">Train / Date</span><div className="detail-value">{booking.trainNumber} / {booking.journeyDate}</div></div></div><div className="btn-row"><button className="btn-secondary" type="button" onClick={() => { setPnrInput(booking.pnr); go('pnr') }}>View PNR</button><button className="btn-secondary" type="button" onClick={() => go('refund')}>Go to refund</button></div></div>}
          </section>}

          {route === 'pnr' && <section className="panel reveal-item" style={d(260)}><div className="panel-head"><div><p className="panel-kicker">PNR ENQUIRY</p><h3 className="panel-head__title">Check simulated PNR</h3><p className="panel-head__sub">Look up a synthetic PNR created by the simulated booking flow.</p></div><span className="sim-badge">Synthetic PNR</span></div>
            <form className="form-grid-2" onSubmit={lookupPnr}><label className="field"><span className="field__label">PNR</span><input className="field__input" value={pnrInput} onChange={e => setPnrInput(e.target.value.toUpperCase())} placeholder="e.g. RLC..." /></label><div className="field" style={{ justifyContent: 'end' }}><span className="field__label">&nbsp;</span><button className="btn-primary" type="submit" disabled={loading === 'pnr'}>{loading === 'pnr' ? 'Looking up…' : 'Lookup PNR'}</button></div></form>
            {pnrResult && <div className="result-panel"><div className="result-head"><div><p className="result-head__title">PNR status <span className={`status-pill ${statusClass(pnrResult.bookingStatus)}`}>{pnrResult.bookingStatus}</span></p><p className="result-head__sub">{pnrResult.message}</p></div><span className="sim-pill">Simulated record</span></div><div className="detail-grid"><div className="detail-item"><span className="detail-label">PNR</span><div className="detail-value mono-inline">{pnrResult.pnr}</div></div><div className="detail-item"><span className="detail-label">Passenger</span><div className="detail-value">{pnrResult.passengerName} ({pnrResult.passengerCount})</div></div><div className="detail-item"><span className="detail-label">Train</span><div className="detail-value">{pnrResult.trainName} ({pnrResult.trainNumber})</div></div><div className="detail-item"><span className="detail-label">Route</span><div className="detail-value">{pnrResult.sourceStation} → {pnrResult.destinationStation}</div></div><div className="detail-item"><span className="detail-label">Journey</span><div className="detail-value">{pnrResult.journeyDate} / {pnrResult.travelClass} / {pnrResult.quota}</div></div><div className="detail-item"><span className="detail-label">Fare (simulated)</span><div className="detail-value">₹{pnrResult.fareAmountInr} {pnrResult.currency}</div></div></div></div>}
          </section>}

          {route === 'refund' && <section className="panel reveal-item" style={d(260)}><div className="panel-head"><div><p className="panel-kicker">REFUND</p><h3 className="panel-head__title">Simulated cancellation / refund</h3><p className="panel-head__sub">Cancel a simulated booking and receive a simulated refund reference. No real money movement.</p></div><span className="sim-badge">Simulated</span></div>
            <form className="form-grid-2" onSubmit={doRefund}><label className="field"><span className="field__label">PNR</span><input className="field__input" value={pnrInput} onChange={e => setPnrInput(e.target.value.toUpperCase())} placeholder="Enter simulated PNR" /></label><div className="field" style={{ justifyContent: 'end' }}><span className="field__label">&nbsp;</span><button className="btn-primary" type="submit" disabled={loading === 'refund'}>{loading === 'refund' ? 'Processing…' : 'Request simulated refund'}</button></div></form>
            {refundResult && <div className="banner ok" style={{ marginTop: 16 }}><div className="result-head"><div><p className="result-head__title">Refund result <span className={`status-pill ${statusClass(refundResult.refundStatus)}`}>{refundResult.refundStatus}</span></p><p className="result-head__sub">{refundResult.message}</p></div><span className="sim-pill">No real money</span></div><div className="detail-grid"><div className="detail-item"><span className="detail-label">PNR</span><div className="detail-value mono-inline">{refundResult.pnr}</div></div><div className="detail-item"><span className="detail-label">Refund reference</span><div className="detail-value mono-inline">{refundResult.refundReference}</div></div><div className="detail-item"><span className="detail-label">Booking status</span><div className="detail-value"><span className={`status-pill ${statusClass(refundResult.bookingStatus)}`}>{refundResult.bookingStatus}</span></div></div><div className="detail-item"><span className="detail-label">Refund amount (simulated)</span><div className="detail-value">₹{refundResult.refundAmountInr} {refundResult.currency}</div></div></div></div>}
          </section>}

          {route === 'bookings' && <section className="panel reveal-item" style={d(260)}><div className="panel-head"><div><p className="panel-kicker">MY BOOKINGS</p><h3 className="panel-head__title">Demo booking history</h3><p className="panel-head__sub">Bookings for this browser demo scope key. Stored in local backend MySQL as simulated records.</p></div><div className="btn-row" style={{ marginTop: 0 }}><span className="sim-pill">Scope: {scopeKey}</span><button className="btn-secondary" type="button" onClick={() => loadHistory()} disabled={loading === 'history'}>{loading === 'history' ? 'Loading…' : 'Refresh'}</button></div></div>
            {history.length === 0 ? <div className="empty-block"><p className="muted">No simulated bookings found for this demo scope yet.</p></div> : (
              <div className="table-wrap"><table className="table"><thead><tr><th>PNR</th><th>Train</th><th>Route</th><th>Date</th><th>Status</th><th>Fare</th><th>Action</th></tr></thead><tbody>{history.map(h => (<tr key={h.pnr}><td className="mono">{h.pnr}</td><td>{h.trainNumber}</td><td className="mono">{h.sourceStation.split(' - ')[0]} → {h.destinationStation.split(' - ')[0]}</td><td className="mono">{h.journeyDate}</td><td><span className={`status-pill ${statusClass(h.bookingStatus)}`}>{h.bookingStatus}</span></td><td className="mono">₹{h.fareAmountInr}</td><td><button className="table-btn" type="button" onClick={() => { setPnrInput(h.pnr); void api.pnr(h.pnr).then(r => { setPnrResult(r.data); go('pnr') }).catch((e: any) => setError(e.message)) }}>View</button></td></tr>))}</tbody></table></div>
            )}
          </section>}

          {route === 'help' && <section className="panel reveal-item" style={d(260)}><div className="panel-head"><div><p className="panel-kicker">HELP & SUPPORT</p><h3 className="panel-head__title">How to use this demo</h3><p className="panel-head__sub">Guided workflow for the simulated passenger portal.</p></div><span className="sim-badge">Demo guide</span></div>
            <div className="stack">
              <div className="banner info"><strong>Important:</strong> This is an academic simulation. No real railway booking, payment, ticket issuance, or real PNR is used.</div>
              <div className="detail-grid">
                <div className="detail-item"><span className="detail-label">Step 1</span><div className="detail-value">Search trains (try <span className="mono-inline">MAS</span> to <span className="mono-inline">SBC</span>, class CC).</div></div>
                <div className="detail-item"><span className="detail-label">Step 2</span><div className="detail-value">Check simulated availability for a selected train/date/class/quota.</div></div>
                <div className="detail-item"><span className="detail-label">Step 3</span><div className="detail-value">Create a simulated booking to receive a synthetic PNR.</div></div>
                <div className="detail-item"><span className="detail-label">Step 4</span><div className="detail-value">Use PNR Enquiry to look up the simulated booking.</div></div>
                <div className="detail-item"><span className="detail-label">Step 5</span><div className="detail-value">Request a simulated refund/cancellation and confirm status in history.</div></div>
                <div className="detail-item"><span className="detail-label">Demo scope key</span><div className="detail-value mono-inline">{scopeKey}</div></div>
              </div>
              <div className="btn-row"><button className="btn-primary" type="button" onClick={() => go('search')}>Start search</button><button className="btn-secondary" type="button" onClick={() => go('bookings')}>View my bookings</button></div>
            </div>
          </section>}

          {route === 'about' && <section className="page-placeholder reveal-item" style={d(280)}><p className="topbar__eyebrow">ABOUT</p><h2 className="page-placeholder__title">About RAILCORE</h2><div className="about-copy"><p className="page-placeholder__text">RAILCORE is an academic demonstration portal for a Computer Organization &amp; Architecture project. It presents a passenger-facing railway interface and connects to a local Spring Boot simulation backend for illustrative search, availability, booking, synthetic PNR, refund, and history workflows.</p><div className="about-disclosure"><strong>Academic demonstration environment.</strong> No real railway booking, ticket issuance, live schedules, real PNR, payment, or money transfer is performed. All passenger-operation results are simulated/illustrative.</div></div></section>}
        </div>

        <footer className="app-footer reveal-item" style={d(760)}><span>RAILCORE Passenger Portal</span><span className="app-footer__disclosure">Academic demonstration environment. No real railway booking, ticket issuance or payment is performed.</span></footer>
      </main>
    </div>
  )
}
