import { useEffect, useRef, useState } from 'react'
import { apiRequest } from '../../services/api'
import { useAuth } from '../auth/AuthContext'
export default function UsersPage() {
  const { user } = useAuth()
  if (user.role !== 'ADMIN') return <><h1>Access denied</h1><p>Account management is available to administrators.</p></>
  return <AccountManagement />
}
function AccountManagement() {
  const [result, setResult] = useState(null)
  const [page, setPage] = useState(0)
  const [loading, setLoading] = useState(true)
  const [busy, setBusy] = useState(false)
  const [error, setError] = useState('')
  const [notice, setNotice] = useState('')
  const [confirm, setConfirm] = useState(null)
  const confirmation = useRef(null)
  useEffect(() => { if (confirm) confirmation.current?.focus() }, [confirm])
  const [form, setForm] = useState({ username: '', displayName: '', password: '' })
  async function load() {
    setLoading(true); setError('')
    try { setResult(await apiRequest(`/users?page=${page}&size=20`)) }
    catch (exception) { setError(exception.message) }
    finally { setLoading(false) }
  }
  useEffect(() => { load() }, [page])
  async function create(event) {
    event.preventDefault(); setBusy(true); setError(''); setNotice('')
    if (new TextEncoder().encode(form.password).length > 72) { setError('Password must be at most 72 UTF-8 bytes.'); setBusy(false); return }
    try {
      await apiRequest('/users', { method: 'POST', body: JSON.stringify(form) })
      setForm({ username: '', displayName: '', password: '' }); setNotice('Staff account created. Share the initial credentials privately with that staff member.')
      if (page !== 0) setPage(0); else await load()
    } catch (exception) { setError(exception.message); setForm(current => ({ ...current, password: '' })) }
    finally { setBusy(false) }
  }
  async function deactivate() {
    setBusy(true); setError(''); setNotice('')
    try { await apiRequest(`/users/${confirm.id}/deactivate`, { method: 'POST' }); setNotice('Account deactivated. Its historical identity is retained.'); setConfirm(null); await load() }
    catch (exception) { setError(exception.message) }
    finally { setBusy(false) }
  }
  function field(event) { setForm(current => ({ ...current, [event.target.name]: event.target.value })) }
  return <><p className="eyebrow">ADMINISTRATION</p><h1>Staff accounts</h1><p className="intro">Create staff accounts and deactivate access when needed. Accounts are retained for historical authorship.</p>{error && <p className="error" role="alert">{error}</p>}{notice && <p className="success" role="status">{notice}</p>}<section className="panel"><h2>Create a staff account</h2><p>New accounts receive the STAFF role.</p><form onSubmit={create} className="account-form"><div><label htmlFor="displayName">Display name</label><input id="displayName" name="displayName" required maxLength={120} value={form.displayName} onChange={field} disabled={busy}/></div><div><label htmlFor="new-username">Login name</label><input id="new-username" name="username" autoComplete="off" required minLength={3} maxLength={64} pattern="[A-Za-z0-9._\-]{3,64}" aria-describedby="login-help" value={form.username} onChange={field} disabled={busy}/><p id="login-help" className="help">3?64 letters, numbers, dots, underscores or hyphens.</p></div><div><label htmlFor="new-password">Initial password</label><input id="new-password" name="password" type="password" autoComplete="new-password" required minLength={12} maxLength={72} aria-describedby="password-help" value={form.password} onChange={field} disabled={busy}/><p id="password-help" className="help">At least 12 characters, up to 72 UTF-8 bytes. Share privately.</p></div><div><button type="submit" disabled={busy}>{busy ? 'Please wait?' : 'Create staff account'}</button></div></form></section><section className="panel"><h2>Accounts</h2>{loading ? <p role="status">Loading accounts?</p> : result ? <><div className="table-scroll"><table><caption className="sr-only">Company staff accounts</caption><thead><tr><th scope="col">Name</th><th scope="col">Login name</th><th scope="col">Role</th><th scope="col">Status</th><th scope="col">Action</th></tr></thead><tbody>{result.content.length === 0 ? <tr><td colSpan={5}>No accounts found.</td></tr> : result.content.map(account => <tr key={account.id}><td>{account.displayName}</td><td>{account.username}</td><td>{account.role}</td><td>{account.active ? 'Active' : 'Inactive'}</td><td>{account.active && <button className="secondary" disabled={busy} onClick={() => setConfirm(account)}>Deactivate<span className="sr-only"> {account.displayName}</span></button>}</td></tr>)}</tbody></table></div><div className="pagination"><button className="secondary" disabled={page === 0 || busy} onClick={() => setPage(p => p - 1)}>Previous</button><span>Page {result.number + 1} of {Math.max(1, result.totalPages)}</span><button className="secondary" disabled={page + 1 >= result.totalPages || busy} onClick={() => setPage(p => p + 1)}>Next</button></div></> : <button onClick={load}>Retry loading accounts</button>}</section>{confirm && <section className="notice" aria-labelledby="deactivate-title" ref={confirmation} tabIndex={-1}><h2 id="deactivate-title">Deactivate {confirm.displayName}?</h2><p>This account will lose access. Existing records and authorship will be preserved. The last active administrator cannot be deactivated.</p><div className="actions"><button onClick={deactivate} disabled={busy}>Confirm deactivation</button><button className="secondary" onClick={() => setConfirm(null)} disabled={busy}>Cancel</button></div></section>}</>
}
