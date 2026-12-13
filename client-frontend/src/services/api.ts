import type { ApiEnvelope, AvailabilityResponse, BookingResponse, RefundResponse, TrainSearchResult } from '../types/client';

const envAny = (import.meta as any).env || {};
const BASE = (envAny.VITE_API_BASE_URL as string) || 'http://localhost:8080';

async function request<T>(path: string, init?: RequestInit): Promise<ApiEnvelope<T>> {
  const headers: Record<string, string> = { 'Content-Type': 'application/json' };
  if (init && init.headers) {
    const h = init.headers as Record<string, string>;
    for (const k of Object.keys(h)) headers[k] = h[k];
  }
  const res = await fetch(BASE + path, { ...init, headers: headers });
  const text = await res.text();
  let json: any = null;
  try { json = text ? JSON.parse(text) : null; } catch (e) { throw new Error('Invalid server response (' + res.status + ')'); }
  if (!res.ok || !json || !json.success) {
    const msg = (json && json.error && json.error.message) ? json.error.message : ('Request failed (' + res.status + ')');
    let details = '';
    if (json && json.error && Array.isArray(json.error.details)) {
      const parts: string[] = [];
      for (const d of json.error.details) {
        if (d && d.field) parts.push(d.field + ': ' + d.message);
        else if (d && d.message) parts.push(String(d.message));
      }
      details = parts.join('; ');
    }
    throw new Error(details ? (msg + ' (' + details + ')') : msg);
  }
  return json as ApiEnvelope<T>;
}

export const api = {
  search: function (body: unknown) { return request<TrainSearchResult[]>('/api/v1/client/search', { method: 'POST', body: JSON.stringify(body) }); },
  availability: function (body: unknown) { return request<AvailabilityResponse>('/api/v1/client/availability', { method: 'POST', body: JSON.stringify(body) }); },
  book: function (body: unknown) { return request<BookingResponse>('/api/v1/client/bookings', { method: 'POST', body: JSON.stringify(body) }); },
  pnr: function (pnr: string) { return request<BookingResponse>('/api/v1/client/pnr/' + encodeURIComponent(pnr)); },
  refund: function (body: unknown) { return request<RefundResponse>('/api/v1/client/refunds', { method: 'POST', body: JSON.stringify(body) }); },
  history: function (clientScopeKey: string) { return request<BookingResponse[]>('/api/v1/client/history?clientScopeKey=' + encodeURIComponent(clientScopeKey)); },
  base: BASE,
};
