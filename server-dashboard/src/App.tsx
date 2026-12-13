import { useEffect, useState } from 'react';
import { NavLink, Route, Routes, useLocation } from 'react-router-dom';
import { api, DEFAULT_BASE_URL, getBaseUrl, loadSettings, saveSettings, type DashboardSettings } from './services/api';
import type { ConfigItem, HealthPayload, SimulationRun } from './types';

function usePoll<T>(fn: () => Promise<T>, deps: any[], intervalMs: number) {
  const [data, setData] = useState<T | null>(null);
  const [error, setError] = useState<string | null>(null);
  const [loading, setLoading] = useState(true);
  const load = async () => {
    try { setError(null); const v = await fn(); setData(v); }
    catch (e: any) { setError(e?.message || String(e)); }
    finally { setLoading(false); }
  };
  useEffect(() => { setLoading(true); void load(); }, deps); // eslint-disable-line
  useEffect(() => { if (!intervalMs || intervalMs < 2000) return; const id = window.setInterval(() => { void load(); }, intervalMs); return () => window.clearInterval(id); }, deps.concat([intervalMs])); // eslint-disable-line
  return { data, error, loading, reload: load };
}

function Panel({ title, sub, right, children }: { title: string; sub?: string; right?: any; children: any }) {
  return <section className="panel"><div className="panel-header"><div><h2 className="panel-title">{title}</h2>{sub && <p className="panel-sub">{sub}</p>}</div>{right}</div><div className="panel-body">{children}</div></section>;
}
function Stat({ label, value, meta }: { label: string; value: any; meta?: string }) {
  return <div className="panel stat"><div className="stat-label">{label}</div><div className="stat-value">{value}</div>{meta && <div className="stat-meta">{meta}</div>}</div>;
}
function Badge({ kind, children }: { kind: 'ok'|'bad'|'warn'|'info'; children: any }) { return <span className={`badge ${kind}`}>{children}</span>; }
function fmt(v: any) { if (v === null || v === undefined || v === '') return '—'; if (typeof v === 'string' || typeof v === 'number' || typeof v === 'boolean') return String(v); try { return JSON.stringify(v); } catch { return String(v); } }
function fmtTime(v?: string | null) { if (!v) return '—'; try { return new Date(v).toLocaleString(); } catch { return v; } }
function statusKind(s?: string): 'ok'|'bad'|'warn'|'info' {
  const v = (s||'').toUpperCase();
  if (['UP','SUCCESS','COMPLETED','READY','OK'].includes(v)) return 'ok';
  if (['DOWN','FAILED','ERROR','VALIDATION_ERROR'].includes(v)) return 'bad';
  if (['PENDING','RUNNING','UNKNOWN','DEGRADED'].includes(v)) return 'warn';
  return 'info';
}
function downloadText(filename: string, text: string, type = 'text/plain') {
  const blob = new Blob([text], { type }); const url = URL.createObjectURL(blob); const a = document.createElement('a');
  a.href = url; a.download = filename; a.click(); URL.revokeObjectURL(url);
}

function Layout({ children, health, settings, onRefresh }: { children: any; health: HealthPayload | null; healthErr: string | null; settings: DashboardSettings; onRefresh: () => void }) {
  const loc = useLocation();
  const pageTitle: Record<string, string> = { '/':'Server Overview', '/runs':'Simulation Runs / Activity', '/metrics':'Metrics & Analysis', '/simulate':'Simulation Control', '/reports':'Reports', '/settings':'Settings' };
  const title = pageTitle[loc.pathname] || 'Server Dashboard';
  const dbStatus = (health as any)?.database?.status || ((health as any)?.databaseConnected === true ? 'UP' : (health as any)?.databaseConnected === false ? 'DOWN' : 'UNKNOWN');
  return <div className="app-shell">
    <aside className="sidebar">
      <div className="brand">
        <div className="brand-mark">RAILCORE / SERVER</div>
        <div className="brand-title">Control Centre</div>
        <div className="brand-sub">COA simulation operations dashboard</div>
      </div>
      <nav className="nav">
        <NavLink to="/" end className={({isActive})=>isActive?'active':''}><span className="nav-icon">01</span>Overview</NavLink>
        <NavLink to="/runs" className={({isActive})=>isActive?'active':''}><span className="nav-icon">02</span>Runs / Activity</NavLink>
        <NavLink to="/metrics" className={({isActive})=>isActive?'active':''}><span className="nav-icon">03</span>Metrics & Analysis</NavLink>
        <NavLink to="/simulate" className={({isActive})=>isActive?'active':''}><span className="nav-icon">04</span>Simulation Control</NavLink>
        <NavLink to="/reports" className={({isActive})=>isActive?'active':''}><span className="nav-icon">05</span>Reports</NavLink>
        <NavLink to="/settings" className={({isActive})=>isActive?'active':''}><span className="nav-icon">06</span>Settings</NavLink>
      </nav>
      <div className="sidebar-foot">
        <div><strong>API:</strong> <span className="mono">{getBaseUrl()}</span></div>
        <div style={{marginTop:8}}><strong>Refresh:</strong> {settings.refreshIntervalSec}s</div>
        <div style={{marginTop:8}} className="muted">Simulated COA metrics are modelled; backend health/DB status are observed from API responses.</div>
      </div>
    </aside>
    <main className="main">
      <header className="topbar">
        <div>
          <h1>{title}</h1>
          <p>RAILCORE engineering dashboard. Real backend responses where supported; no invented hardware metrics.</p>
        </div>
        <div className="topbar-right">
          <span className="pill"><span className={`dot ${health?.status==='UP'?'ok':health?'bad':'warn'}`}></span>Backend: {health?.status || 'UNKNOWN'}</span>
          <span className="pill"><span className={`dot ${dbStatus==='UP'?'ok':dbStatus==='UNKNOWN'?'warn':'bad'}`}></span>DB: {dbStatus}</span>
          <button className="btn" onClick={onRefresh}>Refresh</button>
        </div>
      </header>
      <div className="content">{children}<div className="footer-note">RAILCORE COA PBL — Server Dashboard. Sensitive secrets/env values are not displayed.</div></div>
    </main>
  </div>;
}

function OverviewPage({ settings }: { settings: DashboardSettings }) {
  const health = usePoll(async () => (await api.getHealth()).envelope.data, [settings.apiBaseUrl], settings.refreshIntervalSec * 1000);
  const summary = usePoll(async () => (await api.getMetricsSummary()).envelope.data, [settings.apiBaseUrl], settings.refreshIntervalSec * 1000);
  const runs = usePoll(async () => (await api.getRuns({ limit: 8 })).envelope.data, [settings.apiBaseUrl], settings.refreshIntervalSec * 1000);
  const meta = usePoll(async () => (await api.getMeta()).envelope.data, [settings.apiBaseUrl], settings.refreshIntervalSec * 1000);
  const h: any = health.data as any;
  const runsList = Array.isArray(runs.data) ? runs.data : [];
  const totalRuns = (summary.data as any)?.totalRuns ?? (summary.data as any)?.runCount ?? runsList.length;
  const successRuns = runsList.filter(r => r.status === 'SUCCESS').length;
  const moduleList = (meta.data as any)?.modules || (meta.data as any)?.moduleTypes || h?.simulationModules || [];
  const moduleCount = Array.isArray(moduleList) ? moduleList.length : 0;
  const serviceName = h?.service || h?.application || 'railcore-coa-backend';
  const dbStatus = h?.database?.status || (h?.databaseConnected === true ? 'UP' : h?.databaseConnected === false ? 'DOWN' : 'UNKNOWN');
  const dbProduct = h?.database?.product || (h?.databaseConnected === true ? 'Connected' : '—');
  const backendTime = h?.time || h?.timestamp || '—';
  const noteText = h?.note || (h?.notes ? (typeof h.notes === 'string' ? h.notes : JSON.stringify(h.notes)) : '—');
  const checksObj = h?.checks || (h?.databaseConnected !== undefined ? { database: h.databaseConnected ? 'UP' : 'DOWN', application: h.status || 'UNKNOWN' } : null);
  return <>
    <div className="grid stats">
      <Stat label="Backend Status" value={h?.status || (health.loading ? 'Loading...' : 'Unavailable')} meta={`${serviceName} ${h?.version || ''}`.trim() || 'Observed from /api/v1/health'} />
      <Stat label="Database" value={dbStatus} meta={dbProduct !== '—' ? `Product/State: ${dbProduct}` : 'Connectivity observed by backend health check'} />
      <Stat label="Simulation Runs (summary)" value={totalRuns ?? '—'} meta="From /api/v1/metrics/summary or recent runs" />
      <Stat label="Supported Modules" value={moduleCount || '—'} meta="From health/meta config options" />
    </div>
    <div className="grid two">
      <Panel title="Service / System Information" sub="Real backend-reported values (no secrets).">
        {health.loading && <div className="loading">Loading health...</div>}
        {health.error && <div className="error-box">Health check failed: {health.error}</div>}
        {!health.loading && !health.error && h && <div className="kv">
          <div className="k">Service</div><div className="v">{fmt(serviceName)}</div>
          <div className="k">Version</div><div className="v">{fmt(h.version)}</div>
          <div className="k">Status</div><div className="v"><Badge kind={statusKind(h.status)}>{fmt(h.status)}</Badge></div>
          <div className="k">Backend time</div><div className="v">{fmt(backendTime)}</div>
          <div className="k">DB status</div><div className="v"><Badge kind={statusKind(dbStatus)}>{dbStatus}</Badge></div>
          <div className="k">DB connected</div><div className="v">{fmt(h.databaseConnected ?? h?.database?.status)}</div>
          <div className="k">Simulation modules</div><div className="v">{fmt(Array.isArray(moduleList) ? moduleList.join(', ') : h.simulationModules?.join?.(', '))}</div>
          <div className="k">Note</div><div className="v">{fmt(noteText)}</div>
        </div>}
      </Panel>
      <Panel title="Health Checks" sub="Observed checks returned by backend health endpoint (or derived).">
        {health.loading && <div className="loading">Loading checks...</div>}
        {health.error && <div className="error-box">Unable to load checks: {health.error}</div>}
        {!health.loading && !health.error && (!checksObj || Object.keys(checksObj).length===0) && <div className="empty">No health checks reported.</div>}
        {!health.loading && !health.error && checksObj && Object.keys(checksObj).length>0 && <div className="table-wrap"><table><thead><tr><th>Check</th><th>Status</th></tr></thead><tbody>
          {Object.entries(checksObj).map(([k,v]) => <tr key={k}><td className="mono">{k}</td><td><Badge kind={statusKind(String(v))}>{String(v)}</Badge></td></tr>)}
        </tbody></table></div>}
      </Panel>
    </div>
    <Panel title="Recent Simulation Activity" sub="Real recent runs from /api/v1/simulations/runs (simulated COA results inside runs are labelled by backend).">
      {runs.loading && <div className="loading">Loading recent runs...</div>}
      {runs.error && <div className="error-box">Failed to load runs: {runs.error}</div>}
      {!runs.loading && !runs.error && runsList.length===0 && <div className="empty">No simulation runs found yet. Use Simulation Control to execute a module.</div>}
      {!runs.loading && !runs.error && runsList.length>0 && <div className="table-wrap"><table><thead><tr><th>ID</th><th>Module</th><th>Status</th><th>Simulated</th><th>Duration (ms)</th><th>Started</th></tr></thead><tbody>
        {runsList.map(r => <tr key={r.id}><td className="mono">{r.id}</td><td><span className="badge info">{r.moduleType}</span></td><td><Badge kind={statusKind(r.status)}>{r.status}</Badge></td><td>{r.simulated ? <Badge kind="warn">SIMULATED</Badge> : <Badge kind="info">OBSERVED</Badge>}</td><td className="mono">{fmt(r.durationMs)}</td><td>{fmtTime(r.startedAt)}</td></tr>)}
      </tbody></table></div>}
      <div className="section-note" style={{marginTop:12}}>Recent success count (loaded page): <strong>{successRuns}</strong> / {runsList.length}. Metrics are modelled/simulated unless explicitly marked observed by backend.</div>
    </Panel>
  </>;
}

function RunsPage({ settings }: { settings: DashboardSettings }) {
  const [moduleType, setModuleType] = useState('');
  const [status, setStatus] = useState('');
  const [limit, setLimit] = useState('25');
  const [selected, setSelected] = useState<SimulationRun | null>(null);
  const runs = usePoll(async () => (await api.getRuns({ moduleType: moduleType || undefined, status: status || undefined, limit: Number(limit) || 25 })).envelope.data, [settings.apiBaseUrl, moduleType, status, limit], settings.refreshIntervalSec * 1000);
  const list = Array.isArray(runs.data) ? runs.data : [];
  const loadDetail = async (id: number) => { try { const r = await api.getRun(id); setSelected(r.envelope.data); } catch (e: any) { alert(e?.message || String(e)); } };
  return <>
    <Panel title="Simulation Run Filters" sub="Real run history from backend. Use this as activity/monitoring view (no separate request-log endpoint exists).">
      <div className="form-grid">
        <div className="field"><label>Module type</label><select value={moduleType} onChange={e=>setModuleType(e.target.value)}><option value="">All</option>{['CACHE','VM','IEEE754','IO_DMA','CONCURRENCY','FULL'].map(m=><option key={m} value={m}>{m}</option>)}</select></div>
        <div className="field"><label>Status</label><select value={status} onChange={e=>setStatus(e.target.value)}><option value="">All</option>{['SUCCESS','FAILED','VALIDATION_ERROR'].map(s=><option key={s} value={s}>{s}</option>)}</select></div>
        <div className="field"><label>Limit</label><input value={limit} onChange={e=>setLimit(e.target.value)} type="number" min={1} max={100} /></div>
        <div className="field"><label>&nbsp;</label><div className="btn-row"><button className="btn" onClick={()=>runs.reload()}>Apply / Refresh</button><button className="btn" onClick={()=>{ setModuleType(''); setStatus(''); setLimit('25'); }}>Reset</button></div></div>
      </div>
    </Panel>
    <div className="grid two">
      <Panel title="Runs" sub="Observed backend run records.">
        {runs.loading && <div className="loading">Loading runs...</div>}
        {runs.error && <div className="error-box">Failed to load runs: {runs.error}</div>}
        {!runs.loading && !runs.error && list.length===0 && <div className="empty">No runs match the selected filters.</div>}
        {!runs.loading && !runs.error && list.length>0 && <div className="table-wrap"><table><thead><tr><th>ID</th><th>Module</th><th>Status</th><th>Sim</th><th>ms</th><th>Started</th><th></th></tr></thead><tbody>
          {list.map(r => <tr key={r.id}><td className="mono">{r.id}</td><td>{r.moduleType}</td><td><Badge kind={statusKind(r.status)}>{r.status}</Badge></td><td>{r.simulated ? 'Yes':'No'}</td><td className="mono">{fmt(r.durationMs)}</td><td>{fmtTime(r.startedAt)}</td><td><button className="btn" onClick={()=>loadDetail(r.id)}>View</button></td></tr>)}
        </tbody></table></div>}
      </Panel>
      <Panel title="Run Detail" sub="Selected run payload (real API response).">
        {!selected && <div className="empty">Select a run to inspect details.</div>}
        {selected && <>
          <div className="kv" style={{marginBottom:12}}>
            <div className="k">Run ID</div><div className="v">{selected.id}</div>
            <div className="k">Module</div><div className="v">{selected.moduleType}</div>
            <div className="k">Status</div><div className="v">{selected.status}</div>
            <div className="k">Simulated</div><div className="v">{String(selected.simulated)}</div>
            <div className="k">Requested by</div><div className="v">{fmt(selected.requestedBy)}</div>
            <div className="k">Started</div><div className="v">{fmtTime(selected.startedAt)}</div>
            <div className="k">Completed</div><div className="v">{fmtTime(selected.completedAt)}</div>
            <div className="k">Duration ms</div><div className="v">{fmt(selected.durationMs)}</div>
          </div>
          {selected.errorMessage && <div className="error-box" style={{marginBottom:12}}>{selected.errorMessage}</div>}
          <pre className="json">{JSON.stringify(selected, null, 2)}</pre>
        </>}
      </Panel>
    </div>
  </>;
}

function MetricsPage({ settings }: { settings: DashboardSettings }) {
  const [moduleType, setModuleType] = useState('CACHE');
  const summary = usePoll(async () => (await api.getMetricsSummary()).envelope.data, [settings.apiBaseUrl], settings.refreshIntervalSec * 1000);
  const metrics = usePoll(async () => (await api.getMetricsByModule(moduleType)).envelope.data, [settings.apiBaseUrl, moduleType], settings.refreshIntervalSec * 1000);
  const summaryObj = (summary.data && typeof summary.data === 'object') ? summary.data as any : null;
  const metricList = Array.isArray(metrics.data) ? metrics.data : [];
  const numericEntries = summaryObj ? Object.entries(summaryObj).filter(([,v]) => typeof v === 'number').slice(0, 8) : [];
  const maxNum = Math.max(1, ...numericEntries.map(([,v]) => Number(v)));
  return <>
    <div className="grid two">
      <Panel title="Metrics Summary" sub="Real response from /api/v1/metrics/summary.">
        {summary.loading && <div className="loading">Loading summary...</div>}
        {summary.error && <div className="error-box">Failed to load summary: {summary.error}</div>}
        {!summary.loading && !summary.error && !summaryObj && <div className="empty">No summary metrics available.</div>}
        {!summary.loading && !summary.error && summaryObj && <>
          {numericEntries.length > 0 && <div className="bar-chart" style={{marginBottom:16}}>
            {numericEntries.map(([k,v]) => <div className="bar-row" key={k}><div className="mono muted">{k}</div><div className="bar-track"><div className="bar-fill" style={{width: `${Math.max(4, (Number(v)/maxNum)*100)}%`}}></div></div><div className="mono">{String(v)}</div></div>)}
          </div>}
          <pre className="json">{JSON.stringify(summaryObj, null, 2)}</pre>
        </>}
      </Panel>
      <Panel title="Module Metrics" sub="Real response from /api/v1/metrics/{moduleType}. Values are simulated/modelled unless backend marks otherwise.">
        <div className="field" style={{marginBottom:12}}><label>Module type</label><select value={moduleType} onChange={e=>setModuleType(e.target.value)}>{['CACHE','VM','IEEE754','IO_DMA','CONCURRENCY'].map(m=><option key={m} value={m}>{m}</option>)}</select></div>
        {metrics.loading && <div className="loading">Loading module metrics...</div>}
        {metrics.error && <div className="error-box">Failed to load module metrics: {metrics.error}</div>}
        {!metrics.loading && !metrics.error && metricList.length===0 && <div className="empty">No metrics found for {moduleType} yet.</div>}
        {!metrics.loading && !metrics.error && metricList.length>0 && <div className="table-wrap"><table><thead><tr><th>#</th><th>Run/Key</th><th>Key values</th></tr></thead><tbody>
          {metricList.slice(0,20).map((m:any, idx:number) => {
            const entries = Object.entries(m || {}).slice(0,5).map(([k,v]) => `${k}=${typeof v==='object'?JSON.stringify(v):String(v)}`).join(' · ');
            return <tr key={idx}><td className="mono">{idx+1}</td><td className="mono">{fmt(m.runId ?? m.id ?? m.moduleType ?? '—')}</td><td className="mono" style={{fontSize:11}}>{entries || '—'}</td></tr>;
          })}
        </tbody></table></div>}
        {!metrics.loading && !metrics.error && metricList.length>0 && <details style={{marginTop:12}}><summary className="muted">Raw module metrics JSON</summary><pre className="json" style={{marginTop:10}}>{JSON.stringify(metricList, null, 2)}</pre></details>}
      </Panel>
    </div>
    <Panel title="Interpretation note" sub="Honest labeling">
      <div className="section-note">Charts and metric values shown here are based on backend simulation outputs (modelled/simulated COA metrics) and observed run records. This dashboard does not display physical hardware measurements. Database/backend status shown on Overview is observed from backend health responses.</div>
    </Panel>
  </>;
}

const EXAMPLES: Record<string, any> = {
  CACHE: {
    name: 'Dashboard Cache Demo',
    description: 'Academic cache simulation run from server dashboard',
    configId: null,
    cacheSizeBytes: 64,
    blockSizeBytes: 8,
    associativity: 1,
    mappingType: 'DIRECT_MAPPED',
    replacementPolicy: 'LRU',
    writePolicy: 'WRITE_THROUGH',
    hitLatencyCycles: 1,
    missPenaltyCycles: 10,
    randomSeed: 42,
    accesses: [
      { address: 0, type: 'READ' }, { address: 8, type: 'READ' }, { address: 0, type: 'READ' },
      { address: 16, type: 'READ' }, { address: 8, type: 'WRITE' }, { address: 0, type: 'READ' }
    ]
  },
  VM: {
    name: 'Dashboard VM Demo',
    description: 'Academic virtual memory simulation run from server dashboard',
    configId: null,
    pageSizeBytes: 16,
    frameCount: 4,
    tlbEntries: 2,
    pageReplacementPolicy: 'LRU',
    tlbReplacementPolicy: 'LRU',
    tlbHitLatencyNs: 1,
    memoryAccessLatencyNs: 100,
    pageFaultPenaltyNs: 100000,
    virtualAddresses: [1, 2, 3, 4, 1, 2, 5, 1, 2, 3, 4, 5]
  },
  IEEE754: {
    name: 'Dashboard IEEE754 Demo',
    description: 'Academic IEEE 754 simulation run from server dashboard',
    configId: null,
    operation: 'ADD',
    operandA: 10.5,
    operandB: 2.25
  },
  IO_DMA: {
    name: 'Dashboard IO/DMA Demo',
    description: 'Academic I/O DMA simulation run from server dashboard',
    configId: null,
    ioMode: 'DMA',
    dmaMode: 'BURST',
    dataSizeBytes: 1024,
    bytesPerTransferUnit: 4,
    cyclesPerTransferUnit: 5,
    interruptServiceCycles: 20,
    interruptOverheadCyclesPerTransfer: 2,
    dmaSetupCycles: 50,
    dmaCyclesPerByte: 1,
    busArbitrationCyclesPerBurst: 1,
    cpuCyclesPerByteDuringCycleSteal: 0
  },
  CONCURRENCY: {
    name: 'Dashboard Concurrency Demo',
    description: 'Academic concurrency simulation run from server dashboard',
    configId: null,
    workers: 4,
    schedulingOverheadCyclesPerTask: 2,
    contextSwitchCycles: 1,
    taskCycleCosts: [10, 20, 15, 30, 12, 18, 25, 10]
  }
};

function SimulatePage({ settings, onRan }: { settings: DashboardSettings; onRan: () => void }) {
  const [moduleType, setModuleType] = useState('CACHE');
  const [payload, setPayload] = useState(JSON.stringify(EXAMPLES.CACHE, null, 2));
  const [busy, setBusy] = useState(false);
  const [result, setResult] = useState<SimulationRun | null>(null);
  const [error, setError] = useState<string | null>(null);
  const meta = usePoll(async () => (await api.getMeta()).envelope.data, [settings.apiBaseUrl], 0);
  useEffect(() => { setPayload(JSON.stringify(EXAMPLES[moduleType] || {}, null, 2)); }, [moduleType]);
  const run = async () => {
    setBusy(true); setError(null); setResult(null);
    try {
      const body = JSON.parse(payload);
      let r;
      if (moduleType === 'CACHE') r = await api.runCache(body);
      else if (moduleType === 'VM') r = await api.runVm(body);
      else if (moduleType === 'IEEE754') r = await api.runIeee754(body);
      else if (moduleType === 'IO_DMA') r = await api.runIo(body);
      else if (moduleType === 'CONCURRENCY') r = await api.runConcurrency(body);
      else throw new Error('Unsupported module type');
      setResult(r.envelope.data);
      onRan();
    } catch (e: any) { setError(e?.message || String(e)); }
    finally { setBusy(false); }
  };
  return <>
    <div className="grid two">
      <Panel title="Run Simulation Module" sub="Uses real backend simulation endpoints. Edit JSON payload if needed (advanced).">
        <div className="form-grid">
          <div className="field"><label>Module</label><select value={moduleType} onChange={e=>setModuleType(e.target.value)}>{Object.keys(EXAMPLES).map(m=><option key={m} value={m}>{m}</option>)}</select></div>
          <div className="field"><label>Action</label><div className="btn-row"><button className="btn" onClick={()=>setPayload(JSON.stringify(EXAMPLES[moduleType]||{}, null, 2))}>Load example</button><button className="btn primary" onClick={run} disabled={busy}>{busy ? 'Running...' : 'Run simulation'}</button></div></div>
        </div>
        <div className="field" style={{marginTop:12}}><label>Request payload (JSON)</label><textarea value={payload} onChange={e=>setPayload(e.target.value)} spellCheck={false} /></div>
        {error && <div className="message err" style={{marginTop:12}}>Run failed: {error}</div>}
        {result && <div className="message ok" style={{marginTop:12}}>Run completed: #{result.id} ({result.moduleType}) status={result.status}. Simulated={String(result.simulated)}.</div>}
        <div className="section-note" style={{marginTop:12}}>Examples are demo payloads for academic simulation. COA outputs are modelled/simulated by backend; do not treat as physical hardware measurements.</div>
      </Panel>
      <Panel title="Config Options (from backend)" sub="Real options from /api/v1/meta/config-options.">
        {meta.loading && <div className="loading">Loading config options...</div>}
        {meta.error && <div className="error-box">Failed to load config options: {meta.error}</div>}
        {!meta.loading && !meta.error && meta.data && <pre className="json">{JSON.stringify(meta.data, null, 2)}</pre>}
        {!meta.loading && !meta.error && !meta.data && <div className="empty">No config options returned.</div>}
      </Panel>
    </div>
    <Panel title="Last Run Result" sub="Real backend response (run record / summary).">
      {!result && <div className="empty">No run executed in this session yet.</div>}
      {result && <pre className="json">{JSON.stringify(result, null, 2)}</pre>}
    </Panel>
  </>;
}

function ReportsPage({ settings }: { settings: DashboardSettings }) {
  const health = usePoll(async () => (await api.getHealth()).envelope.data, [settings.apiBaseUrl], 0);
  const summary = usePoll(async () => (await api.getMetricsSummary()).envelope.data, [settings.apiBaseUrl], 0);
  const runs = usePoll(async () => (await api.getRuns({ limit: 50 })).envelope.data, [settings.apiBaseUrl], 0);
  const configs = usePoll(async () => (await api.getConfigs()).envelope.data, [settings.apiBaseUrl], 0);
  const runList = Array.isArray(runs.data) ? runs.data : [];
  const configList = Array.isArray(configs.data) ? configs.data : [];
  const report = { generatedAt: new Date().toISOString(), apiBaseUrl: getBaseUrl(), health: health.data, metricsSummary: summary.data, recentRunsCount: runList.length, recentRuns: runList, configsCount: configList.length, configs: configList, note: 'Simulated/modelled COA metrics; no physical hardware measurements.' };
  const exportJson = () => downloadText(`railcore-dashboard-report-${Date.now()}.json`, JSON.stringify(report, null, 2), 'application/json');
  const exportCsv = () => {
    const header = ['id','moduleType','status','simulated','durationMs','startedAt','completedAt','requestedBy'];
    const rows = runList.map(r => header.map(k => JSON.stringify((r as any)[k] ?? '')).join(','));
    downloadText(`railcore-runs-${Date.now()}.csv`, [header.join(','), ...rows].join('\n'), 'text/csv');
  };
  return <>
    <Panel title="Reports / Export" sub="Export real backend data captured by dashboard (no secrets)." right={<div className="btn-row"><button className="btn" onClick={exportJson}>Export JSON</button><button className="btn" onClick={exportCsv}>Export Runs CSV</button></div>}>
      <div className="section-note">Exports include observed backend responses currently loaded (health/summary/runs/configs). COA metrics are simulated/modelled; status/DB health are observed API responses.</div>
    </Panel>
    <div className="grid two">
      <Panel title="Snapshot Summary">
        {(health.loading || summary.loading || runs.loading) && <div className="loading">Loading report data...</div>}
        {(health.error || summary.error || runs.error || configs.error) && <div className="error-box">{[health.error, summary.error, runs.error, configs.error].filter(Boolean).join(' | ')}</div>}
        <div className="kv">
          <div className="k">Generated at</div><div className="v">{new Date().toLocaleString()}</div>
          <div className="k">API base URL</div><div className="v">{getBaseUrl()}</div>
          <div className="k">Backend status</div><div className="v">{fmt(health.data?.status)}</div>
          <div className="k">DB status</div><div className="v">{fmt(health.data?.database?.status)}</div>
          <div className="k">Recent runs loaded</div><div className="v">{runList.length}</div>
          <div className="k">Configs loaded</div><div className="v">{configList.length}</div>
        </div>
      </Panel>
      <Panel title="Saved Configurations" sub="From /api/v1/configs (real).">
        {configs.loading && <div className="loading">Loading configs...</div>}
        {configs.error && <div className="error-box">Failed to load configs: {configs.error}</div>}
        {!configs.loading && !configs.error && configList.length===0 && <div className="empty">No saved configurations found.</div>}
        {!configs.loading && !configs.error && configList.length>0 && <div className="table-wrap"><table><thead><tr><th>ID</th><th>Name</th><th>Module</th><th>Updated</th></tr></thead><tbody>
          {configList.map((c: ConfigItem) => <tr key={c.id}><td className="mono">{c.id}</td><td>{c.name}</td><td><span className="badge info">{c.moduleType}</span></td><td>{fmtTime(c.updatedAt)}</td></tr>)}
        </tbody></table></div>}
      </Panel>
    </div>
    <Panel title="Report JSON Preview">
      <pre className="json">{JSON.stringify(report, null, 2)}</pre>
    </Panel>
  </>;
}

function SettingsPage({ settings, onChange }: { settings: DashboardSettings; onChange: (s: DashboardSettings) => void }) {
  const [apiBaseUrl, setApiBaseUrl] = useState(settings.apiBaseUrl);
  const [refreshIntervalSec, setRefreshIntervalSec] = useState(String(settings.refreshIntervalSec));
  const [msg, setMsg] = useState<string | null>(null);
  const save = () => {
    const next = { apiBaseUrl: apiBaseUrl.trim().replace(/\/+$/, '') || 'http://localhost:8080', refreshIntervalSec: Math.max(5, Number(refreshIntervalSec) || 10) };
    saveSettings(next); onChange(next); setMsg('Settings saved locally in this browser (no secrets stored).');
  };
  return <Panel title="Dashboard Settings" sub="Local dashboard settings only. No DB credentials or backend secrets are stored or displayed.">
    <div className="form-grid">
      <div className="field"><label htmlFor="apiBaseUrl">Backend API base URL</label><input id="apiBaseUrl" value={apiBaseUrl} onChange={e=>setApiBaseUrl(e.target.value)} placeholder="http://localhost:8080" /></div>
      <div className="field"><label htmlFor="refreshIntervalSec">Auto-refresh interval (seconds, min 5)</label><input id="refreshIntervalSec" type="number" min={5} value={refreshIntervalSec} onChange={e=>setRefreshIntervalSec(e.target.value)} /></div>
    </div>
    <div className="btn-row" style={{marginTop:14}}>
      <button className="btn primary" onClick={save}>Save settings</button>
      <button className="btn" onClick={()=>{ const d={apiBaseUrl:DEFAULT_BASE_URL,refreshIntervalSec:10}; setApiBaseUrl(d.apiBaseUrl); setRefreshIntervalSec(String(d.refreshIntervalSec)); saveSettings(d); onChange(d); setMsg('Defaults restored.'); }}>Reset defaults</button>
    </div>
    {msg && <div className="message ok" style={{marginTop:12}}>{msg}</div>}
    <div className="section-note" style={{marginTop:12}}>For Ubuntu/LAN deployment, this dashboard defaults to the same origin when built for production (e.g. http://10.24.215.60). You can override the API base URL here if needed. Do not expose MySQL or secrets in frontend settings.</div>
  </Panel>;
}

export default function App() {
  const [settings, setSettings] = useState<DashboardSettings>(loadSettings());
  const [refreshKey, setRefreshKey] = useState(0);
  const health = usePoll(async () => (await api.getHealth()).envelope.data, [settings.apiBaseUrl, refreshKey], settings.refreshIntervalSec * 1000);
  const onRefresh = () => setRefreshKey(k => k + 1);
  const onSettingsChange = (s: DashboardSettings) => { setSettings(s); setRefreshKey(k => k + 1); };
  return <Layout health={health.data} healthErr={health.error} settings={settings} onRefresh={onRefresh}>
    <Routes>
      <Route path="/" element={<OverviewPage key={`o-${refreshKey}-${settings.apiBaseUrl}`} settings={settings} />} />
      <Route path="/runs" element={<RunsPage key={`r-${refreshKey}-${settings.apiBaseUrl}`} settings={settings} />} />
      <Route path="/metrics" element={<MetricsPage key={`m-${refreshKey}-${settings.apiBaseUrl}`} settings={settings} />} />
      <Route path="/simulate" element={<SimulatePage key={`s-${refreshKey}-${settings.apiBaseUrl}`} settings={settings} onRan={onRefresh} />} />
      <Route path="/reports" element={<ReportsPage key={`rp-${refreshKey}-${settings.apiBaseUrl}`} settings={settings} />} />
      <Route path="/settings" element={<SettingsPage settings={settings} onChange={onSettingsChange} />} />
      <Route path="*" element={<Panel title="Not found" sub="The requested dashboard page does not exist."><div className="empty">Use the sidebar navigation.</div></Panel>} />
    </Routes>
  </Layout>;
}
