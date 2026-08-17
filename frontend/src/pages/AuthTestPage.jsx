import { useState } from 'react'
import { useAuth } from '../context/AuthContext'
import { getAllPets } from '../api/petApi'

export default function AuthTestPage() {
  const { user, login, logout } = useAuth()
  const [testResult, setTestResult] = useState('')
  const [credentials, setCredentials] = useState({ username: '', password: '' })

  const handleLogin = async (e) => {
    e.preventDefault()
    try {
      await login(credentials)
      setTestResult('Login successful!')
    } catch (error) {
      setTestResult(`Login failed: ${error.message}`)
    }
  }

  const testApiCall = async () => {
    try {
      const response = await getAllPets()
      setTestResult(`API call successful! Got ${response.data.length} pets`)
    } catch (error) {
      setTestResult(`API call failed: ${error.response?.status} ${error.response?.data?.message || error.message}`)
    }
  }

  const checkLocalStorage = () => {
    const token = localStorage.getItem('token')
    const username = localStorage.getItem('username')
    const role = localStorage.getItem('role')
    setTestResult(`LocalStorage - Token: ${token ? 'Present' : 'Missing'}, Username: ${username}, Role: ${role}`)
  }

  return (
    <div className="p-6 max-w-2xl mx-auto">
      <h1 className="text-2xl font-bold mb-6">🔐 Authentication Test Page</h1>
      
      <div className="bg-white border rounded-lg p-4 mb-4">
        <h2 className="font-semibold mb-2">Current User State:</h2>
        <pre className="text-sm bg-gray-100 p-2 rounded">
          {JSON.stringify(user, null, 2)}
        </pre>
      </div>

      {!user ? (
        <form onSubmit={handleLogin} className="bg-white border rounded-lg p-4 mb-4">
          <h2 className="font-semibold mb-2">Login Test:</h2>
          <input
            type="text"
            placeholder="Username"
            value={credentials.username}
            onChange={(e) => setCredentials({...credentials, username: e.target.value})}
            className="border rounded px-3 py-2 mr-2"
          />
          <input
            type="password"
            placeholder="Password"
            value={credentials.password}
            onChange={(e) => setCredentials({...credentials, password: e.target.value})}
            className="border rounded px-3 py-2 mr-2"
          />
          <button type="submit" className="bg-blue-500 text-white px-4 py-2 rounded">
            Login
          </button>
        </form>
      ) : (
        <div className="bg-white border rounded-lg p-4 mb-4">
          <h2 className="font-semibold mb-2">Logged in as: {user.username}</h2>
          <button onClick={logout} className="bg-red-500 text-white px-4 py-2 rounded mr-2">
            Logout
          </button>
          <button onClick={testApiCall} className="bg-green-500 text-white px-4 py-2 rounded mr-2">
            Test API Call
          </button>
          <button onClick={checkLocalStorage} className="bg-gray-500 text-white px-4 py-2 rounded">
            Check LocalStorage
          </button>
        </div>
      )}

      {testResult && (
        <div className="bg-yellow-50 border border-yellow-200 rounded-lg p-4">
          <h3 className="font-semibold mb-2">Test Result:</h3>
          <p className="text-sm">{testResult}</p>
        </div>
      )}
    </div>
  )
}