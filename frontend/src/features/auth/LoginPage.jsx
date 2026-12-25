import { useState } from 'react'
import { Navigate } from 'react-router-dom'
import { useAuth } from './AuthContext'
export default function LoginPage() {
  const { user, loading, login } = useAuth()
  const [username, setUsername] = useState('')
  const [password, setPassword] = useState('')
  const [busy, setBusy] = useState(false)
  const [error, setError] = useState('')
  if (loading) return <main><p role="status">Checking your session?</p></main>
  if (user) return <Navigate to="/dashboard" replace />
  async function submit(event) {
    event.preventDefault(); setBusy(true); setError('')
    try { await login(username, password) }
    catch (exception) { setError(exception.status === 401 ? 'Sign-in failed. Check your login name and password, or contact your administrator.' : 'Could not sign in. Check the server connection and try again.') }
    finally { setPassword(''); setBusy(false) }
  }
  return <main className="login-page"><section className="panel"><p className="eyebrow">NEVHURAM BUILDERS</p><h1>Staff sign in</h1><p>Access your company workspace using an administrator-managed account.</p><form onSubmit={submit}><label htmlFor="username">Login name</label><input id="username" name="username" autoComplete="username" value={username} onChange={e => setUsername(e.target.value)} required maxLength={64} disabled={busy}/><label htmlFor="password">Password</label><input id="password" name="password" type="password" autoComplete="current-password" value={password} onChange={e => setPassword(e.target.value)} required disabled={busy}/>{error && <p className="error" role="alert">{error}</p>}<button type="submit" disabled={busy}>{busy ? 'Signing in?' : 'Sign in'}</button></form><p className="help">Accounts are created by your administrator. There is no public registration.</p></section></main>
}
