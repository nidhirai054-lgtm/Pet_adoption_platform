import { render, screen, fireEvent, waitFor } from '@testing-library/react'
import { MemoryRouter } from 'react-router-dom'
import PetListPage from '../../pages/pets/PetListPage'
import PetFormPage from '../../pages/pets/PetFormPage'

const mockNavigate = jest.fn()
jest.mock('react-router-dom', () => ({
  ...jest.requireActual('react-router-dom'),
  useNavigate: () => mockNavigate,
  useParams: () => ({}),
}))

jest.mock('../../context/AuthContext', () => ({
  useAuth: () => ({ user: { username: 'staff', role: 'SHELTER_STAFF' } }),
}))

jest.mock('../../api/petApi', () => ({
  getAllPets: jest.fn(),
  deletePet: jest.fn(),
  createPet: jest.fn(),
  getPetById: jest.fn(),
  updatePet: jest.fn(),
  getHealthRecords: jest.fn(),
  getVaccinations: jest.fn(),
}))

const { getAllPets, deletePet, createPet } = require('../../api/petApi')

const mockPets = [
  { id: 1, name: 'Buddy', species: 'Dog', breed: 'Labrador', age: 3, status: 'AVAILABLE', shelterId: 1 },
  { id: 2, name: 'Whiskers', species: 'Cat', breed: 'Persian', age: 5, status: 'ADOPTED', shelterId: 1 },
]

describe('PetListPage', () => {
  beforeEach(() => { getAllPets.mockResolvedValue({ data: mockPets }) })

  it('renders pet list', async () => {
    render(<MemoryRouter><PetListPage /></MemoryRouter>)
    await waitFor(() => expect(screen.getByText('Buddy')).toBeInTheDocument())
    expect(screen.getByText('Whiskers')).toBeInTheDocument()
  })

  it('filters by species', async () => {
    render(<MemoryRouter><PetListPage /></MemoryRouter>)
    await waitFor(() => screen.getByText('Buddy'))
    fireEvent.change(screen.getByPlaceholderText('Filter by species...'), { target: { value: 'Dog' } })
    expect(screen.getByText('Buddy')).toBeInTheDocument()
    expect(screen.queryByText('Whiskers')).not.toBeInTheDocument()
  })

  it('filters by breed', async () => {
    render(<MemoryRouter><PetListPage /></MemoryRouter>)
    await waitFor(() => screen.getByText('Buddy'))
    fireEvent.change(screen.getByPlaceholderText('Filter by breed...'), { target: { value: 'Persian' } })
    expect(screen.queryByText('Buddy')).not.toBeInTheDocument()
    expect(screen.getByText('Whiskers')).toBeInTheDocument()
  })

  it('filters by min age', async () => {
    render(<MemoryRouter><PetListPage /></MemoryRouter>)
    await waitFor(() => screen.getByText('Buddy'))
    fireEvent.change(screen.getByPlaceholderText('Min age'), { target: { value: '4' } })
    expect(screen.queryByText('Buddy')).not.toBeInTheDocument()
    expect(screen.getByText('Whiskers')).toBeInTheDocument()
  })

  it('filters by max age', async () => {
    render(<MemoryRouter><PetListPage /></MemoryRouter>)
    await waitFor(() => screen.getByText('Buddy'))
    fireEvent.change(screen.getByPlaceholderText('Max age'), { target: { value: '4' } })
    expect(screen.getByText('Buddy')).toBeInTheDocument()
    expect(screen.queryByText('Whiskers')).not.toBeInTheDocument()
  })

  it('shows no pets message when list is empty', async () => {
    getAllPets.mockResolvedValue({ data: [] })
    render(<MemoryRouter><PetListPage /></MemoryRouter>)
    await waitFor(() => expect(screen.getByText('No pets found.')).toBeInTheDocument())
  })

  it('shows error on fetch failure', async () => {
    getAllPets.mockRejectedValue(new Error('fail'))
    render(<MemoryRouter><PetListPage /></MemoryRouter>)
    await waitFor(() => expect(screen.getByText('Failed to load pets.')).toBeInTheDocument())
  })
})

describe('PetFormPage', () => {
  it('renders create form', () => {
    render(<MemoryRouter><PetFormPage /></MemoryRouter>)
    expect(screen.getByText('Add New Pet')).toBeInTheDocument()
  })

  it('shows validation errors on empty submit', async () => {
    render(<MemoryRouter><PetFormPage /></MemoryRouter>)
    fireEvent.click(screen.getByText('Create Pet'))
    await waitFor(() => expect(screen.getByText('Name is required')).toBeInTheDocument())
  })

  it('submits form successfully', async () => {
    createPet.mockResolvedValue({ data: {} })
    render(<MemoryRouter><PetFormPage /></MemoryRouter>)
    fireEvent.change(screen.getAllByRole('textbox')[0], { target: { value: 'Buddy' } })
    fireEvent.change(screen.getByDisplayValue('Select species'), { target: { value: 'Dog' } })
    fireEvent.change(screen.getAllByRole('spinbutton')[1], { target: { value: '1' } })
    fireEvent.click(screen.getByText('Create Pet'))
    await waitFor(() => expect(mockNavigate).toHaveBeenCalledWith('/pets'))
  })
})
