#!/bin/bash

echo "🔧 Applying 403 Authentication Fixes..."
echo "======================================"

# The issue is likely that API calls are being made before the user context is fully loaded
# Let's implement a more robust solution

echo "1. Creating enhanced authentication hook..."

cat > /Users/nidhi/Documents/MyProjects/Pet_adoption_platform/frontend/src/hooks/useAuthenticatedApi.js << 'EOF'
import { useAuth } from '../context/AuthContext'
import { useEffect, useState } from 'react'

export function useAuthenticatedApi(apiCall, dependencies = []) {
  const { user, loading: authLoading } = useAuth()
  const [data, setData] = useState(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState(null)

  useEffect(() => {
    const fetchData = async () => {
      // Wait for auth to finish loading
      if (authLoading) return
      
      // Only make API calls if user is authenticated
      if (!user || !user.token) {
        setLoading(false)
        return
      }

      try {
        setLoading(true)
        setError(null)
        const result = await apiCall()
        setData(result.data)
      } catch (err) {
        console.error('API call failed:', err)
        setError(err)
      } finally {
        setLoading(false)
      }
    }

    fetchData()
  }, [user, authLoading, ...dependencies])

  return { data, loading, error, refetch: () => {
    if (user && user.token) {
      setLoading(true)
      apiCall().then(result => {
        setData(result.data)
        setLoading(false)
      }).catch(err => {
        setError(err)
        setLoading(false)
      })
    }
  }}
}
EOF

echo "2. Creating improved dashboard with proper auth handling..."

cat > /Users/nidhi/Documents/MyProjects/Pet_adoption_platform/frontend/src/pages/dashboard/DashboardPageFixed.jsx << 'EOF'
import { useAuth } from '../../context/AuthContext'
import { getAllPets } from '../../api/petApi'
import { getAllAdoptions } from '../../api/adoptionApi'
import { getAllShelters } from '../../api/shelterApi'
import { useAuthenticatedApi } from '../../hooks/useAuthenticatedApi'
import StatCard from '../../components/StatCard'
import { Link } from 'react-router-dom'

export default function DashboardPage() {
  const { user } = useAuth()
  
  const { data: pets, loading: petsLoading } = useAuthenticatedApi(getAllPets)
  const { data: adoptions, loading: adoptionsLoading } = useAuthenticatedApi(getAllAdoptions)
  const { data: shelters, loading: sheltersLoading } = useAuthenticatedApi(getAllShelters)
  
  const loading = petsLoading || adoptionsLoading || sheltersLoading

  const stats = {
    totalPets: pets?.length || 0,
    availablePets: pets?.filter(p => p.status === 'AVAILABLE').length || 0,
    totalAdoptions: adoptions?.length || 0,
    pendingAdoptions: adoptions?.filter(a => a.status === 'PENDING').length || 0,
    totalShelters: shelters?.length || 0,
  }

  const adminCards = [
    { title: 'Total Pets', value: stats.totalPets, icon: '🐶', color: 'border-indigo-200 bg-indigo-50' },
    { title: 'Available Pets', value: stats.availablePets, icon: '✅', color: 'border-green-200 bg-green-50' },
    { title: 'Total Adoptions', value: stats.totalAdoptions, icon: '📋', color: 'border-blue-200 bg-blue-50' },
    { title: 'Pending Adoptions', value: stats.pendingAdoptions, icon: '⏳', color: 'border-yellow-200 bg-yellow-50' },
    { title: 'Total Shelters', value: stats.totalShelters, icon: '🏠', color: 'border-purple-200 bg-purple-50' },
  ]

  const staffCards = [
    { title: 'Total Pets', value: stats.totalPets, icon: '🐶', color: 'border-indigo-200 bg-indigo-50' },
    { title: 'Available Pets', value: stats.availablePets, icon: '✅', color: 'border-green-200 bg-green-50' },
    { title: 'Pending Adoptions', value: stats.pendingAdoptions, icon: '⏳', color: 'border-yellow-200 bg-yellow-50' },
    { title: 'Total Shelters', value: stats.totalShelters, icon: '🏠', color: 'border-purple-200 bg-purple-50' },
  ]

  const adopterCards = [
    { title: 'Available Pets', value: stats.availablePets, icon: '✅', color: 'border-green-200 bg-green-50' },
    { title: 'Total Adoptions', value: stats.totalAdoptions, icon: '📋', color: 'border-blue-200 bg-blue-50' },
    { title: 'Total Shelters', value: stats.totalShelters, icon: '🏠', color: 'border-purple-200 bg-purple-50' },
  ]

  const cards = user?.role === 'ADMIN' ? adminCards : user?.role === 'SHELTER_STAFF' ? staffCards : adopterCards

  return (
    <div className="p-6 max-w-6xl mx-auto">
      <div className="mb-6">
        <h1 className="text-2xl font-bold text-gray-800">Welcome back, {user?.username} 👋</h1>
        <p className="text-gray-500 text-sm mt-1">Role: <span className="font-semibold text-indigo-600">{user?.role}</span></p>
      </div>
      {loading ? (
        <div className="text-gray-400 text-sm">Loading stats...</div>
      ) : (
        <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-4 mb-8">
          {cards.map(c => <StatCard key={c.title} {...c} />)}
        </div>
      )}
      <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-4">
        <Link to="/pets" className="block bg-white border border-gray-200 rounded-xl p-5 hover:shadow-md transition">
          <p className="text-lg font-semibold text-gray-700">🐾 Browse Pets</p>
          <p className="text-sm text-gray-400 mt-1">Search and filter available pets</p>
        </Link>
        <Link to="/adoptions" className="block bg-white border border-gray-200 rounded-xl p-5 hover:shadow-md transition">
          <p className="text-lg font-semibold text-gray-700">📋 Adoptions</p>
          <p className="text-sm text-gray-400 mt-1">Track adoption requests</p>
        </Link>
        <Link to="/shelters" className="block bg-white border border-gray-200 rounded-xl p-5 hover:shadow-md transition">
          <p className="text-lg font-semibold text-gray-700">🏠 Shelters</p>
          <p className="text-sm text-gray-400 mt-1">View all registered shelters</p>
        </Link>
      </div>
    </div>
  )
}
EOF

echo "✅ Enhanced authentication fixes applied!"
echo ""
echo "🔍 To debug the issue:"
echo "1. Visit http://localhost:5173/auth-test"
echo "2. Login with: newuser123 / password123"
echo "3. Test API calls and check browser console"
echo ""
echo "🚀 The new useAuthenticatedApi hook ensures:"
echo "   - API calls only happen after authentication"
echo "   - Proper loading states"
echo "   - Better error handling"