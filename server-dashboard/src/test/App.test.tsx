import { render, screen } from '@testing-library/react';
import { MemoryRouter } from 'react-router-dom';
import { describe, it, expect, vi, beforeEach } from 'vitest';
import App from '../App';

const healthPayload = {
  success: true, simulated: false,
  data: { status: 'UP', service: 'railcore-coa-backend', version: '0.1.0-SNAPSHOT', time: '2026-12-10T10:00:00Z', database: { status: 'UP', product: 'MySQL' }, checks: { database: 'UP' }, simulationModules: ['CACHE','VM','IEEE754','IO_DMA','CONCURRENCY'] },
  error: null, timestamp: '2026-12-10T10:00:00Z', path: '/api/v1/health'
};
const emptyList = { success: true, simulated: true, data: [], error: null, timestamp: '2026-12-10T10:00:00Z', path: '/x' };
const summary = { success: true, simulated: true, data: { runCount: 0 }, error: null, timestamp: '2026-12-10T10:00:00Z', path: '/api/v1/metrics/summary' };
const meta = { success: true, simulated: false, data: { moduleTypes: ['CACHE','VM','IEEE754','IO_DMA','CONCURRENCY'] }, error: null, timestamp: '2026-12-10T10:00:00Z', path: '/api/v1/meta/config-options' };

describe('Server Dashboard', () => {
  beforeEach(() => {
    vi.stubGlobal('fetch', vi.fn(async (input: any) => {
      const url = String(input);
      const body = url.includes('/api/v1/health') ? healthPayload
        : url.includes('/api/v1/metrics/summary') ? summary
        : url.includes('/api/v1/meta/config-options') ? meta
        : emptyList;
      return { ok: true, status: 200, statusText: 'OK', text: async () => JSON.stringify(body) } as any;
    }));
    localStorage.clear();
  });

  it('renders overview and shows backend health', async () => {
    render(<MemoryRouter><App /></MemoryRouter>);
    expect(await screen.findByText('Server Overview')).toBeInTheDocument();
    expect(await screen.findByText('Service / System Information')).toBeInTheDocument();
    expect((await screen.findAllByText('UP')).length).toBeGreaterThan(0);
  });

  it('renders settings page', async () => {
    render(<MemoryRouter initialEntries={['/settings']}><App /></MemoryRouter>);
    expect(await screen.findByText('Dashboard Settings')).toBeInTheDocument();
    expect(await screen.findByLabelText('Backend API base URL')).toBeInTheDocument();
  });
});
