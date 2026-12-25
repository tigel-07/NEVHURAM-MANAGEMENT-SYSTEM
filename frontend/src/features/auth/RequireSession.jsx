import { Navigate, Outlet } from 'react-router-dom'
import { useAuth } from './AuthContext'
export default function RequireSession() {
  const { user, loading, error, refresh } = useAuth()
  if (loading) return <main><p role="status">Checking your session?</p></main>
  if (error) return <main><section className="panel"><h1>Server unavailable</h1><p role="alert">{error}</p><button onClick={refresh}>Retry</button></section></main>
  return user ? <Outlet /> : <Navigate to="/login" replace />
}
