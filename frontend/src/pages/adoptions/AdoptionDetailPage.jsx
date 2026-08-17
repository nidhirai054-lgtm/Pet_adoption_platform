import { useEffect, useState } from 'react'
import { useParams, useNavigate } from 'react-router-dom'
import { getAdoptionById, updateAdoptionStatus } from '../../api/adoptionApi'
import { useAuth } from '../../context/AuthContext'
import StatusBadge from '../../components/StatusBadge'
import AdoptionStepper from '../../components/AdoptionStepper'

export default function AdoptionDetailPage() {
  const { id } = useParams()
  const { user } = useAuth()
  const navigate = useNavigate()
  const [adoption, setAdoption] = useState(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  useEffect(() => {
    getAdoptionById(id)
      .then(res => setAdoption(res.data))
      .catch(() => setError('Failed to load adoption.'))
      .finally(() => setLoading(false))
  }, [id])

  const handleStatus = async status => {
    try { const res = await updateAdoptionStatus(id, status); setAdoption(res.data) }
    catch { alert('Failed to update status.') }
  }

  if (loading) return (
    <div className="p-6 max-w-2xl mx-auto">
      <div className="h-64 bg-gray-100 rounded-2xl animate-pulse" />
    </div>
  )
  if (error) return <div className="p-6 text-red-500 text-center">{error}</div>
  if (!adoption) return null

  const canManage = user?.role === 'ADMIN' || user?.role === 'SHELTER_STAFF'

  return (
    <div className="p-6 max-w-2xl mx-auto">
      <button onClick={() => navigate(-1)} className="flex items-center gap-1 text-indigo-600 text-sm mb-4 hover:underline">
        ← Back to Adoptions
      </button>

      <div className="bg-white border border-gray-100 rounded-2xl shadow-sm overflow-hidden">
        {/* Header */}
        <div className="bg-gradient-to-r from-indigo-600 to-purple-600 p-6 text-white">
          <div className="flex items-center justify-between">
            <div>
              <p className="text-indigo-200 text-sm">Adoption Request</p>
              <h1 className="text-2xl font-bold">#{adoption.id}</h1>
            </div>
            <StatusBadge status={adoption.status} />
          </div>
        </div>

        <div className="p-6">
          {/* Stepper */}
          <AdoptionStepper status={adoption.status} />

          {/* Details Grid */}
          <div className="grid grid-cols-2 gap-4 mt-4">
            {[
              { label: 'Pet', value: `#${adoption.petId}`, icon: '🐾' },
              { label: 'Shelter', value: `#${adoption.shelterId}`, icon: '🏠' },
              { label: 'Adopter', value: adoption.adopterName, icon: '👤' },
              { label: 'Email', value: adoption.adopterEmail, icon: '✉️' },
              { label: 'Phone', value: adoption.adopterPhone, icon: '📞' },
              { label: 'Requested', value: adoption.requestDate ? new Date(adoption.requestDate).toLocaleDateString() : '—', icon: '📅' },
              adoption.approvedDate && { label: 'Approved', value: new Date(adoption.approvedDate).toLocaleDateString(), icon: '✅' },
            ].filter(Boolean).map(({ label, value, icon }) => (
              <div key={label} className="bg-gray-50 rounded-xl p-3">
                <p className="text-xs text-gray-400 mb-1">{icon} {label}</p>
                <p className="text-sm font-semibold text-gray-700 truncate">{value}</p>
              </div>
            ))}
          </div>

          {adoption.notes && (
            <div className="mt-4 bg-indigo-50 rounded-xl p-4">
              <p className="text-xs text-indigo-400 mb-1">📝 Notes</p>
              <p className="text-sm text-indigo-700">{adoption.notes}</p>
            </div>
          )}

          {/* Action Buttons */}
          {canManage && (
            <div className="flex gap-3 mt-6 flex-wrap">
              {adoption.status === 'PENDING' && (
                <>
                  <button onClick={() => handleStatus('APPROVED')}
                    className="flex-1 bg-green-500 text-white px-4 py-2.5 rounded-xl text-sm font-semibold hover:bg-green-600 transition">
                    ✓ Approve
                  </button>
                  <button onClick={() => handleStatus('REJECTED')}
                    className="flex-1 bg-red-500 text-white px-4 py-2.5 rounded-xl text-sm font-semibold hover:bg-red-600 transition">
                    ✗ Reject
                  </button>
                </>
              )}
              {adoption.status === 'APPROVED' && (
                <button onClick={() => handleStatus('COMPLETED')}
                  className="flex-1 bg-blue-500 text-white px-4 py-2.5 rounded-xl text-sm font-semibold hover:bg-blue-600 transition">
                  ✓ Mark Completed
                </button>
              )}
            </div>
          )}
        </div>
      </div>
    </div>
  )
}
