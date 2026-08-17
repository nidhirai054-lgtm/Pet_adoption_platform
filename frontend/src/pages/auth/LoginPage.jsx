import { useState } from 'react'
import { useNavigate, Link } from 'react-router-dom'
import { useAuth } from '../../context/AuthContext'

const FieldError = ({ msg }) => msg ? (
  <p className="text-red-500 text-xs mt-1 flex items-center gap-1">⚠️ {msg}</p>
) : null

export default function LoginPage() {
  const { login } = useAuth()
  const navigate = useNavigate()
  const [form, setForm] = useState({ username: '', password: '' })
  const [errors, setErrors] = useState({})
  const [serverError, setServerError] = useState('')
  const [loading, setLoading] = useState(false)
  const [touched, setTouched] = useState({})

  const validate = (f = form) => {
    const errs = {}
    if (!f.username.trim()) errs.username = 'Username is required'
    else if (f.username.trim().length < 3) errs.username = 'Username must be at least 3 characters'
    if (!f.password.trim()) errs.password = 'Password is required'
    else if (f.password.length < 6) errs.password = 'Password must be at least 6 characters'
    return errs
  }

  const validateField = (name, value) => {
    let error = ''
    if (name === 'username') {
      if (!value.trim()) error = 'Username is required'
      else if (value.trim().length < 3) error = 'Username must be at least 3 characters'
    }
    if (name === 'password') {
      if (!value.trim()) error = 'Password is required'
      else if (value.length < 6) error = 'Password must be at least 6 characters'
    }
    return error
  }

  const handleChange = (e) => {
    const updated = { ...form, [e.target.name]: e.target.value }
    setForm(updated)
    if (touched[e.target.name]) {
      setErrors(prev => ({ ...prev, [e.target.name]: validateField(e.target.name, e.target.value) }))
    }
  }

  const handleBlur = (e) => {
    const { name, value } = e.target
    setTouched(t => ({ ...t, [name]: true }))
    setErrors(prev => ({ ...prev, [name]: validateField(name, value) }))
  }

  const handleSubmit = async e => {
    e.preventDefault()
    setServerError('')
    setTouched({ username: true, password: true })
    const errs = validate()
    if (Object.keys(errs).length > 0) { setErrors(errs); return }
    setLoading(true)
    try { await login(form); navigate('/dashboard') }
    catch { setServerError('Invalid username or password. Please try again.') }
    finally { setLoading(false) }
  }

  const inputClass = (field) =>
    `w-full border rounded-xl px-4 py-2.5 text-sm focus:outline-none focus:ring-2 transition ${
      errors[field] && touched[field]
        ? 'border-red-400 bg-red-50 focus:ring-red-300'
        : 'border-gray-200 focus:ring-indigo-400 focus:border-transparent'
    }`

  return (
    <div className="min-h-screen bg-gradient-to-br from-indigo-50 via-white to-purple-50 flex items-center justify-center p-4">
      <div className="w-full max-w-md">
        <div className="text-center mb-8">
          <div className="text-6xl mb-3">🐾</div>
          <h1 className="text-3xl font-bold text-indigo-700">PetAdopt</h1>
          <p className="text-gray-400 mt-1">Find your perfect companion</p>
        </div>

        <div className="bg-white rounded-2xl shadow-lg border border-gray-100 p-8">
          <h2 className="text-xl font-bold text-gray-800 mb-1">Welcome back!</h2>
          <p className="text-gray-400 text-sm mb-6">Sign in to your account</p>

          {serverError && (
            <div className="bg-red-50 border border-red-200 text-red-600 text-sm px-4 py-3 rounded-xl mb-4 flex items-center gap-2">
              ⚠️ {serverError}
            </div>
          )}

          <form onSubmit={handleSubmit} className="space-y-4" noValidate>
            <div>
              <label className="block text-sm font-medium text-gray-700 mb-1">Username <span className="text-red-500">*</span></label>
              <input name="username" value={form.username} onChange={handleChange} onBlur={handleBlur}
                className={inputClass('username')} placeholder="Enter your username" />
              <FieldError msg={touched.username && errors.username} />
            </div>
            <div>
              <label className="block text-sm font-medium text-gray-700 mb-1">Password <span className="text-red-500">*</span></label>
              <input name="password" type="password" value={form.password} onChange={handleChange} onBlur={handleBlur}
                className={inputClass('password')} placeholder="Enter your password" />
              <FieldError msg={touched.password && errors.password} />
            </div>
            <button type="submit" disabled={loading}
              className="w-full bg-indigo-600 text-white py-2.5 rounded-xl font-semibold hover:bg-indigo-700 transition disabled:opacity-50 flex items-center justify-center gap-2">
              {loading ? <><span className="animate-spin">⏳</span> Signing in...</> : 'Sign In'}
            </button>
          </form>

          <p className="text-sm text-center text-gray-400 mt-6">
            Don't have an account?{' '}
            <Link to="/register" className="text-indigo-600 font-semibold hover:underline">Register</Link>
          </p>
        </div>
      </div>
    </div>
  )
}
