import { BrowserRouter, Routes, Route, Navigate } from 'react-router-dom'
import { AuthProvider } from './context/AuthContext'
import ProtectedRoute from './components/ProtectedRoute'
import Navbar from './components/Navbar'
import Chatbot from './components/Chatbot'

import LoginPage from './pages/auth/LoginPage'
import RegisterPage from './pages/auth/RegisterPage'
import DashboardPage from './pages/dashboard/DashboardPage'
import PetListPage from './pages/pets/PetListPage'
import PetDetailPage from './pages/pets/PetDetailPage'
import PetFormPage from './pages/pets/PetFormPage'
import ShelterListPage from './pages/shelters/ShelterListPage'
import ShelterDetailPage from './pages/shelters/ShelterDetailPage'
import ShelterFormPage from './pages/shelters/ShelterFormPage'
import AdoptionListPage from './pages/adoptions/AdoptionListPage'
import AdoptionDetailPage from './pages/adoptions/AdoptionDetailPage'
import AdoptionFormPage from './pages/adoptions/AdoptionFormPage'
import AuthTestPage from './pages/AuthTestPage'

import NotFoundPage from './pages/NotFoundPage'
import UnauthorizedPage from './pages/UnauthorizedPage'

const MANAGE_ROLES = ['ADMIN', 'SHELTER_STAFF']
const ALL_ROLES = ['ADMIN', 'SHELTER_STAFF', 'ADOPTER']

function Layout({ children }) {
  return (
    <div className="min-h-screen bg-gray-50">
      <Navbar />
      <main>{children}</main>
    </div>
  )
}

export default function App() {
  return (
    <BrowserRouter>
      <AuthProvider>
        <Routes>
          <Route path="/login" element={<LoginPage />} />
          <Route path="/register" element={<RegisterPage />} />
          <Route path="/unauthorized" element={<UnauthorizedPage />} />
          <Route path="/auth-test" element={<AuthTestPage />} />

          <Route path="/dashboard" element={
            <ProtectedRoute roles={ALL_ROLES}>
              <Layout><DashboardPage /></Layout>
            </ProtectedRoute>
          } />

          <Route path="/pets" element={
            <ProtectedRoute roles={ALL_ROLES}>
              <Layout><PetListPage /></Layout>
            </ProtectedRoute>
          } />
          <Route path="/pets/new" element={
            <ProtectedRoute roles={MANAGE_ROLES}>
              <Layout><PetFormPage /></Layout>
            </ProtectedRoute>
          } />
          <Route path="/pets/:id" element={
            <ProtectedRoute roles={ALL_ROLES}>
              <Layout><PetDetailPage /></Layout>
            </ProtectedRoute>
          } />
          <Route path="/pets/:id/edit" element={
            <ProtectedRoute roles={MANAGE_ROLES}>
              <Layout><PetFormPage /></Layout>
            </ProtectedRoute>
          } />

          <Route path="/shelters" element={
            <ProtectedRoute roles={ALL_ROLES}>
              <Layout><ShelterListPage /></Layout>
            </ProtectedRoute>
          } />
          <Route path="/shelters/new" element={
            <ProtectedRoute roles={MANAGE_ROLES}>
              <Layout><ShelterFormPage /></Layout>
            </ProtectedRoute>
          } />
          <Route path="/shelters/:id" element={
            <ProtectedRoute roles={ALL_ROLES}>
              <Layout><ShelterDetailPage /></Layout>
            </ProtectedRoute>
          } />
          <Route path="/shelters/:id/edit" element={
            <ProtectedRoute roles={MANAGE_ROLES}>
              <Layout><ShelterFormPage /></Layout>
            </ProtectedRoute>
          } />

          <Route path="/adoptions" element={
            <ProtectedRoute roles={ALL_ROLES}>
              <Layout><AdoptionListPage /></Layout>
            </ProtectedRoute>
          } />
          <Route path="/adoptions/new" element={
            <ProtectedRoute roles={ALL_ROLES}>
              <Layout><AdoptionFormPage /></Layout>
            </ProtectedRoute>
          } />
          <Route path="/adoptions/:id" element={
            <ProtectedRoute roles={ALL_ROLES}>
              <Layout><AdoptionDetailPage /></Layout>
            </ProtectedRoute>
          } />



          <Route path="/" element={<Navigate to="/dashboard" replace />} />
          <Route path="*" element={<NotFoundPage />} />
        </Routes>
        <Chatbot />
      </AuthProvider>
    </BrowserRouter>
  )
}
