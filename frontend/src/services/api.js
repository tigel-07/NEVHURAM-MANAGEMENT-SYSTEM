let csrf = null
export class ApiError extends Error {
  constructor(message, status) { super(message); this.name = 'ApiError'; this.status = status }
}
export function resetCsrf() { csrf = null }
async function readResponse(response) {
  if (!response.ok) {
    const problem = await response.json().catch(() => null)
    if (response.status === 401) window.dispatchEvent(new Event('session-ended'))
    if (response.status === 403) resetCsrf()
    throw new ApiError(problem?.detail || `Request failed (${response.status})`, response.status)
  }
  return response.status === 204 ? null : response.json()
}
export async function apiRequest(path, options = {}) {
  if (!path.startsWith('/') || path.startsWith('//') || path.includes('://')) throw new Error('Use an API-relative path')
  const method = (options.method || 'GET').toUpperCase()
  const headers = new Headers({ Accept: 'application/json', ...(options.body ? { 'Content-Type': 'application/json' } : {}), ...options.headers })
  if (!['GET', 'HEAD', 'OPTIONS'].includes(method)) {
    if (!csrf) csrf = await readResponse(await fetch('/api/auth/csrf', { credentials: 'same-origin', cache: 'no-store' }))
    headers.set(csrf.headerName, csrf.token)
  }
  return readResponse(await fetch(`/api${path}`, { ...options, method, credentials: 'same-origin', cache: 'no-store', headers }))
}
