import type { ApiEnvelope, ConfigItem, HealthPayload, MetaOptions, MetricsSummary, ModuleMetric, SimulationRun } from "../types";

const SETTINGS_KEY = "railcore.dashboard.settings.v1";
const ENV_BASE_URL = (import.meta as any).env?.VITE_API_BASE_URL as string | undefined;
// Production default: same origin as deployed dashboard (e.g. http://10.24.215.60 behind Nginx).
// Dev default: local backend.
export const DEFAULT_BASE_URL = (ENV_BASE_URL && ENV_BASE_URL.trim())
  ? ENV_BASE_URL.trim().replace(/\/+$/, "")
  : ((import.meta as any).env?.PROD ? window.location.origin : "http://localhost:8080");

export type DashboardSettings = {
  apiBaseUrl: string;
  refreshIntervalSec: number;
};

export function loadSettings(): DashboardSettings {
  try {
    const raw = localStorage.getItem(SETTINGS_KEY);
    if (!raw) return { apiBaseUrl: DEFAULT_BASE_URL, refreshIntervalSec: 10 };
    const parsed = JSON.parse(raw);
    return {
      apiBaseUrl: typeof parsed.apiBaseUrl === "string" && parsed.apiBaseUrl.trim() ? parsed.apiBaseUrl.trim() : DEFAULT_BASE_URL,
      refreshIntervalSec: Number(parsed.refreshIntervalSec) >= 5 ? Number(parsed.refreshIntervalSec) : 10,
    };
  } catch {
    return { apiBaseUrl: DEFAULT_BASE_URL, refreshIntervalSec: 10 };
  }
}

export function saveSettings(s: DashboardSettings) {
  localStorage.setItem(SETTINGS_KEY, JSON.stringify(s));
}

export function getBaseUrl(): string {
  return loadSettings().apiBaseUrl.replace(/\/+$/, "");
}

async function request<T>(path: string, init?: RequestInit): Promise<{ envelope: ApiEnvelope<T>; status: number }> {
  const base = getBaseUrl();
  const url = path.startsWith("http") ? path : `${base}${path.startsWith("/") ? "" : "/"}${path}`;
  let res: Response;
  try {
    res = await fetch(url, {
      ...init,
      headers: {
        "Content-Type": "application/json",
        ...(init?.headers || {}),
      },
    });
  } catch (e: any) {
    throw new Error(`Network error: unable to reach backend at ${base}. ${e?.message || ""}`.trim());
  }
  const text = await res.text();
  let json: any = null;
  try { json = text ? JSON.parse(text) : null; } catch { /* non-json */ }
  if (!res.ok) {
    const msg = json?.error?.message || json?.message || `HTTP ${res.status} ${res.statusText}`;
    const err = new Error(msg);
    (err as any).status = res.status;
    (err as any).payload = json;
    throw err;
  }
  if (json && typeof json === "object" && "success" in json) {
    if (json.success === false) {
      const msg = json?.error?.message || "Backend returned success=false";
      const err = new Error(msg);
      (err as any).payload = json;
      throw err;
    }
    return { envelope: json as ApiEnvelope<T>, status: res.status };
  }
  // Wrap non-envelope responses (should not happen for /api/v1 but be safe)
  return {
    envelope: { success: true, simulated: false, data: json as T, error: null, timestamp: new Date().toISOString(), path } as ApiEnvelope<T>,
    status: res.status,
  };
}

export const api = {
  getHealth: () => request<HealthPayload>("/api/v1/health"),
  getMeta: () => request<MetaOptions>("/api/v1/meta/config-options"),
  getRuns: (params?: { moduleType?: string; status?: string; limit?: number }) => {
    const q = new URLSearchParams();
    if (params?.moduleType) q.set("moduleType", params.moduleType);
    if (params?.status) q.set("status", params.status);
    if (params?.limit) q.set("limit", String(params.limit));
    const qs = q.toString();
    return request<SimulationRun[]>(`/api/v1/simulations/runs${qs ? `?${qs}` : ""}`);
  },
  getRun: (id: number) => request<SimulationRun>(`/api/v1/simulations/runs/${id}`),
  getMetricsSummary: () => request<MetricsSummary>("/api/v1/metrics/summary"),
  getMetricsByModule: (moduleType: string) => request<ModuleMetric[]>(`/api/v1/metrics/${encodeURIComponent(moduleType)}`),
  getConfigs: () => request<ConfigItem[]>("/api/v1/configs"),
  runCache: (body: unknown) => request<SimulationRun>("/api/v1/simulations/cache/run", { method: "POST", body: JSON.stringify(body) }),
  runVm: (body: unknown) => request<SimulationRun>("/api/v1/simulations/vm/run", { method: "POST", body: JSON.stringify(body) }),
  runIeee754: (body: unknown) => request<SimulationRun>("/api/v1/simulations/ieee754/run", { method: "POST", body: JSON.stringify(body) }),
  runIo: (body: unknown) => request<SimulationRun>("/api/v1/simulations/io/run", { method: "POST", body: JSON.stringify(body) }),
  runConcurrency: (body: unknown) => request<SimulationRun>("/api/v1/simulations/concurrency/run", { method: "POST", body: JSON.stringify(body) }),
};
