import { render, screen, fireEvent, waitFor } from '@testing-library/react'
import { MemoryRouter } from 'react-router-dom'
import AdoptionListPage from '../../pages/adoptions/AdoptionListPage'
import AdoptionFormPage from '../../pages/adoptions/AdoptionFormPage'

const mockNavigate = jest.fn()
jest.mock('react-router-dom', () => ({
  ...jest.requireActual('react-router-dom'),
  useNavigate: () => mockNavigate,
  useLocation: () => ({ state: null }),
}))

jest.mock('../../context/AuthContext', () => ({
  useAuth: () => ({ user: { username: 'staff', role: 'SHELTER_STAFF' } }),
}))

jest.mock('../../api/adoptionApi', () => ({
  getAllAdoptions: jest.fn(),
  updateAdoptionStatus: jest.fn(),
  deleteAdoption: jest.fn(),
  createAdoption: jest.fn(),
}))

const { getAllAdoptions, createAdoption } = require('../../api/adoptionApi')

const mockAdoptions = [
  { id: 1, petId: 1, shelterId: 1, adopterName: 'Jane', adopterEmail: 'jane@test.com', adopterPhone: '123', status: 'PENDING' },
]

describe('AdoptionListPage', () => {
  beforeEach(() => getAllAdoptions.mockResolvedValue({ data: mockAdoptions }))

  it('renders adoption list', async () => {
    render(<MemoryRouter><AdoptionListPage /></MemoryRouter>)
    await waitFor(() => expect(screen.getByText('Adoption #1')).toBeInTheDocument())
  })

  it('shows empty message', async () => {
    getAllAdoptions.mockResolvedValue({ data: [] })
    render(<MemoryRouter><AdoptionListPage /></MemoryRouter>)
    await waitFor(() => expect(screen.getByText('No adoption requests found.')).toBeInTheDocument())
  })

  it('shows error on fetch failure', async () => {
    getAllAdoptions.mockRejectedValue(new Error('fail'))
    render(<MemoryRouter><AdoptionListPage /></MemoryRouter>)
    await waitFor(() => expect(screen.getByText('Failed to load adoptions.')).toBeInTheDocument())
  })
})

describe('AdoptionFormPage', () => {
  it('renders form', () => {
    render(<MemoryRouter><AdoptionFormPage /></MemoryRouter>)
    expect(screen.getByText('Submit Adoption Request')).toBeInTheDocument()
  })

  it('shows validation errors on empty submit', async () => {
    render(<MemoryRouter><AdoptionFormPage /></MemoryRouter>)
    fireEvent.click(screen.getByText('Submit Request'))
    await waitFor(() => expect(screen.getByText('Pet ID is required')).toBeInTheDocument())
  })

  it('submits successfully', async () => {
    createAdoption.mockResolvedValue({ data: {} })
    render(<MemoryRouter><AdoptionFormPage /></MemoryRouter>)
    fireEvent.change(screen.getByLabelText('Pet ID'), { target: { value: '1' } })
    fireEvent.change(screen.getByLabelText('Shelter ID'), { target: { value: '1' } })
    fireEvent.change(screen.getByLabelText('Your Name'), { target: { value: 'Jane' } })
    fireEvent.change(screen.getByLabelText('Email'), { target: { value: 'jane@test.com' } })
    fireEvent.change(screen.getByLabelText('Phone'), { target: { value: '1234567890' } })
    fireEvent.click(screen.getByText('Submit Request'))
    await waitFor(() => expect(mockNavigate).toHaveBeenCalledWith('/adoptions'))
  })
})
