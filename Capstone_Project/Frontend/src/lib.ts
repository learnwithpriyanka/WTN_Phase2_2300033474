import { useCallback, useEffect, useState } from 'react';

export class HttpError extends Error {
  constructor(message: string, public status: number, public code?: string, public data?: any) { super(message); }
}
export async function api<T>(url: string, options: RequestInit = {}): Promise<T> {
  let response: Response;
  try {
    response = await fetch(`/api${url}`, { ...options, credentials: 'same-origin', headers: { 'Content-Type': 'application/json', ...options.headers }, signal: options.signal || AbortSignal.timeout(20000) });
  } catch (error) {
    if (error instanceof Error && error.name === 'AbortError') throw error;
    throw new HttpError('Unable to reach Evently. Check your connection and try again.', 503);
  }
  const data = await response.json().catch(() => ({}));
  if (!response.ok) throw new HttpError(data.error || 'Something went wrong. Please try again.', response.status, data.code, data);
  return data as T;
}
export const post = <T,>(url: string, data: unknown = {}) => api<T>(url, { method: 'POST', body: JSON.stringify(data) });
export function useApi<T>(url: string | null, dependencies: unknown[] = []) {
  const [data, setData] = useState<T | null>(null);
  const [loading, setLoading] = useState(Boolean(url));
  const [error, setError] = useState('');
  const [version, setVersion] = useState(0);
  const reload = useCallback(() => setVersion(v => v + 1), []);
  useEffect(() => {
    if (!url) { setLoading(false); setData(null); return; }
    const controller = new AbortController();
    setLoading(true); setError('');
    api<T>(url, { signal: controller.signal }).then(value => { setData(value); }).catch(error => {
      if (!controller.signal.aborted) setError(error.message);
    }).finally(() => { if (!controller.signal.aborted) setLoading(false); });
    return () => controller.abort();
  }, [url, version, ...dependencies]);
  return { data, loading, error, reload, setData };
}
export const money = (cents: number) => new Intl.NumberFormat('en-IN', { style: 'currency', currency: 'INR', maximumFractionDigits: cents % 100 ? 2 : 0 }).format(cents / 100);
export const date = (value: string, options: Intl.DateTimeFormatOptions = {}, timezone = 'Asia/Kolkata') => new Date(value).toLocaleDateString('en-IN', { day: 'numeric', month: 'short', ...options, timeZone: timezone });
export const time = (value: string, timezone = 'Asia/Kolkata') => new Date(value).toLocaleTimeString('en-IN', { hour: 'numeric', minute: '2-digit', timeZone: timezone });
export const initials = (name: string) => name.split(' ').map(p => p[0]).slice(0,2).join('').toUpperCase();
export const pictures: Record<string, string> = {
  conference: 'https://images.unsplash.com/photo-1540575467063-178a50c2df87?auto=format&fit=crop&w=1000&q=85',
  design: 'https://images.unsplash.com/photo-1558655146-9f40138edfeb?auto=format&fit=crop&w=1000&q=85',
  startup: 'https://images.unsplash.com/photo-1511632765486-a01980e01a18?auto=format&fit=crop&w=1000&q=85',
  music: 'https://images.unsplash.com/photo-1506157786151-b8491531f063?auto=format&fit=crop&w=1000&q=85',
  workshop: 'https://images.unsplash.com/photo-1516321318423-f06f85e504b3?auto=format&fit=crop&w=1000&q=85',
  wellness: 'https://images.unsplash.com/photo-1544367567-0f2fcb009e0b?auto=format&fit=crop&w=1000&q=85',
  food: 'https://images.unsplash.com/photo-1555939594-58d7cb561ad1?auto=format&fit=crop&w=1000&q=85',
  community: 'https://images.unsplash.com/photo-1528605248644-14dd04022da1?auto=format&fit=crop&w=1000&q=85',
};
export const messageOf = (error: unknown) => error instanceof Error ? error.message : 'Something went wrong. Please try again.';
