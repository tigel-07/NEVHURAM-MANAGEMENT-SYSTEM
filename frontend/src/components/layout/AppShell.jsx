import { useState } from 'react'
import { NavLink, Outlet, Link } from 'react-router-dom'
import { navigation } from '../../app/navigation'
import { useAuth } from '../../features/auth/AuthContext'
export default function AppShell() {
  const { user, logout } = useAuth()
  const [busy, setBusy] = useState(false)
  const [error, setError] = useState('')
  async function signOut() {
    setBusy(true); setError('')
    try { await logout() } catch { setError('Could not sign out. Check the connection and retry.') }
    finally { setBusy(false) }
  }
  return <div className="app-shell"><aside><Link className="brand" to="/dashboard">NEVHURAM BUILDERS<span>Management System</span></Link><p className="eyebrow">STAFF WORKSPACE</p><nav aria-label="Main navigation">{navigation.filter(item => item.label !== 'Users' || user.role === 'ADMIN').map(item => <NavLink key={item.path} to={item.path}>{item.label}</NavLink>)}</nav><p className="sidebar-note">Private company workspace<br/>Business modules are still in development.</p></aside><div className="workspace"><header><div><strong>{user.displayName}</strong><span className="role-label">{user.role === 'ADMIN' ? 'Administrator' : 'Staff'}</span></div><button className="secondary" onClick={signOut} disabled={busy}>{busy ? 'Signing out?' : 'Sign out'}</button></header>{error && <p className="error banner" role="alert">{error}</p>}<main><Outlet /></main><footer>Private staff application ? Version 1 in development</footer></div></div>
}
