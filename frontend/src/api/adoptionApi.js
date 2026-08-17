import api from './axiosInstance'

export const getAllAdoptions = () => api.get('/adoptions')
export const getAdoptionById = id => api.get(`/adoptions/${id}`)
export const createAdoption = data => api.post('/adoptions', data)
export const updateAdoptionStatus = (id, status) => api.patch(`/adoptions/${id}/status?status=${status}`)
export const deleteAdoption = id => api.delete(`/adoptions/${id}`)
export const getAdoptionsByShelter = shelterId => api.get(`/adoptions/shelter/${shelterId}`)
