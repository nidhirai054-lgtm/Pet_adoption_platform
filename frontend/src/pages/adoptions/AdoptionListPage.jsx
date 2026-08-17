import { useEffect, useState } from 'react'
import { getAllAdoptions, updateAdoptionStatus, deleteAdoption } from '../../api/adoptionApi'
import { useAuth } from '../../context/AuthContext'
import { Link } from 'react-router-dom'
import StatusBadge from '../../components/StatusBadge'

const STATUS_FILTERS = ['ALL', 'PENDING', 'APPROVED', 'REJECTED', 'COMPLETED']

export default function AdoptionListPage() {
  const { user } = useAuth()
  const [adoptions, setAdoptions] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [statusFilter, setStatusFilter] = useState('ALL')

  useEffect(() => {
    getAllAdoptions()
      .then(res => setAdoptions(res.data || []))
      .catch(() => setError('Failed to load adoptions.'))
      .finally(() => setLoading(false))
  }, [])

  const handleStatusChange = async (id, status) => {
    try {
      const res = await updateAdoptionStatus(id, status)
      setAdoptions(prev => prev.map(a => a.id === id ? res.data : a))
    } catch { alert('Failed to update status.') }
  }

  const handleDelete = async id => {
    if (!window.confirm('Delete this adoption request?')) return
    try { await deleteAdoption(id); setAdoptions(prev => prev.filter(a => a.id !== id)) }
    catch { alert('Failed to delete.') }
  }

  const canManage = user?.role === 'ADMIN' || user?.role === 'SHELTER_STAFF'
  const filtered = statusFilter === 'ALL' ? adoptions : adoptions.filter(a => a.status === statusFilter)

  return (
    <div className="p-6 max-w-5xl mx-auto">
      <div className="flex items-center justify-between mb-6">
        <div>
          <h1 className="text-2xl font-bold text-gray-800">📋 Adoptions</h1>
          <p className="text-sm text-gray-400 mt-1">{filtered.length} request{filtered.length !== 1 ? 's' : ''}</p>
        </div>
        <Link to="/adoptions/new" className="bg-indigo-600 text-white px-4 py-2 rounded-xl text-sm font-semibold hover:bg-indigo-700 transition shadow-sm">
          + New Request
        </Link>
      </div>

      {/* Status Filter Tabs */}
      <div className="flex gap-2 mb-6 flex-wrap">
        {STATUS_FILTERS.map(s => (
          <button key={s} onClick={() => setStatusFilter(s)}
            className={`px-3 py-1.5 rounded-xl text-xs font-semibold transition ${statusFilter === s ? 'bg-indigo-600 text-white' : 'bg-white text-gray-500 border border-gray-200 hover:bg-gray-50'}`}>
            {s} {s !== 'ALL' && <span className="ml-1 opacity-70">({adoptions.filter(a => a.status === s).length})</span>}
          </button>
        ))}
      </div>

      {loading && (
        <div className="space-y-3">
          {[1,2,3].map(i => <div key={i} className="h-24 bg-gray-100 rounded-2xl animate-pulse" />)}
        </div>
      )}
      {error && <div className="bg-red-50 text-red-600 text-sm px-4 py-3 rounded-xl">{error}</div>}
      {!loading && filtered.length === 0 && (
        <div className="text-center py-16 text-gray-400 bg-white rounded-2xl border border-gray-100">
          <p className="text-5xl mb-3">📋</p>
          <p className="font-medium">No adoption requests found</p>
        </div>
      )}

      <div className="space-y-3">
        {filtered.map(a => (
          <div key={a.id} className="bg-white border border-gray-100 rounded-2xl p-4 shadow-sm hover:shadow-md transition">
            <div className="flex flex-col sm:flex-row sm:items-center sm:justify-between gap-3">
              <div className="flex items-start gap-3">
                <div className="w-10 h-10 bg-indigo-100 rounded-xl flex items-center justify-center text-lg font-bold text-indigo-600 shrink-0">
                  #{a.id}
                </div>
                <div>
                  <div className="flex items-center gap-2 mb-1">
                    <p className="font-semibold text-gray-800">{a.adopterName}</p>
                    <StatusBadge status={a.status} />
                  </div>
                  <p className="text-sm text-gray-500">🐾 Pet #{a.petId} · 🏠 Shelter #{a.shelterId}</p>
                  <p className="text-xs text-gray-400">{a.adopterEmail}</p>
                </div>
              </div>
              <div className="flex items-center gap-2 flex-wrap ml-13">
                <Link to={`/adoptions/${a.id}`} className="bg-indigo-50 text-indigo-600 text-xs font-semibold px-3 py-1.5 rounded-lg hover:bg-indigo-100 transition">View</Link>
                {canManage && a.status === 'PENDING' && (
                  <>
                    <button onClick={() => handleStatusChange(a.id, 'APPROVED')} className="bg-green-50 text-green-600 text-xs font-semibold px-3 py-1.5 rounded-lg hover:bg-green-100 transition">✓ Approve</button>
                    <button onClick={() => handleStatusChange(a.id, 'REJECTED')} className="bg-red-50 text-red-500 text-xs font-semibold px-3 py-1.5 rounded-lg hover:bg-red-100 transition">✗ Reject</button>
                  </>
                )}
                {canManage && a.status === 'APPROVED' && (
                  <button onClick={() => handleStatusChange(a.id, 'COMPLETED')} className="bg-blue-50 text-blue-600 text-xs font-semibold px-3 py-1.5 rounded-lg hover:bg-blue-100 transition">✓ Complete</button>
                )}
                {user?.role === 'ADMIN' && (
                  <button onClick={() => handleDelete(a.id)} className="bg-red-50 text-red-400 text-xs font-semibold px-3 py-1.5 rounded-lg hover:bg-red-100 transition">Delete</button>
                )}
              </div>
            </div>
          </div>
        ))}
      </div>
    </div>
  )
}
