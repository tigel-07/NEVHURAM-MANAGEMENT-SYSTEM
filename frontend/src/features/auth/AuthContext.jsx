import { createContext, useContext, useEffect, useState } from 'react'
import { apiRequest, resetCsrf } from '../../services/api'
const AuthContext = createContext(null)
export function AuthProvider({ children }) {
  const [user, setUser] = useState(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  async function refresh() {
    setLoading(true); setError('')
    try { setUser(await apiRequest('/auth/session')) }
    catch (exception) { setUser(null); if (exception.status !== 401) setError('Cannot reach the server. Check that the backend is running, then retry.') }
    finally { setLoading(false) }
  }
  useEffect(() => {
    refresh()
    const ended = () => { setUser(null); resetCsrf() }
    window.addEventListener('session-ended', ended)
    return () => window.removeEventListener('session-ended', ended)
  }, [])
  async function login(username, password) {
    resetCsrf()
    await apiRequest('/auth/login', { method: 'POST', body: new URLSearchParams({ username, password }).toString(), headers: { 'Content-Type': 'application/x-www-form-urlencoded' } })
    resetCsrf()
    setUser(await apiRequest('/auth/session'))
    setError('')
  }
  async function logout() {
    await apiRequest('/auth/logout', { method: 'POST' })
    resetCsrf(); setUser(null)
  }
  return <AuthContext.Provider value={{ user, loading, error, refresh, login, logout }}>{children}</AuthContext.Provider>
}
export function useAuth() { return useContext(AuthContext) }
