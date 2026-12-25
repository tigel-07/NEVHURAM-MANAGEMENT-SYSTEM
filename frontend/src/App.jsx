import { Navigate, Route, Routes, Link } from 'react-router-dom'
import { AuthProvider } from './features/auth/AuthContext'
import RequireSession from './features/auth/RequireSession'
import AppShell from './components/layout/AppShell'
import DashboardPage from './features/dashboard/DashboardPage'
import LoginPage from './features/auth/LoginPage'
import ClientsPage from './features/clients/ClientsPage'
import ProjectsPage from './features/projects/ProjectsPage'
import DocumentsPage from './features/documents/DocumentsPage'
import UsersPage from './features/users/UsersPage'
export default function App() {
  return <AuthProvider><Routes><Route path="/login" element={<LoginPage/>}/><Route element={<RequireSession/>}><Route element={<AppShell/>}><Route index element={<Navigate to="/dashboard" replace/>}/><Route path="dashboard" element={<DashboardPage/>}/><Route path="clients" element={<ClientsPage/>}/><Route path="projects" element={<ProjectsPage/>}/><Route path="documents" element={<DocumentsPage/>}/><Route path="users" element={<UsersPage/>}/><Route path="*" element={<><h1>Page not found</h1><Link to="/dashboard">Go to dashboard</Link></>}/></Route></Route></Routes></AuthProvider>
}
