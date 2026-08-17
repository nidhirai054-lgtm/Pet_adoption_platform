import { useEffect, useState } from 'react'
import { getAllPets, deletePet } from '../../api/petApi'
import { useAuth } from '../../context/AuthContext'
import { Link } from 'react-router-dom'
import StatusBadge from '../../components/StatusBadge'
import { getPetImageUrl } from '../../utils/petImage'

export default function PetListPage() {
  const { user } = useAuth()
  const [pets, setPets] = useState([])
  const [filtered, setFiltered] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [filters, setFilters] = useState({ species: '', breed: '', status: '' })

  useEffect(() => {
    if (!user?.token) { setLoading(false); return }
    getAllPets()
      .then(res => {
        const data = res.data?.content || res.data || []
        setPets(data); setFiltered(data)
      })
      .catch(() => setError('Failed to load pets.'))
      .finally(() => setLoading(false))
  }, [user])

  useEffect(() => {
    let result = pets
    if (filters.species) result = result.filter(p => p.species?.toLowerCase().includes(filters.species.toLowerCase()))
    if (filters.breed) result = result.filter(p => p.breed?.toLowerCase().includes(filters.breed.toLowerCase()))
    if (filters.status) result = result.filter(p => p.status === filters.status)
    setFiltered(result)
  }, [filters, pets])

  const handleDelete = async id => {
    if (!window.confirm('Delete this pet?')) return
    try { await deletePet(id); setPets(prev => prev.filter(p => p.id !== id)) }
    catch { alert('Failed to delete pet.') }
  }

  const canManage = user?.role === 'ADMIN' || user?.role === 'SHELTER_STAFF'

  return (
    <div className="p-6 max-w-6xl mx-auto">
      {/* Header */}
      <div className="flex items-center justify-between mb-6">
        <div>
          <h1 className="text-2xl font-bold text-gray-800">🐾 Pets</h1>
          <p className="text-sm text-gray-400 mt-1">{filtered.length} pet{filtered.length !== 1 ? 's' : ''} found</p>
        </div>
        {canManage && (
          <Link to="/pets/new" className="bg-indigo-600 text-white px-4 py-2 rounded-xl text-sm font-semibold hover:bg-indigo-700 transition shadow-sm flex items-center gap-2">
            + Add Pet
          </Link>
        )}
      </div>

      {/* Filters */}
      <div className="bg-white border border-gray-100 rounded-2xl p-4 mb-6 shadow-sm grid grid-cols-1 sm:grid-cols-3 gap-3">
        <input placeholder="🔍 Filter by species..." value={filters.species}
          onChange={e => setFilters(f => ({ ...f, species: e.target.value }))}
          className="border border-gray-200 rounded-xl px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-indigo-300" />
        <input placeholder="🔍 Filter by breed..." value={filters.breed}
          onChange={e => setFilters(f => ({ ...f, breed: e.target.value }))}
          className="border border-gray-200 rounded-xl px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-indigo-300" />
        <select value={filters.status} onChange={e => setFilters(f => ({ ...f, status: e.target.value }))}
          className="border border-gray-200 rounded-xl px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-indigo-300">
          <option value="">All Statuses</option>
          <option value="AVAILABLE">Available</option>
          <option value="ADOPTED">Adopted</option>
          <option value="UNDER_TREATMENT">Under Treatment</option>
        </select>
      </div>

      {loading && (
        <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-4">
          {[1,2,3,4,5,6].map(i => <div key={i} className="h-64 bg-gray-100 rounded-2xl animate-pulse" />)}
        </div>
      )}
      {error && <div className="bg-red-50 text-red-600 text-sm px-4 py-3 rounded-xl">{error}</div>}
      {!loading && filtered.length === 0 && (
        <div className="text-center py-16 text-gray-400">
          <p className="text-5xl mb-3">🐾</p>
          <p className="font-medium">No pets found</p>
          <p className="text-sm">Try adjusting your filters</p>
        </div>
      )}

      <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-4">
        {filtered.map(pet => (
          <div key={pet.id} className="bg-white border border-gray-100 rounded-2xl shadow-sm hover:shadow-md transition-all hover:-translate-y-0.5 overflow-hidden">

            {/* Pet Photo */}
            <div className="relative h-48 overflow-hidden bg-gray-100">
              <img
                src={getPetImageUrl(pet)}
                alt={pet.name}
                className="w-full h-full object-cover"
                onError={e => {
                  e.target.onerror = null
                  e.target.src = 'https://images.dog.ceo/breeds/mix/n02085620_7.jpg'
                }}
              />
              <div className="absolute top-2 right-2">
                <StatusBadge status={pet.status} />
              </div>
            </div>

            <div className="p-4">
              <h2 className="font-bold text-gray-800 text-lg mb-1">{pet.name}</h2>
              <div className="space-y-1 mb-3">
                <p className="text-sm text-gray-500">🦴 <span className="font-medium text-gray-700">{pet.species}</span>
                  {pet.breed && <span className="text-gray-400"> · {pet.breed}</span>}
                </p>
                {pet.age != null && <p className="text-sm text-gray-500">🎂 <span className="font-medium text-gray-700">{pet.age} yr{pet.age !== 1 ? 's' : ''} old</span></p>}
              </div>
              {pet.description && <p className="text-xs text-gray-400 mb-3 line-clamp-2">{pet.description}</p>}
              <div className="flex gap-2 pt-2 border-t border-gray-50">
                <Link to={`/pets/${pet.id}`} className="flex-1 text-center bg-indigo-50 text-indigo-600 text-xs font-semibold py-1.5 rounded-lg hover:bg-indigo-100 transition">View</Link>
                {canManage && (
                  <>
                    <Link to={`/pets/${pet.id}/edit`} className="flex-1 text-center bg-yellow-50 text-yellow-600 text-xs font-semibold py-1.5 rounded-lg hover:bg-yellow-100 transition">Edit</Link>
                    <button onClick={() => handleDelete(pet.id)} className="flex-1 text-center bg-red-50 text-red-500 text-xs font-semibold py-1.5 rounded-lg hover:bg-red-100 transition">Delete</button>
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
