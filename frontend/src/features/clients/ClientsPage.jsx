import { useEffect, useRef, useState } from 'react'
import { apiRequest } from '../../services/api'
import { useAuth } from '../auth/AuthContext'

const blankClient = { name: '', phone: '', email: '', address: '', notes: '' }

export default function ClientsPage() {
  const { user } = useAuth()
  if (user.role !== 'ADMIN') return <><h1>Access denied</h1><p>Client records are available to administrators only.</p></>
  return <ClientManagement />
}

function ClientManagement() {
  const [result, setResult] = useState(null)
  const [page, setPage] = useState(0)
  const [query, setQuery] = useState('')
  const [showArchived, setShowArchived] = useState(false)
  const [loading, setLoading] = useState(true)
  const [busy, setBusy] = useState(false)
  const [error, setError] = useState('')
  const [notice, setNotice] = useState('')
  const [form, setForm] = useState(blankClient)
  const [editing, setEditing] = useState(null)
  const [archiveTarget, setArchiveTarget] = useState(null)
  const nameInput = useRef(null)

  async function load() {
    setLoading(true); setError('')
    try {
      const parameters = new URLSearchParams({ query, page: String(page), size: '20', includeArchived: String(showArchived) })
      setResult(await apiRequest(`/clients?${parameters}`))
    } catch (exception) { setError(exception.message) }
    finally { setLoading(false) }
  }
  useEffect(() => { load() }, [page, showArchived])
  async function search(event) { event.preventDefault(); if (page !== 0) setPage(0); else await load() }
  function field(event) { setForm(current => ({ ...current, [event.target.name]: event.target.value })) }
  function beginEdit(client) {
    setEditing(client); setForm({ name: client.name, phone: client.phone, email: client.email || '', address: client.address || '', notes: client.notes || '' })
    setError(''); setNotice(''); nameInput.current?.focus()
  }
  function cancelEdit() { setEditing(null); setForm(blankClient); setError('') }
  async function save(event) {
    event.preventDefault(); setBusy(true); setError(''); setNotice('')
    try {
      const path = editing ? `/clients/${editing.id}` : '/clients'
      await apiRequest(path, { method: editing ? 'PUT' : 'POST', body: JSON.stringify(form) })
      setNotice(editing ? 'Client record updated.' : 'Client record created.'); cancelEdit()
      if (page !== 0) setPage(0); else await load()
    } catch (exception) { setError(exception.message) }
    finally { setBusy(false) }
  }
  async function archive() {
    setBusy(true); setError(''); setNotice('')
    try { await apiRequest(`/clients/${archiveTarget.id}/archive`, { method: 'POST' }); setArchiveTarget(null); setNotice('Client archived. Its history is retained.'); await load() }
    catch (exception) { setError(exception.message) }
    finally { setBusy(false) }
  }

  return <><p className="eyebrow">CLIENT RECORDS</p><h1>Clients</h1><p className="intro">Keep client contact details and notes in one private company record. Archived clients remain available when included in the search.</p>
    {error && <p className="error" role="alert">{error}</p>}{notice && <p className="success" role="status">{notice}</p>}
    <section className="panel"><h2>{editing ? `Edit ${editing.name}` : 'Add a client'}</h2><p>{editing ? 'Update the record. Archived records cannot be edited.' : 'Required fields are marked. Avoid placing sensitive payment or identity information in notes.'}</p>
      <form onSubmit={save} className="client-form"><div><label htmlFor="client-name">Client or company name</label><input ref={nameInput} id="client-name" name="name" required maxLength={160} value={form.name} onChange={field} disabled={busy}/></div><div><label htmlFor="client-phone">Phone number</label><input id="client-phone" name="phone" type="tel" required maxLength={64} value={form.phone} onChange={field} disabled={busy}/></div><div><label htmlFor="client-email">Email <span className="optional">(optional)</span></label><input id="client-email" name="email" type="email" maxLength={254} value={form.email} onChange={field} disabled={busy}/></div><div><label htmlFor="client-address">Address <span className="optional">(optional)</span></label><input id="client-address" name="address" maxLength={500} value={form.address} onChange={field} disabled={busy}/></div><div className="full-width"><label htmlFor="client-notes">Notes <span className="optional">(optional)</span></label><textarea id="client-notes" name="notes" maxLength={5000} value={form.notes} onChange={field} disabled={busy}/></div><div className="actions"><button type="submit" disabled={busy}>{busy ? 'Saving…' : editing ? 'Save changes' : 'Create client'}</button>{editing && <button type="button" className="secondary" onClick={cancelEdit} disabled={busy}>Cancel</button>}</div></form>
    </section>
    <section className="panel"><div className="section-heading"><div><h2>Client directory</h2><p>Search by name, phone number, or email.</p></div><label className="checkbox"><input type="checkbox" checked={showArchived} onChange={event => { setShowArchived(event.target.checked); setPage(0) }} disabled={busy}/> Include archived</label></div>
      <form className="search-form" onSubmit={search}><label className="sr-only" htmlFor="client-search">Search clients</label><input id="client-search" value={query} maxLength={160} onChange={event => setQuery(event.target.value)} placeholder="Search clients"/><button type="submit" disabled={loading || busy}>Search</button></form>
      {loading ? <p role="status">Loading clients…</p> : result ? <><div className="table-scroll"><table><caption className="sr-only">Company client records</caption><thead><tr><th scope="col">Client</th><th scope="col">Contact</th><th scope="col">Updated by</th><th scope="col">Status</th><th scope="col">Actions</th></tr></thead><tbody>{result.content.length === 0 ? <tr><td colSpan={5}>No client records found.</td></tr> : result.content.map(client => <tr key={client.id}><td><strong>{client.name}</strong>{client.email && <span className="table-detail">{client.email}</span>}</td><td>{client.phone}{client.address && <span className="table-detail">{client.address}</span>}</td><td>{client.updatedBy?.displayName || '—'}</td><td>{client.archivedAt ? 'Archived' : 'Active'}</td><td><div className="table-actions">{!client.archivedAt && <><button className="secondary" disabled={busy} onClick={() => beginEdit(client)}>Edit<span className="sr-only"> {client.name}</span></button><button className="secondary" disabled={busy} onClick={() => setArchiveTarget(client)}>Archive<span className="sr-only"> {client.name}</span></button></>}</div></td></tr>)}</tbody></table></div><div className="pagination"><button className="secondary" disabled={page === 0 || busy} onClick={() => setPage(current => current - 1)}>Previous</button><span>Page {result.number + 1} of {Math.max(1, result.totalPages)}</span><button className="secondary" disabled={page + 1 >= result.totalPages || busy} onClick={() => setPage(current => current + 1)}>Next</button></div></> : <button onClick={load}>Retry loading clients</button>}
    </section>
    {archiveTarget && <section className="notice" aria-labelledby="archive-title"><h2 id="archive-title">Archive {archiveTarget.name}?</h2><p>This removes the client from normal results. The client and its historical links are retained.</p><div className="actions"><button onClick={archive} disabled={busy}>Confirm archive</button><button className="secondary" onClick={() => setArchiveTarget(null)} disabled={busy}>Cancel</button></div></section>}
  </>
}
