import api from './axiosInstance'

export const getAllShelters = () => api.get('/shelters')
export const getShelterById = id => api.get(`/shelters/${id}`)
export const createShelter = data => api.post('/shelters', data)
export const updateShelter = (id, data) => api.put(`/shelters/${id}`, data)
export const deleteShelter = id => api.delete(`/shelters/${id}`)
