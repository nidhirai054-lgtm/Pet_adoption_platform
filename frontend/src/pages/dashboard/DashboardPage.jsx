import { useEffect, useState } from 'react'
import { useAuth } from '../../context/AuthContext'
import { getAllPets } from '../../api/petApi'
import { getAllAdoptions } from '../../api/adoptionApi'
import { getAllShelters } from '../../api/shelterApi'
import { Link } from 'react-router-dom'

const StatCard = ({ title, value, icon, gradient }) => (
  <div className={`rounded-2xl p-5 text-white shadow-lg ${gradient} flex items-center gap-4`}>
    <div className="text-4xl bg-white bg-opacity-20 rounded-xl p-3">{icon}</div>
    <div>
      <p className="text-sm font-medium opacity-80">{title}</p>
      <p className="text-3xl font-bold">{value ?? '—'}</p>
    </div>
  </div>
)

const QuickLink = ({ to, icon, title, desc, color }) => (
  <Link to={to} className={`block bg-white rounded-2xl p-5 border-l-4 ${color} shadow-sm hover:shadow-md transition-all hover:-translate-y-0.5`}>
    <div className="flex items-center gap-3 mb-1">
      <span className="text-2xl">{icon}</span>
      <p className="font-bold text-gray-800">{title}</p>
    </div>
    <p className="text-sm text-gray-400 ml-9">{desc}</p>
  </Link>
)

export default function DashboardPage() {
  const { user } = useAuth()
  const [stats, setStats] = useState({})
  const [loading, setLoading] = useState(true)

  useEffect(() => {
    if (!user?.token) { setLoading(false); return }
    const timer = setTimeout(async () => {
      try {
        const [pets, adoptions, shelters] = await Promise.all([getAllPets(), getAllAdoptions(), getAllShelters()])
        const petsData = pets.data?.content || pets.data || []
        const adoptionsData = adoptions.data || []
        const sheltersData = shelters.data?.content || shelters.data || []
        setStats({
          totalPets: petsData.length,
          availablePets: petsData.filter(p => p.status === 'AVAILABLE').length,
          totalAdoptions: adoptionsData.length,
          pendingAdoptions: adoptionsData.filter(a => a.status === 'PENDING').length,
          totalShelters: sheltersData.length,
        })
      } catch { setStats({}) }
      finally { setLoading(false) }
    }, 100)
    return () => clearTimeout(timer)
  }, [user])

  const isAdmin = user?.role === 'ADMIN'
  const isStaff = user?.role === 'SHELTER_STAFF'

  const statCards = [
    { title: 'Total Pets', value: stats.totalPets || 0, icon: '🐶', gradient: 'bg-gradient-to-br from-indigo-500 to-indigo-700' },
    { title: 'Available Pets', value: stats.availablePets || 0, icon: '✅', gradient: 'bg-gradient-to-br from-green-500 to-green-700' },
    { title: 'Total Adoptions', value: stats.totalAdoptions || 0, icon: '📋', gradient: 'bg-gradient-to-br from-blue-500 to-blue-700' },
    { title: 'Pending Adoptions', value: stats.pendingAdoptions || 0, icon: '⏳', gradient: 'bg-gradient-to-br from-yellow-500 to-orange-500' },
    { title: 'Total Shelters', value: stats.totalShelters || 0, icon: '🏠', gradient: 'bg-gradient-to-br from-purple-500 to-purple-700' },
  ]

  const visibleStats = isAdmin ? statCards : isStaff ? statCards.filter((_, i) => i !== 2) : statCards.filter((_, i) => [0, 1, 4].includes(i))

  return (
    <div className="p-6 max-w-6xl mx-auto">
      {/* Header */}
      <div className="mb-8 bg-gradient-to-r from-indigo-600 to-purple-600 rounded-2xl p-6 text-white shadow-lg">
        <div className="flex items-center gap-4">
          <div className="w-14 h-14 bg-white bg-opacity-20 rounded-full flex items-center justify-center text-3xl">
            {user?.role === 'ADMIN' ? '👑' : user?.role === 'SHELTER_STAFF' ? '🏢' : '🏠'}
          </div>
          <div>
            <h1 className="text-2xl font-bold">Welcome back, {user?.username}! 👋</h1>
            <span className="inline-block mt-1 bg-white bg-opacity-20 text-white text-xs font-semibold px-3 py-1 rounded-full">
              {user?.role}
            </span>
          </div>
        </div>
      </div>

      {/* Stats */}
      {loading ? (
        <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-4 mb-8">
          {[1,2,3].map(i => <div key={i} className="h-24 bg-gray-200 rounded-2xl animate-pulse" />)}
        </div>
      ) : (
        <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-4 mb-8">
          {visibleStats.map(c => <StatCard key={c.title} {...c} />)}
        </div>
      )}

      {/* Quick Links */}
      <h2 className="text-lg font-bold text-gray-700 mb-3">Quick Actions</h2>
      <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-4">
        <QuickLink to="/pets" icon="🐾" title="Browse Pets" desc="Search and filter available pets" color="border-indigo-500" />
        <QuickLink to="/adoptions" icon="📋" title="Adoptions" desc="Track adoption requests" color="border-blue-500" />
        <QuickLink to="/shelters" icon="🏠" title="Shelters" desc="View all registered shelters" color="border-purple-500" />
        {(isAdmin || isStaff) && <QuickLink to="/pets/new" icon="➕" title="Add Pet" desc="Register a new pet" color="border-green-500" />}
        {(isAdmin || isStaff) && <QuickLink to="/shelters/new" icon="🏗️" title="Add Shelter" desc="Register a new shelter" color="border-yellow-500" />}
        {!isAdmin && !isStaff && <QuickLink to="/adoptions/new" icon="❤️" title="Adopt a Pet" desc="Submit an adoption request" color="border-pink-500" />}
      </div>
    </div>
  )
}
