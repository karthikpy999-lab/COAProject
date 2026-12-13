export type ApiEnvelope<T> = {
  success: boolean;
  simulated: boolean;
  data: T;
  error: { code: string; message: string; details?: unknown[] } | null;
  timestamp: string;
  path: string;
};

export type HealthPayload = {
  status: string;
  service: string;
  version: string;
  time: string;
  database?: { status: string; product?: string; error?: string | null };
  checks?: Record<string, string>;
  simulationModules?: string[];
  note?: string;
};

export type MetaOptions = {
  moduleTypes?: string[];
  cacheMappingTypes?: string[];
  replacementPolicies?: string[];
  writePolicies?: string[];
  pageReplacementPolicies?: string[];
  ioModes?: string[];
  dmaModes?: string[];
  roundingModes?: string[];
  concurrencyWorkloadProfiles?: string[];
  [key: string]: unknown;
};

export type SimulationRun = {
  id: number;
  moduleType: string;
  configId?: number | null;
  status: string;
  simulated: boolean;
  seed?: number | null;
  requestedBy?: string | null;
  inputJson?: unknown;
  summaryJson?: unknown;
  errorMessage?: string | null;
  startedAt?: string;
  completedAt?: string | null;
  durationMs?: number | null;
  cacheResult?: unknown;
  vmResult?: unknown;
  ieee754Result?: unknown;
  ioResult?: unknown;
  concurrencyResult?: unknown;
};

export type MetricsSummary = {
  runCount?: number;
  [key: string]: unknown;
};

export type ModuleMetric = {
  moduleType?: string;
  runId?: number;
  [key: string]: unknown;
};

export type ConfigItem = {
  id: number;
  name: string;
  moduleType: string;
  description?: string | null;
  configJson?: unknown;
  createdAt?: string;
  updatedAt?: string;
};
