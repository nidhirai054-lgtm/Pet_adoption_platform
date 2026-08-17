import axios from 'axios'
import MockAdapter from 'axios-mock-adapter'

jest.mock('../api/axiosInstance', () => {
  const axios = require('axios')
  return axios.create({ baseURL: '/api' })
})

import { login, register } from '../api/authApi'
import { getAllPets, createPet, deletePet } from '../api/petApi'
import { getAllShelters, createShelter } from '../api/shelterApi'
import { getAllAdoptions, createAdoption, updateAdoptionStatus } from '../api/adoptionApi'

describe('API modules', () => {
  it('authApi exports login and register', () => {
    expect(typeof login).toBe('function')
    expect(typeof register).toBe('function')
  })

  it('petApi exports correct functions', () => {
    expect(typeof getAllPets).toBe('function')
    expect(typeof createPet).toBe('function')
    expect(typeof deletePet).toBe('function')
  })

  it('shelterApi exports correct functions', () => {
    expect(typeof getAllShelters).toBe('function')
    expect(typeof createShelter).toBe('function')
  })

  it('adoptionApi exports correct functions', () => {
    expect(typeof getAllAdoptions).toBe('function')
    expect(typeof createAdoption).toBe('function')
    expect(typeof updateAdoptionStatus).toBe('function')
  })
})
