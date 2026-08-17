import { render, screen, fireEvent, waitFor } from '@testing-library/react'
import { MemoryRouter } from 'react-router-dom'
import LoginPage from '../../pages/auth/LoginPage'
import RegisterPage from '../../pages/auth/RegisterPage'

const mockNavigate = jest.fn()
jest.mock('react-router-dom', () => ({
  ...jest.requireActual('react-router-dom'),
  useNavigate: () => mockNavigate,
}))

const mockLogin = jest.fn()
const mockRegister = jest.fn()
jest.mock('../../context/AuthContext', () => ({
  useAuth: () => ({ login: mockLogin, register: mockRegister }),
}))

describe('LoginPage', () => {
  beforeEach(() => { mockLogin.mockReset(); mockNavigate.mockReset() })

  it('renders login form', () => {
    render(<MemoryRouter><LoginPage /></MemoryRouter>)
    expect(screen.getByPlaceholderText('Enter username')).toBeInTheDocument()
    expect(screen.getByPlaceholderText('Enter password')).toBeInTheDocument()
  })

  it('shows error when fields are empty', async () => {
    render(<MemoryRouter><LoginPage /></MemoryRouter>)
    fireEvent.click(screen.getByText('Sign In'))
    await waitFor(() => expect(screen.getByText('Username and password are required.')).toBeInTheDocument())
  })

  it('calls login and navigates on success', async () => {
    mockLogin.mockResolvedValue('ADMIN')
    render(<MemoryRouter><LoginPage /></MemoryRouter>)
    fireEvent.change(screen.getByPlaceholderText('Enter username'), { target: { value: 'john' } })
    fireEvent.change(screen.getByPlaceholderText('Enter password'), { target: { value: 'pass123' } })
    fireEvent.click(screen.getByText('Sign In'))
    await waitFor(() => expect(mockNavigate).toHaveBeenCalledWith('/dashboard'))
  })

  it('shows error on failed login', async () => {
    mockLogin.mockRejectedValue(new Error('fail'))
    render(<MemoryRouter><LoginPage /></MemoryRouter>)
    fireEvent.change(screen.getByPlaceholderText('Enter username'), { target: { value: 'john' } })
    fireEvent.change(screen.getByPlaceholderText('Enter password'), { target: { value: 'wrong' } })
    fireEvent.click(screen.getByText('Sign In'))
    await waitFor(() => expect(screen.getByText('Invalid credentials. Please try again.')).toBeInTheDocument())
  })
})

describe('RegisterPage', () => {
  beforeEach(() => { mockRegister.mockReset(); mockNavigate.mockReset() })

  it('renders register form', () => {
    render(<MemoryRouter><RegisterPage /></MemoryRouter>)
    expect(screen.getByPlaceholderText('Choose a username')).toBeInTheDocument()
  })

  it('shows validation errors on empty submit', async () => {
    render(<MemoryRouter><RegisterPage /></MemoryRouter>)
    fireEvent.click(screen.getByText('Register'))
    await waitFor(() => expect(screen.getByText('Username is required')).toBeInTheDocument())
  })

  it('shows invalid email error', async () => {
    render(<MemoryRouter><RegisterPage /></MemoryRouter>)
    fireEvent.change(screen.getByPlaceholderText('Choose a username'), { target: { value: 'john' } })
    fireEvent.change(screen.getByPlaceholderText('Enter your email'), { target: { value: 'notanemail' } })
    fireEvent.change(screen.getByPlaceholderText('Min 6 characters'), { target: { value: 'pass123' } })
    fireEvent.click(screen.getByText('Register'))
    await waitFor(() => expect(screen.getByText('Invalid email format')).toBeInTheDocument())
  })

  it('calls register and navigates on success', async () => {
    mockRegister.mockResolvedValue('ADOPTER')
    render(<MemoryRouter><RegisterPage /></MemoryRouter>)
    fireEvent.change(screen.getByPlaceholderText('Choose a username'), { target: { value: 'john' } })
    fireEvent.change(screen.getByPlaceholderText('Enter your email'), { target: { value: 'john@test.com' } })
    fireEvent.change(screen.getByPlaceholderText('Min 6 characters'), { target: { value: 'pass123' } })
    fireEvent.click(screen.getByText('Register'))
    await waitFor(() => expect(mockNavigate).toHaveBeenCalledWith('/dashboard'))
  })
})
