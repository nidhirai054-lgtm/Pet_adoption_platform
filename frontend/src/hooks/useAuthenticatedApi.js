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
