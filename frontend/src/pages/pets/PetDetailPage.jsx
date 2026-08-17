import { useEffect, useState } from 'react'
import { useParams, useNavigate, Link } from 'react-router-dom'
import { getPetById, getHealthRecords, getVaccinations } from '../../api/petApi'
import { useAuth } from '../../context/AuthContext'
import StatusBadge from '../../components/StatusBadge'
import { getPetImageUrl } from '../../utils/petImage'

export default function PetDetailPage() {
  const { id } = useParams()
  const { user } = useAuth()
  const navigate = useNavigate()
  const [pet, setPet] = useState(null)
  const [healthRecords, setHealthRecords] = useState([])
  const [vaccinations, setVaccinations] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [activeTab, setActiveTab] = useState('info')

  useEffect(() => {
    Promise.all([getPetById(id), getHealthRecords(id), getVaccinations(id)])
      .then(([petRes, hrRes, vacRes]) => {
        setPet(petRes.data)
        setHealthRecords(hrRes.data)
        setVaccinations(vacRes.data)
      })
      .catch(() => setError('Failed to load pet details.'))
      .finally(() => setLoading(false))
  }, [id])

  if (loading) return (
    <div className="p-6 max-w-3xl mx-auto">
      <div className="h-64 bg-gray-100 rounded-2xl animate-pulse mb-4" />
      <div className="h-32 bg-gray-100 rounded-2xl animate-pulse" />
    </div>
  )
  if (error) return <div className="p-6 text-red-500 text-center">{error}</div>
  if (!pet) return null

  const canManage = user?.role === 'ADMIN' || user?.role === 'SHELTER_STAFF'

  return (
    <div className="p-6 max-w-3xl mx-auto">
      <button onClick={() => navigate(-1)} className="flex items-center gap-1 text-indigo-600 text-sm mb-4 hover:underline">
        ← Back to Pets
      </button>

      {/* Hero Card */}
      <div className="bg-white border border-gray-100 rounded-2xl shadow-sm overflow-hidden mb-4">

        {/* Pet Photo */}
        <div className="relative h-64 overflow-hidden bg-gray-100">
          <img
            src={getPetImageUrl(pet)}
            alt={pet.name}
            className="w-full h-full object-cover"
            onError={e => {
              e.target.onerror = null
              e.target.src = 'https://images.dog.ceo/breeds/mix/n02085620_7.jpg'
            }}
          />
          <div className="absolute inset-0 bg-gradient-to-t from-black/60 to-transparent" />
          <div className="absolute bottom-4 left-5 text-white">
            <h1 className="text-3xl font-bold">{pet.name}</h1>
            <p className="text-white/70 text-sm mt-0.5">Pet ID: #{pet.id}</p>
          </div>
          <div className="absolute top-3 right-3">
            <StatusBadge status={pet.status} />
          </div>
        </div>

        <div className="p-6">
          <div className="grid grid-cols-2 sm:grid-cols-4 gap-3 mb-4">
            {[
              { label: 'Species', value: pet.species, icon: '🦴' },
              { label: 'Breed', value: pet.breed || 'Unknown', icon: '🐕' },
              { label: 'Age', value: pet.age != null ? `${pet.age} yr${pet.age !== 1 ? 's' : ''}` : 'Unknown', icon: '🎂' },
              { label: 'Shelter', value: `#${pet.shelterId}`, icon: '🏠' },
            ].map(({ label, value, icon }) => (
              <div key={label} className="bg-gray-50 rounded-xl p-3 text-center">
                <p className="text-lg mb-1">{icon}</p>
                <p className="text-xs text-gray-400">{label}</p>
                <p className="text-sm font-semibold text-gray-700">{value}</p>
              </div>
            ))}
          </div>

          {pet.description && <p className="text-sm text-gray-500 bg-gray-50 rounded-xl p-3 mb-4">{pet.description}</p>}

          <div className="flex gap-3 flex-wrap">
            {canManage && (
              <Link to={`/pets/${pet.id}/edit`} className="bg-yellow-500 text-white px-4 py-2 rounded-xl text-sm font-semibold hover:bg-yellow-600 transition">
                ✏️ Edit Pet
              </Link>
            )}
            {pet.status === 'AVAILABLE' && (
              <Link to="/adoptions/new" state={{ petId: pet.id, shelterId: pet.shelterId }}
                className="bg-indigo-600 text-white px-4 py-2 rounded-xl text-sm font-semibold hover:bg-indigo-700 transition">
                ❤️ Apply for Adoption
              </Link>
            )}
          </div>
        </div>
      </div>

      {/* Tabs */}
      <div className="flex gap-2 mb-4">
        {['info', 'health', 'vaccinations'].map(tab => (
          <button key={tab} onClick={() => setActiveTab(tab)}
            className={`px-4 py-2 rounded-xl text-sm font-semibold transition ${activeTab === tab ? 'bg-indigo-600 text-white' : 'bg-white text-gray-500 border border-gray-200 hover:bg-gray-50'}`}>
            {tab === 'info' ? '📋 Info' : tab === 'health' ? `🏥 Health (${healthRecords.length})` : `💉 Vaccines (${vaccinations.length})`}
          </button>
        ))}
      </div>

      {/* Health Records */}
      {activeTab === 'health' && (
        <div className="space-y-3">
          {healthRecords.length === 0 ? (
            <div className="text-center py-10 text-gray-400 bg-white rounded-2xl border border-gray-100">
              <p className="text-3xl mb-2">🏥</p><p>No health records</p>
            </div>
          ) : healthRecords.map(r => (
            <div key={r.id} className="bg-white border border-gray-100 rounded-2xl p-4 shadow-sm">
              <p className="font-semibold text-gray-800 mb-1">🩺 {r.diagnosis}</p>
              {r.treatment && <p className="text-sm text-gray-500">Treatment: {r.treatment}</p>}
              {r.veterinarian && <p className="text-sm text-gray-500">Vet: {r.veterinarian}</p>}
              {r.recordDate && <p className="text-xs text-gray-400 mt-1">{r.recordDate}</p>}
            </div>
          ))}
        </div>
      )}

      {/* Vaccinations */}
      {activeTab === 'vaccinations' && (
        <div className="space-y-3">
          {vaccinations.length === 0 ? (
            <div className="text-center py-10 text-gray-400 bg-white rounded-2xl border border-gray-100">
              <p className="text-3xl mb-2">💉</p><p>No vaccination records</p>
            </div>
          ) : vaccinations.map(v => (
            <div key={v.id} className="bg-white border border-gray-100 rounded-2xl p-4 shadow-sm">
              <p className="font-semibold text-gray-800 mb-1">💉 {v.vaccineName}</p>
              {v.vaccinationDate && <p className="text-sm text-gray-500">Date: {v.vaccinationDate}</p>}
              {v.nextDueDate && <p className="text-sm text-indigo-500 font-medium">Next Due: {v.nextDueDate}</p>}
              {v.administeredBy && <p className="text-xs text-gray-400 mt-1">By: {v.administeredBy}</p>}
            </div>
          ))}
        </div>
      )}
    </div>
  )
}
