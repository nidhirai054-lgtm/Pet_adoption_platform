import { useEffect, useState } from 'react'
import { getAllShelters, deleteShelter } from '../../api/shelterApi'
import { useAuth } from '../../context/AuthContext'
import { Link } from 'react-router-dom'
import StatusBadge from '../../components/StatusBadge'

export default function ShelterListPage() {
  const { user } = useAuth()
  const [shelters, setShelters] = useState([])
  const [filtered, setFiltered] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [search, setSearch] = useState('')

  useEffect(() => {
    getAllShelters()
      .then(res => {
        const data = res.data?.content || res.data || []
        setShelters(data); setFiltered(data)
      })
      .catch(() => setError('Failed to load shelters.'))
      .finally(() => setLoading(false))
  }, [])

  useEffect(() => {
    if (!search) { setFiltered(shelters); return }
    setFiltered(shelters.filter(s =>
      s.name?.toLowerCase().includes(search.toLowerCase()) ||
      s.city?.toLowerCase().includes(search.toLowerCase())
    ))
  }, [search, shelters])

  const handleDelete = async id => {
    if (!window.confirm('Delete this shelter?')) return
    try { await deleteShelter(id); setShelters(prev => prev.filter(s => s.id !== id)) }
    catch { alert('Failed to delete shelter.') }
  }

  const canManage = user?.role === 'ADMIN' || user?.role === 'SHELTER_STAFF'

  return (
    <div className="p-6 max-w-6xl mx-auto">
      <div className="flex items-center justify-between mb-6">
        <div>
          <h1 className="text-2xl font-bold text-gray-800">🏠 Shelters</h1>
          <p className="text-sm text-gray-400 mt-1">{filtered.length} shelter{filtered.length !== 1 ? 's' : ''} found</p>
        </div>
        {canManage && (
          <Link to="/shelters/new" className="bg-indigo-600 text-white px-4 py-2 rounded-xl text-sm font-semibold hover:bg-indigo-700 transition shadow-sm">
            + Add Shelter
          </Link>
        )}
      </div>

      {/* Search */}
      <div className="bg-white border border-gray-100 rounded-2xl p-4 mb-6 shadow-sm">
        <input placeholder="🔍 Search by name or city..." value={search}
          onChange={e => setSearch(e.target.value)}
          className="w-full border border-gray-200 rounded-xl px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-indigo-300" />
      </div>

      {loading && (
        <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-4">
          {[1,2,3].map(i => <div key={i} className="h-40 bg-gray-100 rounded-2xl animate-pulse" />)}
        </div>
      )}
      {error && <div className="bg-red-50 text-red-600 text-sm px-4 py-3 rounded-xl">{error}</div>}
      {!loading && filtered.length === 0 && (
        <div className="text-center py-16 text-gray-400">
          <p className="text-5xl mb-3">🏠</p>
          <p className="font-medium">No shelters found</p>
        </div>
      )}

      <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-4">
        {filtered.map(s => (
          <div key={s.id} className="bg-white border border-gray-100 rounded-2xl shadow-sm hover:shadow-md transition-all hover:-translate-y-0.5 overflow-hidden">
            <div className="bg-gradient-to-br from-purple-50 to-indigo-50 h-20 flex items-center justify-center text-5xl">🏠</div>
            <div className="p-4">
              <div className="flex items-center justify-between mb-2">
                <h2 className="font-bold text-gray-800">{s.name}</h2>
                <StatusBadge status={s.status} />
              </div>
              <div className="space-y-1 mb-3">
                <p className="text-sm text-gray-500">📍 {s.city}</p>
                {s.phone && <p className="text-sm text-gray-500">📞 {s.phone}</p>}
                {s.email && <p className="text-sm text-gray-400 truncate">✉️ {s.email}</p>}
              </div>
              <div className="flex gap-2 pt-2 border-t border-gray-50">
                <Link to={`/shelters/${s.id}`} className="flex-1 text-center bg-indigo-50 text-indigo-600 text-xs font-semibold py-1.5 rounded-lg hover:bg-indigo-100 transition">View</Link>
                {canManage && (
                  <>
                    <Link to={`/shelters/${s.id}/edit`} className="flex-1 text-center bg-yellow-50 text-yellow-600 text-xs font-semibold py-1.5 rounded-lg hover:bg-yellow-100 transition">Edit</Link>
                    {user?.role === 'ADMIN' && (
                      <button onClick={() => handleDelete(s.id)} className="flex-1 text-center bg-red-50 text-red-500 text-xs font-semibold py-1.5 rounded-lg hover:bg-red-100 transition">Delete</button>
                    )}
                  </>
                )}
              </div>
            </div>
          </div>
        ))}
      </div>
    </div>
  )
}
