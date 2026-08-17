import { Link } from 'react-router-dom'

export default function NotFoundPage() {
  return (
    <div className="min-h-screen bg-gradient-to-br from-indigo-50 to-purple-50 flex items-center justify-center p-4">
      <div className="text-center">
        <div className="text-8xl mb-4">🐾</div>
        <h1 className="text-6xl font-bold text-indigo-700 mb-2">404</h1>
        <p className="text-xl font-semibold text-gray-700 mb-2">Page Not Found</p>
        <p className="text-gray-400 mb-8">Looks like this pet ran away! The page you're looking for doesn't exist.</p>
        <Link to="/dashboard" className="bg-indigo-600 text-white px-6 py-3 rounded-xl font-semibold hover:bg-indigo-700 transition">
          Go Home
        </Link>
      </div>
    </div>
  )
}
