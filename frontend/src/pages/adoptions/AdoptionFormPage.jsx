import { useState } from 'react'
import { useNavigate, useLocation } from 'react-router-dom'
import { createAdoption } from '../../api/adoptionApi'

const FieldError = ({ msg }) => msg ? (
  <p className="text-red-500 text-xs mt-1 flex items-center gap-1">⚠️ {msg}</p>
) : null

export default function AdoptionFormPage() {
  const navigate = useNavigate()
  const location = useLocation()
  const prefill = location.state || {}
  const [form, setForm] = useState({
    petId: prefill.petId || '',
    shelterId: prefill.shelterId || '',
    adopterName: '',
    adopterEmail: '',
    adopterPhone: '',
    notes: ''
  })
  const [errors, setErrors] = useState({})
  const [serverError, setServerError] = useState('')
  const [loading, setLoading] = useState(false)
  const [touched, setTouched] = useState({})

  const validate = (f = form) => {
    const errs = {}
    if (!f.petId) errs.petId = 'Pet ID is required'
    else if (isNaN(f.petId) || Number(f.petId) <= 0) errs.petId = 'Pet ID must be a positive number'

    if (!f.shelterId) errs.shelterId = 'Shelter ID is required'
    else if (isNaN(f.shelterId) || Number(f.shelterId) <= 0) errs.shelterId = 'Shelter ID must be a positive number'

    if (!f.adopterName.trim()) errs.adopterName = 'Full name is required'
    else if (f.adopterName.trim().length < 2) errs.adopterName = 'Name must be at least 2 characters'
    else if (!/^[a-zA-Z\s]+$/.test(f.adopterName.trim())) errs.adopterName = 'Name can only contain letters and spaces'

    if (!f.adopterEmail.trim()) errs.adopterEmail = 'Email is required'
    else if (!/\S+@\S+\.\S+/.test(f.adopterEmail)) errs.adopterEmail = 'Enter a valid email address'

    if (!f.adopterPhone.trim()) errs.adopterPhone = 'Phone number is required'
    else if (!/^[0-9]{10}$/.test(f.adopterPhone.replace(/\s/g, ''))) errs.adopterPhone = 'Enter a valid 10-digit phone number'

    if (f.notes && f.notes.length > 500) errs.notes = 'Notes cannot exceed 500 characters'

    return errs
  }

  const validateField = (name, value) => {
    let error = ''
    switch (name) {
      case 'petId':
        if (!value) error = 'Pet ID is required'
        else if (isNaN(value) || Number(value) <= 0) error = 'Pet ID must be a positive number'
        break
      case 'shelterId':
        if (!value) error = 'Shelter ID is required'
        else if (isNaN(value) || Number(value) <= 0) error = 'Shelter ID must be a positive number'
        break
      case 'adopterName':
        if (!value.trim()) error = 'Full name is required'
        else if (value.trim().length < 2) error = 'Name must be at least 2 characters'
        else if (!/^[a-zA-Z\s]+$/.test(value.trim())) error = 'Name can only contain letters and spaces'
        break
      case 'adopterEmail':
        if (!value.trim()) error = 'Email is required'
        else if (!/\S+@\S+\.\S+/.test(value)) error = 'Enter a valid email address'
        break
      case 'adopterPhone':
        if (!value.trim()) error = 'Phone number is required'
        else if (!/^[0-9]{10}$/.test(value.replace(/\s/g, ''))) error = 'Enter a valid 10-digit phone number'
        break
      case 'notes':
        if (value && value.length > 500) error = 'Notes cannot exceed 500 characters'
        break
      default: break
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
    const allTouched = Object.keys(form).reduce((acc, k) => ({ ...acc, [k]: true }), {})
    setTouched(allTouched)
    const errs = validate()
    if (Object.keys(errs).length > 0) { setErrors(errs); return }
    setLoading(true)
    try {
      await createAdoption({ ...form, petId: Number(form.petId), shelterId: Number(form.shelterId) })
      navigate('/adoptions')
    } catch (err) {
      setServerError(err.response?.data?.error || 'Failed to submit adoption request.')
    } finally { setLoading(false) }
  }

  const inputClass = (field) =>
    `w-full border rounded-xl px-4 py-2.5 text-sm focus:outline-none focus:ring-2 transition ${
      errors[field] && touched[field]
        ? 'border-red-400 bg-red-50 focus:ring-red-300'
        : touched[field] && !errors[field]
        ? 'border-green-400 focus:ring-green-300'
        : 'border-gray-200 focus:ring-indigo-400'
    }`

  return (
    <div className="p-6 max-w-xl mx-auto">
      <button onClick={() => navigate(-1)} className="flex items-center gap-1 text-indigo-600 text-sm mb-4 hover:underline">
        ← Back
      </button>
      <div className="bg-white border border-gray-100 rounded-2xl p-6 shadow-sm">
        <div className="mb-6">
          <h1 className="text-xl font-bold text-gray-800">❤️ Submit Adoption Request</h1>
          <p className="text-sm text-gray-400 mt-1">Fill in your details to adopt a pet</p>
        </div>

        {serverError && (
          <div className="bg-red-50 border border-red-200 text-red-600 text-sm px-4 py-3 rounded-xl mb-4 flex items-center gap-2">
            ⚠️ {serverError}
          </div>
        )}

        <form onSubmit={handleSubmit} className="space-y-4" noValidate>
          {/* Pet & Shelter IDs */}
          <div className="grid grid-cols-2 gap-3">
            <div>
              <label className="block text-sm font-medium text-gray-700 mb-1">Pet ID <span className="text-red-500">*</span></label>
              <input name="petId" type="number" value={form.petId} onChange={handleChange} onBlur={handleBlur}
                className={inputClass('petId')} placeholder="e.g. 1"
                readOnly={!!prefill.petId} />
              <FieldError msg={touched.petId && errors.petId} />
            </div>
            <div>
              <label className="block text-sm font-medium text-gray-700 mb-1">Shelter ID <span className="text-red-500">*</span></label>
              <input name="shelterId" type="number" value={form.shelterId} onChange={handleChange} onBlur={handleBlur}
                className={inputClass('shelterId')} placeholder="e.g. 1"
                readOnly={!!prefill.shelterId} />
              <FieldError msg={touched.shelterId && errors.shelterId} />
            </div>
          </div>

          <div className="border-t border-gray-100 pt-4">
            <p className="text-xs font-semibold text-gray-400 uppercase tracking-wide mb-3">Your Details</p>
          </div>

          <div>
            <label className="block text-sm font-medium text-gray-700 mb-1">Full Name <span className="text-red-500">*</span></label>
            <input name="adopterName" value={form.adopterName} onChange={handleChange} onBlur={handleBlur}
              className={inputClass('adopterName')} placeholder="Enter your full name" />
            <FieldError msg={touched.adopterName && errors.adopterName} />
          </div>

          <div>
            <label className="block text-sm font-medium text-gray-700 mb-1">Email Address <span className="text-red-500">*</span></label>
            <input name="adopterEmail" type="email" value={form.adopterEmail} onChange={handleChange} onBlur={handleBlur}
              className={inputClass('adopterEmail')} placeholder="your@email.com" />
            <FieldError msg={touched.adopterEmail && errors.adopterEmail} />
          </div>

          <div>
            <label className="block text-sm font-medium text-gray-700 mb-1">Phone Number <span className="text-red-500">*</span></label>
            <input name="adopterPhone" value={form.adopterPhone} onChange={handleChange} onBlur={handleBlur}
              className={inputClass('adopterPhone')} placeholder="10-digit phone number" maxLength={10} />
            <FieldError msg={touched.adopterPhone && errors.adopterPhone} />
          </div>

          <div>
            <label className="block text-sm font-medium text-gray-700 mb-1">
              Notes <span className="text-gray-400 text-xs">(optional)</span>
            </label>
            <textarea name="notes" value={form.notes} onChange={handleChange} onBlur={handleBlur} rows={3}
              className={`w-full border rounded-xl px-4 py-2.5 text-sm focus:outline-none focus:ring-2 resize-none transition ${
                errors.notes && touched.notes ? 'border-red-400 bg-red-50 focus:ring-red-300' : 'border-gray-200 focus:ring-indigo-400'
              }`}
              placeholder="Any additional information about yourself or why you want to adopt..." />
            <div className="flex justify-between mt-1">
              <FieldError msg={touched.notes && errors.notes} />
              <p className={`text-xs ml-auto ${form.notes.length > 450 ? 'text-red-500' : 'text-gray-400'}`}>
                {form.notes.length}/500
              </p>
            </div>
          </div>

          <button type="submit" disabled={loading}
            className="w-full bg-indigo-600 text-white py-2.5 rounded-xl font-semibold hover:bg-indigo-700 transition disabled:opacity-50 flex items-center justify-center gap-2">
            {loading ? <><span className="animate-spin">⏳</span> Submitting...</> : '❤️ Submit Adoption Request'}
          </button>
        </form>
      </div>
    </div>
  )
}
