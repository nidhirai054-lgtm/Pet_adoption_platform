import { useState, useEffect } from 'react'
import { useNavigate, useParams } from 'react-router-dom'
import { createPet, getPetById, updatePet } from '../../api/petApi'

const SPECIES = ['Dog', 'Cat', 'Bird', 'Rabbit', 'Other']
const FieldError = ({ msg }) => msg ? (
  <p className="text-red-500 text-xs mt-1 flex items-center gap-1">⚠️ {msg}</p>
) : null

export default function PetFormPage() {
  const { id } = useParams()
  const navigate = useNavigate()
  const isEdit = Boolean(id)
  const [form, setForm] = useState({ name: '', species: '', breed: '', age: '', description: '', imageUrl: '', shelterId: '' })
  const [errors, setErrors] = useState({})
  const [serverError, setServerError] = useState('')
  const [loading, setLoading] = useState(false)
  const [touched, setTouched] = useState({})

  useEffect(() => {
    if (isEdit) {
      getPetById(id).then(res => {
        const p = res.data
        setForm({ name: p.name, species: p.species, breed: p.breed || '', age: p.age ?? '', description: p.description || '', imageUrl: p.imageUrl || '', shelterId: p.shelterId })
      }).catch(() => setServerError('Failed to load pet.'))
    }
  }, [id, isEdit])

  const validate = (f = form) => {
    const errs = {}
    if (!f.name.trim()) errs.name = 'Pet name is required'
    else if (f.name.trim().length < 2) errs.name = 'Name must be at least 2 characters'
    else if (f.name.trim().length > 50) errs.name = 'Name cannot exceed 50 characters'

    if (!f.species) errs.species = 'Species is required'

    if (f.breed && f.breed.length > 50) errs.breed = 'Breed cannot exceed 50 characters'

    if (f.age !== '') {
      if (isNaN(f.age)) errs.age = 'Age must be a number'
      else if (Number(f.age) < 0) errs.age = 'Age cannot be negative'
      else if (Number(f.age) > 30) errs.age = 'Age seems too high (max 30)'
      else if (!Number.isInteger(Number(f.age))) errs.age = 'Age must be a whole number'
    }

    if (!f.shelterId) errs.shelterId = 'Shelter ID is required'
    else if (isNaN(f.shelterId) || Number(f.shelterId) <= 0) errs.shelterId = 'Enter a valid Shelter ID'

    if (f.description && f.description.length > 500) errs.description = 'Description cannot exceed 500 characters'

    return errs
  }

  const validateField = (name, value) => {
    let error = ''
    switch (name) {
      case 'name':
        if (!value.trim()) error = 'Pet name is required'
        else if (value.trim().length < 2) error = 'Name must be at least 2 characters'
        else if (value.trim().length > 50) error = 'Name cannot exceed 50 characters'
        break
      case 'species':
        if (!value) error = 'Species is required'
        break
      case 'breed':
        if (value && value.length > 50) error = 'Breed cannot exceed 50 characters'
        break
      case 'age':
        if (value !== '') {
          if (isNaN(value)) error = 'Age must be a number'
          else if (Number(value) < 0) error = 'Age cannot be negative'
          else if (Number(value) > 30) error = 'Age seems too high (max 30)'
          else if (!Number.isInteger(Number(value))) error = 'Age must be a whole number'
        }
        break
      case 'shelterId':
        if (!value) error = 'Shelter ID is required'
        else if (isNaN(value) || Number(value) <= 0) error = 'Enter a valid Shelter ID'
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
    const payload = { ...form, age: form.age !== '' ? Number(form.age) : null, shelterId: Number(form.shelterId) }
    try {
      isEdit ? await updatePet(id, payload) : await createPet(payload)
      navigate('/pets')
    } catch (err) {
      setServerError(err.response?.data?.error || 'Failed to save pet.')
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
          <h1 className="text-xl font-bold text-gray-800">{isEdit ? '✏️ Edit Pet' : '🐾 Add New Pet'}</h1>
          <p className="text-sm text-gray-400 mt-1">{isEdit ? 'Update pet information' : 'Register a new pet for adoption'}</p>
        </div>

        {serverError && (
          <div className="bg-red-50 border border-red-200 text-red-600 text-sm px-4 py-3 rounded-xl mb-4 flex items-center gap-2">
            ⚠️ {serverError}
          </div>
        )}

        <form onSubmit={handleSubmit} className="space-y-4" noValidate>
          <div>
            <label className="block text-sm font-medium text-gray-700 mb-1">Pet Name <span className="text-red-500">*</span></label>
            <input name="name" value={form.name} onChange={handleChange} onBlur={handleBlur}
              className={inputClass('name')} placeholder="Enter pet's name" />
            <FieldError msg={touched.name && errors.name} />
          </div>

          <div>
            <label className="block text-sm font-medium text-gray-700 mb-1">Species <span className="text-red-500">*</span></label>
            <select name="species" value={form.species} onChange={handleChange} onBlur={handleBlur}
              className={inputClass('species')}>
              <option value="">Select species</option>
              {SPECIES.map(s => <option key={s} value={s}>{s}</option>)}
            </select>
            <FieldError msg={touched.species && errors.species} />
          </div>

          <div className="grid grid-cols-2 gap-3">
            <div>
              <label className="block text-sm font-medium text-gray-700 mb-1">Breed <span className="text-gray-400 text-xs">(optional)</span></label>
              <input name="breed" value={form.breed} onChange={handleChange} onBlur={handleBlur}
                className={inputClass('breed')} placeholder="e.g. Labrador" />
              <FieldError msg={touched.breed && errors.breed} />
            </div>
            <div>
              <label className="block text-sm font-medium text-gray-700 mb-1">Age (years) <span className="text-gray-400 text-xs">(optional)</span></label>
              <input name="age" type="number" min="0" max="30" value={form.age} onChange={handleChange} onBlur={handleBlur}
                className={inputClass('age')} placeholder="e.g. 2" />
              <FieldError msg={touched.age && errors.age} />
            </div>
          </div>

          <div>
            <label className="block text-sm font-medium text-gray-700 mb-1">Shelter ID <span className="text-red-500">*</span></label>
            <input name="shelterId" type="number" value={form.shelterId} onChange={handleChange} onBlur={handleBlur}
              className={inputClass('shelterId')} placeholder="Enter shelter ID" />
            <FieldError msg={touched.shelterId && errors.shelterId} />
          </div>

          <div>
            <label className="block text-sm font-medium text-gray-700 mb-1">Description <span className="text-gray-400 text-xs">(optional)</span></label>
            <textarea name="description" value={form.description} onChange={handleChange} onBlur={handleBlur} rows={3}
              className={`w-full border rounded-xl px-4 py-2.5 text-sm focus:outline-none focus:ring-2 resize-none transition ${
                errors.description && touched.description ? 'border-red-400 bg-red-50 focus:ring-red-300' : 'border-gray-200 focus:ring-indigo-400'
              }`}
              placeholder="Describe the pet's personality, habits, etc." />
            <div className="flex justify-between mt-1">
              <FieldError msg={touched.description && errors.description} />
              <p className={`text-xs ml-auto ${form.description.length > 450 ? 'text-red-500' : 'text-gray-400'}`}>
                {form.description.length}/500
              </p>
            </div>
          </div>

          <div>
            <label className="block text-sm font-medium text-gray-700 mb-1">Photo URL <span className="text-gray-400 text-xs">(optional)</span></label>
            <input name="imageUrl" value={form.imageUrl} onChange={handleChange}
              className="w-full border border-gray-200 rounded-xl px-4 py-2.5 text-sm focus:outline-none focus:ring-2 focus:ring-indigo-400"
              placeholder="https://example.com/pet-photo.jpg" />
            <p className="text-xs text-gray-400 mt-1">Paste a direct image URL. Leave empty to use an auto-generated photo.</p>
            {form.imageUrl && (
              <div className="mt-2 rounded-xl overflow-hidden h-32 bg-gray-100">
                <img src={form.imageUrl} alt="Preview"
                  className="w-full h-full object-cover"
                  onError={e => { e.target.style.display = 'none' }} />
              </div>
            )}
          </div>

          <button type="submit" disabled={loading}
            className="w-full bg-indigo-600 text-white py-2.5 rounded-xl font-semibold hover:bg-indigo-700 transition disabled:opacity-50 flex items-center justify-center gap-2">
            {loading ? <><span className="animate-spin">⏳</span> Saving...</> : isEdit ? '✏️ Update Pet' : '🐾 Create Pet'}
          </button>
        </form>
      </div>
    </div>
  )
}
