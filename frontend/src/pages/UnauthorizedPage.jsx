import { Link } from 'react-router-dom'

export default function UnauthorizedPage() {
  return (
    <div className="min-h-screen bg-gradient-to-br from-red-50 to-orange-50 flex items-center justify-center p-4">
      <div className="text-center">
        <div className="text-8xl mb-4">🚫</div>
        <h1 className="text-6xl font-bold text-red-500 mb-2">403</h1>
        <p className="text-xl font-semibold text-gray-700 mb-2">Access Denied</p>
        <p className="text-gray-400 mb-8">You don't have permission to access this page. Contact an admin to upgrade your role.</p>
        <Link to="/dashboard" className="bg-indigo-600 text-white px-6 py-3 rounded-xl font-semibold hover:bg-indigo-700 transition">
          Go to Dashboard
        </Link>
      </div>
    </div>
  )
}
