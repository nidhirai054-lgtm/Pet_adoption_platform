import { render, screen, fireEvent, waitFor } from '@testing-library/react'
import { MemoryRouter } from 'react-router-dom'
import ShelterListPage from '../../pages/shelters/ShelterListPage'
import ShelterFormPage from '../../pages/shelters/ShelterFormPage'

const mockNavigate = jest.fn()
jest.mock('react-router-dom', () => ({
  ...jest.requireActual('react-router-dom'),
  useNavigate: () => mockNavigate,
  useParams: () => ({}),
}))

jest.mock('../../context/AuthContext', () => ({
  useAuth: () => ({ user: { username: 'admin', role: 'ADMIN' } }),
}))

jest.mock('../../api/shelterApi', () => ({
  getAllShelters: jest.fn(),
  deleteShelter: jest.fn(),
  createShelter: jest.fn(),
  getShelterById: jest.fn(),
  updateShelter: jest.fn(),
}))

const { getAllShelters, createShelter } = require('../../api/shelterApi')

const mockShelters = [
  { id: 1, name: 'Happy Paws', city: 'NYC', email: 'happy@paws.com', status: 'ACTIVE' },
]

describe('ShelterListPage', () => {
  beforeEach(() => getAllShelters.mockResolvedValue({ data: mockShelters }))

  it('renders shelter list', async () => {
    render(<MemoryRouter><ShelterListPage /></MemoryRouter>)
    await waitFor(() => expect(screen.getByText('Happy Paws')).toBeInTheDocument())
  })

  it('shows empty message', async () => {
    getAllShelters.mockResolvedValue({ data: [] })
    render(<MemoryRouter><ShelterListPage /></MemoryRouter>)
    await waitFor(() => expect(screen.getByText('No shelters found.')).toBeInTheDocument())
  })

  it('shows error on fetch failure', async () => {
    getAllShelters.mockRejectedValue(new Error('fail'))
    render(<MemoryRouter><ShelterListPage /></MemoryRouter>)
    await waitFor(() => expect(screen.getByText('Failed to load shelters.')).toBeInTheDocument())
  })
})

describe('ShelterFormPage', () => {
  it('renders create form', () => {
    render(<MemoryRouter><ShelterFormPage /></MemoryRouter>)
    expect(screen.getByText('Add New Shelter')).toBeInTheDocument()
  })

  it('shows validation errors on empty submit', async () => {
    render(<MemoryRouter><ShelterFormPage /></MemoryRouter>)
    fireEvent.click(screen.getByText('Create Shelter'))
    await waitFor(() => expect(screen.getByText('Name is required')).toBeInTheDocument())
  })

  it('submits successfully', async () => {
    createShelter.mockResolvedValue({ data: {} })
    render(<MemoryRouter><ShelterFormPage /></MemoryRouter>)
    fireEvent.change(screen.getByLabelText('Shelter Name'), { target: { value: 'Happy Paws' } })
    fireEvent.change(screen.getByLabelText('Address'), { target: { value: '123 Main St' } })
    fireEvent.change(screen.getByLabelText('City'), { target: { value: 'NYC' } })
    fireEvent.change(screen.getByLabelText('Phone'), { target: { value: '1234567890' } })
    fireEvent.change(screen.getByLabelText('Email'), { target: { value: 'happy@paws.com' } })
    fireEvent.click(screen.getByText('Create Shelter'))
    await waitFor(() => expect(mockNavigate).toHaveBeenCalledWith('/shelters'))
  })
})
