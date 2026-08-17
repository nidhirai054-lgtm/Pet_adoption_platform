import { useEffect, useState } from 'react'
import { useParams, useNavigate, Link } from 'react-router-dom'
import { getShelterById } from '../../api/shelterApi'
import { useAuth } from '../../context/AuthContext'
import StatusBadge from '../../components/StatusBadge'

export default function ShelterDetailPage() {
  const { id } = useParams()
  const { user } = useAuth()
  const navigate = useNavigate()
  const [shelter, setShelter] = useState(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  useEffect(() => {
    getShelterById(id)
      .then(res => setShelter(res.data))
      .catch(() => setError('Failed to load shelter.'))
      .finally(() => setLoading(false))
  }, [id])

  if (loading) return (
    <div className="p-6 max-w-2xl mx-auto">
      <div className="h-64 bg-gray-100 rounded-2xl animate-pulse" />
    </div>
  )
  if (error) return <div className="p-6 text-red-500 text-center">{error}</div>
  if (!shelter) return null

  const canManage = user?.role === 'ADMIN' || user?.role === 'SHELTER_STAFF'

  return (
    <div className="p-6 max-w-2xl mx-auto">
      <button onClick={() => navigate(-1)} className="flex items-center gap-1 text-indigo-600 text-sm mb-4 hover:underline">
        ← Back to Shelters
      </button>

      <div className="bg-white border border-gray-100 rounded-2xl shadow-sm overflow-hidden">
        <div className="bg-gradient-to-br from-purple-100 to-indigo-100 h-32 flex items-center justify-center text-7xl">🏠</div>
        <div className="p-6">
          <div className="flex items-start justify-between mb-4">
            <div>
              <h1 className="text-2xl font-bold text-gray-800">{shelter.name}</h1>
              <p className="text-gray-400 text-sm mt-1">Shelter ID: #{shelter.id}</p>
            </div>
            <StatusBadge status={shelter.status} />
          </div>

          <div className="grid grid-cols-2 gap-3 mb-4">
            {[
              { label: 'Address', value: shelter.address, icon: '📍' },
              { label: 'City', value: shelter.city, icon: '🏙️' },
              { label: 'Phone', value: shelter.phone, icon: '📞' },
              { label: 'Email', value: shelter.email, icon: '✉️' },
            ].map(({ label, value, icon }) => (
              <div key={label} className="bg-gray-50 rounded-xl p-3">
                <p className="text-xs text-gray-400 mb-1">{icon} {label}</p>
                <p className="text-sm font-semibold text-gray-700">{value || '—'}</p>
              </div>
            ))}
          </div>

          {shelter.description && (
            <div className="bg-indigo-50 rounded-xl p-4 mb-4">
              <p className="text-xs text-indigo-400 mb-1">📝 About</p>
              <p className="text-sm text-indigo-700">{shelter.description}</p>
            </div>
          )}

          {canManage && (
            <Link to={`/shelters/${shelter.id}/edit`}
              className="inline-block bg-yellow-500 text-white px-4 py-2 rounded-xl text-sm font-semibold hover:bg-yellow-600 transition">
              ✏️ Edit Shelter
            </Link>
          )}
        </div>
      </div>
    </div>
  )
}
