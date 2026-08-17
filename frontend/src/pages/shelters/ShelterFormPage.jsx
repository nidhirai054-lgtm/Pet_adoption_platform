import { useState, useEffect } from 'react'
import { useNavigate, useParams } from 'react-router-dom'
import { createShelter, getShelterById, updateShelter } from '../../api/shelterApi'

const FieldError = ({ msg }) => msg ? (
  <p className="text-red-500 text-xs mt-1 flex items-center gap-1">⚠️ {msg}</p>
) : null

export default function ShelterFormPage() {
  const { id } = useParams()
  const navigate = useNavigate()
  const isEdit = Boolean(id)
  const [form, setForm] = useState({ name: '', address: '', city: '', phone: '', email: '', description: '' })
  const [errors, setErrors] = useState({})
  const [serverError, setServerError] = useState('')
  const [loading, setLoading] = useState(false)
  const [touched, setTouched] = useState({})

  useEffect(() => {
    if (isEdit) {
      getShelterById(id).then(res => {
        const s = res.data
        setForm({ name: s.name, address: s.address, city: s.city, phone: s.phone, email: s.email, description: s.description || '' })
      }).catch(() => setServerError('Failed to load shelter.'))
    }
  }, [id, isEdit])

  const validate = (f = form) => {
    const errs = {}
    if (!f.name.trim()) errs.name = 'Shelter name is required'
    else if (f.name.trim().length < 3) errs.name = 'Name must be at least 3 characters'
    else if (f.name.trim().length > 100) errs.name = 'Name cannot exceed 100 characters'

    if (!f.address.trim()) errs.address = 'Address is required'
    else if (f.address.trim().length < 5) errs.address = 'Enter a complete address'

    if (!f.city.trim()) errs.city = 'City is required'
    else if (!/^[a-zA-Z\s]+$/.test(f.city.trim())) errs.city = 'City can only contain letters'

    if (!f.phone.trim()) errs.phone = 'Phone number is required'
    else if (!/^[0-9]{10}$/.test(f.phone.replace(/\s/g, ''))) errs.phone = 'Enter a valid 10-digit phone number'

    if (!f.email.trim()) errs.email = 'Email is required'
    else if (!/\S+@\S+\.\S+/.test(f.email)) errs.email = 'Enter a valid email address'

    if (f.description && f.description.length > 500) errs.description = 'Description cannot exceed 500 characters'

    return errs
  }

  const validateField = (name, value) => {
    let error = ''
    switch (name) {
      case 'name':
        if (!value.trim()) error = 'Shelter name is required'
        else if (value.trim().length < 3) error = 'Name must be at least 3 characters'
        else if (value.trim().length > 100) error = 'Name cannot exceed 100 characters'
        break
      case 'address':
        if (!value.trim()) error = 'Address is required'
        else if (value.trim().length < 5) error = 'Enter a complete address'
        break
      case 'city':
        if (!value.trim()) error = 'City is required'
        else if (!/^[a-zA-Z\s]+$/.test(value.trim())) error = 'City can only contain letters'
        break
      case 'phone':
        if (!value.trim()) error = 'Phone number is required'
        else if (!/^[0-9]{10}$/.test(value.replace(/\s/g, ''))) error = 'Enter a valid 10-digit phone number'
        break
      case 'email':
        if (!value.trim()) error = 'Email is required'
        else if (!/\S+@\S+\.\S+/.test(value)) error = 'Enter a valid email address'
        break
      case 'description':
        if (value && value.length > 500) error = 'Description cannot exceed 500 characters'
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
      isEdit ? await updateShelter(id, form) : await createShelter(form)
      navigate('/shelters')
    } catch (err) {
      setServerError(err.response?.data?.error || 'Failed to save shelter.')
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
          <h1 className="text-xl font-bold text-gray-800">{isEdit ? '✏️ Edit Shelter' : '🏠 Add New Shelter'}</h1>
          <p className="text-sm text-gray-400 mt-1">{isEdit ? 'Update shelter information' : 'Register a new shelter'}</p>
        </div>

        {serverError && (
          <div className="bg-red-50 border border-red-200 text-red-600 text-sm px-4 py-3 rounded-xl mb-4 flex items-center gap-2">
            ⚠️ {serverError}
          </div>
        )}

        <form onSubmit={handleSubmit} className="space-y-4" noValidate>
          <div>
            <label className="block text-sm font-medium text-gray-700 mb-1">Shelter Name <span className="text-red-500">*</span></label>
            <input name="name" value={form.name} onChange={handleChange} onBlur={handleBlur}
              className={inputClass('name')} placeholder="Enter shelter name" />
            <FieldError msg={touched.name && errors.name} />
          </div>

          <div>
            <label className="block text-sm font-medium text-gray-700 mb-1">Address <span className="text-red-500">*</span></label>
            <input name="address" value={form.address} onChange={handleChange} onBlur={handleBlur}
              className={inputClass('address')} placeholder="Full street address" />
            <FieldError msg={touched.address && errors.address} />
          </div>

          <div>
            <label className="block text-sm font-medium text-gray-700 mb-1">City <span className="text-red-500">*</span></label>
            <input name="city" value={form.city} onChange={handleChange} onBlur={handleBlur}
              className={inputClass('city')} placeholder="Enter city" />
            <FieldError msg={touched.city && errors.city} />
          </div>

          <div className="grid grid-cols-2 gap-3">
            <div>
              <label className="block text-sm font-medium text-gray-700 mb-1">Phone <span className="text-red-500">*</span></label>
              <input name="phone" value={form.phone} onChange={handleChange} onBlur={handleBlur}
                className={inputClass('phone')} placeholder="10-digit number" maxLength={10} />
              <FieldError msg={touched.phone && errors.phone} />
            </div>
            <div>
              <label className="block text-sm font-medium text-gray-700 mb-1">Email <span className="text-red-500">*</span></label>
              <input name="email" type="email" value={form.email} onChange={handleChange} onBlur={handleBlur}
                className={inputClass('email')} placeholder="shelter@email.com" />
              <FieldError msg={touched.email && errors.email} />
            </div>
          </div>

          <div>
            <label className="block text-sm font-medium text-gray-700 mb-1">Description <span className="text-gray-400 text-xs">(optional)</span></label>
            <textarea name="description" value={form.description} onChange={handleChange} onBlur={handleBlur} rows={3}
              className={`w-full border rounded-xl px-4 py-2.5 text-sm focus:outline-none focus:ring-2 resize-none transition ${
                errors.description && touched.description ? 'border-red-400 bg-red-50 focus:ring-red-300' : 'border-gray-200 focus:ring-indigo-400'
              }`}
              placeholder="Describe the shelter, its mission, facilities..." />
            <div className="flex justify-between mt-1">
              <FieldError msg={touched.description && errors.description} />
              <p className={`text-xs ml-auto ${form.description.length > 450 ? 'text-red-500' : 'text-gray-400'}`}>
                {form.description.length}/500
              </p>
            </div>
          </div>

          <button type="submit" disabled={loading}
            className="w-full bg-indigo-600 text-white py-2.5 rounded-xl font-semibold hover:bg-indigo-700 transition disabled:opacity-50 flex items-center justify-center gap-2">
            {loading ? <><span className="animate-spin">⏳</span> Saving...</> : isEdit ? '✏️ Update Shelter' : '🏠 Create Shelter'}
          </button>
        </form>
      </div>
    </div>
  )
}
