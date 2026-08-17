import { useState } from 'react'
import { useNavigate, Link } from 'react-router-dom'
import { useAuth } from '../../context/AuthContext'

const FieldError = ({ msg }) => msg ? (
  <p className="text-red-500 text-xs mt-1 flex items-center gap-1">⚠️ {msg}</p>
) : null

const PasswordStrength = ({ password }) => {
  if (!password) return null
  const strength = password.length >= 10 && /[A-Z]/.test(password) && /[0-9]/.test(password) && /[^A-Za-z0-9]/.test(password) ? 'Strong'
    : password.length >= 8 && (/[A-Z]/.test(password) || /[0-9]/.test(password)) ? 'Medium' : 'Weak'
  const colors = { Weak: 'bg-red-400', Medium: 'bg-yellow-400', Strong: 'bg-green-500' }
  const widths = { Weak: 'w-1/3', Medium: 'w-2/3', Strong: 'w-full' }
  return (
    <div className="mt-1">
      <div className="h-1 bg-gray-200 rounded-full overflow-hidden">
        <div className={`h-full rounded-full transition-all ${colors[strength]} ${widths[strength]}`} />
      </div>
      <p className={`text-xs mt-0.5 ${strength === 'Strong' ? 'text-green-600' : strength === 'Medium' ? 'text-yellow-600' : 'text-red-500'}`}>
        Password strength: {strength}
      </p>
    </div>
  )
}

export default function RegisterPage() {
  const { register } = useAuth()
  const navigate = useNavigate()
  const [form, setForm] = useState({ username: '', email: '', password: '', confirmPassword: '' })
  const [errors, setErrors] = useState({})
  const [serverError, setServerError] = useState('')
  const [loading, setLoading] = useState(false)
  const [touched, setTouched] = useState({})

  const validate = (f = form) => {
    const errs = {}
    if (!f.username.trim()) errs.username = 'Username is required'
    else if (f.username.trim().length < 3) errs.username = 'Username must be at least 3 characters'
    else if (f.username.trim().length > 20) errs.username = 'Username must be at most 20 characters'
    else if (!/^[a-zA-Z0-9_]+$/.test(f.username)) errs.username = 'Only letters, numbers and underscores allowed'

    if (!f.email.trim()) errs.email = 'Email is required'
    else if (!/\S+@\S+\.\S+/.test(f.email)) errs.email = 'Enter a valid email address'

    if (!f.password) errs.password = 'Password is required'
    else if (f.password.length < 6) errs.password = 'Password must be at least 6 characters'

    if (!f.confirmPassword) errs.confirmPassword = 'Please confirm your password'
    else if (f.password !== f.confirmPassword) errs.confirmPassword = 'Passwords do not match'

    return errs
  }

  const validateField = (name, value, currentForm = form) => {
    let error = ''
    switch (name) {
      case 'username':
        if (!value.trim()) error = 'Username is required'
        else if (value.trim().length < 3) error = 'Username must be at least 3 characters'
        else if (value.trim().length > 20) error = 'Username must be at most 20 characters'
        else if (!/^[a-zA-Z0-9_]+$/.test(value)) error = 'Only letters, numbers and underscores allowed'
        break
      case 'email':
        if (!value.trim()) error = 'Email is required'
        else if (!/\S+@\S+\.\S+/.test(value)) error = 'Enter a valid email address'
        break
      case 'password':
        if (!value) error = 'Password is required'
        else if (value.length < 6) error = 'Password must be at least 6 characters'
        break
      case 'confirmPassword':
        if (!value) error = 'Please confirm your password'
        else if (value !== currentForm.password) error = 'Passwords do not match'
        break
      default: break
    }
    return error
  }

  const handleChange = (e) => {
    const updated = { ...form, [e.target.name]: e.target.value }
    setForm(updated)
    if (touched[e.target.name]) {
      setErrors(prev => ({ ...prev, [e.target.name]: validateField(e.target.name, e.target.value, updated) }))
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
    setTouched({ username: true, email: true, password: true, confirmPassword: true })
    const errs = validate()
    if (Object.keys(errs).length > 0) { setErrors(errs); return }
    setLoading(true)
    try {
      await register({ username: form.username, email: form.email, password: form.password })
      navigate('/dashboard')
    } catch (err) {
      setServerError(err.response?.data?.error || 'Registration failed. Please try again.')
    } finally { setLoading(false) }
  }

  const inputClass = (field) =>
    `w-full border rounded-xl px-4 py-2.5 text-sm focus:outline-none focus:ring-2 transition ${
      errors[field] && touched[field]
        ? 'border-red-400 bg-red-50 focus:ring-red-300'
        : touched[field] && !errors[field]
        ? 'border-green-400 bg-green-50 focus:ring-green-300'
        : 'border-gray-200 focus:ring-indigo-400 focus:border-transparent'
    }`

  return (
    <div className="min-h-screen bg-gradient-to-br from-indigo-50 via-white to-purple-50 flex items-center justify-center p-4">
      <div className="w-full max-w-md">
        <div className="text-center mb-8">
          <div className="text-6xl mb-3">🐾</div>
          <h1 className="text-3xl font-bold text-indigo-700">PetAdopt</h1>
          <p className="text-gray-400 mt-1">Join our community</p>
        </div>

        <div className="bg-white rounded-2xl shadow-lg border border-gray-100 p-8">
          <h2 className="text-xl font-bold text-gray-800 mb-1">Create account</h2>
          <p className="text-gray-400 text-sm mb-6">Start your adoption journey today</p>

          {serverError && (
            <div className="bg-red-50 border border-red-200 text-red-600 text-sm px-4 py-3 rounded-xl mb-4 flex items-center gap-2">
              ⚠️ {serverError}
            </div>
          )}

          <form onSubmit={handleSubmit} className="space-y-4" noValidate>
            <div>
              <label className="block text-sm font-medium text-gray-700 mb-1">Username <span className="text-red-500">*</span></label>
              <input name="username" value={form.username} onChange={handleChange} onBlur={handleBlur}
                className={inputClass('username')} placeholder="3-20 characters, letters/numbers/_" />
              <FieldError msg={touched.username && errors.username} />
              {touched.username && !errors.username && <p className="text-green-600 text-xs mt-1">✓ Username looks good</p>}
            </div>

            <div>
              <label className="block text-sm font-medium text-gray-700 mb-1">Email <span className="text-red-500">*</span></label>
              <input name="email" type="email" value={form.email} onChange={handleChange} onBlur={handleBlur}
                className={inputClass('email')} placeholder="Enter your email address" />
              <FieldError msg={touched.email && errors.email} />
              {touched.email && !errors.email && <p className="text-green-600 text-xs mt-1">✓ Valid email</p>}
            </div>

            <div>
              <label className="block text-sm font-medium text-gray-700 mb-1">Password <span className="text-red-500">*</span></label>
              <input name="password" type="password" value={form.password} onChange={handleChange} onBlur={handleBlur}
                className={inputClass('password')} placeholder="Min 6 characters" />
              <FieldError msg={touched.password && errors.password} />
              <PasswordStrength password={form.password} />
            </div>

            <div>
              <label className="block text-sm font-medium text-gray-700 mb-1">Confirm Password <span className="text-red-500">*</span></label>
              <input name="confirmPassword" type="password" value={form.confirmPassword} onChange={handleChange} onBlur={handleBlur}
                className={inputClass('confirmPassword')} placeholder="Re-enter your password" />
              <FieldError msg={touched.confirmPassword && errors.confirmPassword} />
              {touched.confirmPassword && !errors.confirmPassword && form.confirmPassword && (
                <p className="text-green-600 text-xs mt-1">✓ Passwords match</p>
              )}
            </div>

            <div className="bg-indigo-50 rounded-xl p-3 text-xs text-indigo-600 flex items-start gap-2">
              ℹ️ <span>New accounts are assigned the <strong>ADOPTER</strong> role by default. Contact an admin to change your role.</span>
            </div>

            <button type="submit" disabled={loading}
              className="w-full bg-indigo-600 text-white py-2.5 rounded-xl font-semibold hover:bg-indigo-700 transition disabled:opacity-50 flex items-center justify-center gap-2">
              {loading ? <><span className="animate-spin">⏳</span> Registering...</> : 'Create Account'}
            </button>
          </form>

          <p className="text-sm text-center text-gray-400 mt-6">
            Already have an account?{' '}
            <Link to="/login" className="text-indigo-600 font-semibold hover:underline">Sign In</Link>
          </p>
        </div>
      </div>
    </div>
  )
}
