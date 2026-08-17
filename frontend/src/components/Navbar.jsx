import { Link, useNavigate, useLocation } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'

const ROLE_COLORS = {
  ADMIN: 'bg-red-500',
  SHELTER_STAFF: 'bg-yellow-500',
  ADOPTER: 'bg-green-500',
}

export default function Navbar() {
  const { user, logout } = useAuth()
  const navigate = useNavigate()
  const location = useLocation()

  const handleLogout = () => { logout(); navigate('/login') }

  const isActive = (path) => location.pathname.startsWith(path)

  const navLinks = [
    { to: '/pets', label: '🐾 Pets' },
    { to: '/shelters', label: '🏠 Shelters' },
    { to: '/adoptions', label: '📋 Adoptions' },
  ]

  return (
    <nav className="bg-white border-b border-gray-100 shadow-sm px-6 py-3 flex items-center justify-between sticky top-0 z-40">
      <Link to="/dashboard" className="flex items-center gap-2">
        <span className="text-2xl">🐾</span>
        <span className="text-lg font-bold text-indigo-700">PetAdopt</span>
      </Link>

      {user && (
        <div className="flex items-center gap-1">
          {navLinks.map(({ to, label }) => (
            <Link key={to} to={to}
              className={`px-3 py-2 rounded-xl text-sm font-medium transition ${isActive(to) ? 'bg-indigo-50 text-indigo-700' : 'text-gray-500 hover:bg-gray-50 hover:text-gray-800'}`}>
              {label}
            </Link>
          ))}
        </div>
      )}

      {user && (
        <div className="flex items-center gap-3">
          <div className="flex items-center gap-2">
            <div className="w-8 h-8 bg-indigo-100 rounded-full flex items-center justify-center text-sm font-bold text-indigo-700">
              {user.username?.charAt(0).toUpperCase()}
            </div>
            <div className="hidden sm:block">
              <p className="text-sm font-semibold text-gray-700">{user.username}</p>
              <span className={`text-xs text-white font-semibold px-2 py-0.5 rounded-full ${ROLE_COLORS[user.role] || 'bg-gray-400'}`}>
                {user.role}
              </span>
            </div>
          </div>
          <button onClick={handleLogout}
            className="bg-gray-100 text-gray-600 px-3 py-1.5 rounded-xl text-sm font-semibold hover:bg-red-50 hover:text-red-600 transition">
            Logout
          </button>
        </div>
      )}
    </nav>
  )
}
