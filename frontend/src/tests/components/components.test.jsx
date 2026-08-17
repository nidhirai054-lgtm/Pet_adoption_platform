import { render, screen } from '@testing-library/react'
import { MemoryRouter } from 'react-router-dom'
import StatusBadge from '../../components/StatusBadge'
import StatCard from '../../components/StatCard'
import AdoptionStepper from '../../components/AdoptionStepper'
import ProtectedRoute from '../../components/ProtectedRoute'
import { AuthContext } from '../../context/AuthContext'

jest.mock('../../context/AuthContext', () => ({
  ...jest.requireActual('../../context/AuthContext'),
  useAuth: () => ({ user: { username: 'john', role: 'ADMIN' }, loading: false }),
}))

describe('StatusBadge', () => {
  it('renders AVAILABLE status', () => {
    render(<StatusBadge status="AVAILABLE" />)
    expect(screen.getByText('AVAILABLE')).toBeInTheDocument()
  })
  it('renders PENDING status', () => {
    render(<StatusBadge status="PENDING" />)
    expect(screen.getByText('PENDING')).toBeInTheDocument()
  })
  it('renders unknown status with fallback style', () => {
    render(<StatusBadge status="UNKNOWN" />)
    expect(screen.getByText('UNKNOWN')).toBeInTheDocument()
  })
})

describe('StatCard', () => {
  it('renders title and value', () => {
    render(<StatCard title="Total Pets" value={10} icon="🐶" color="bg-white" />)
    expect(screen.getByText('Total Pets')).toBeInTheDocument()
    expect(screen.getByText('10')).toBeInTheDocument()
  })
  it('renders dash when value is undefined', () => {
    render(<StatCard title="Total Pets" icon="🐶" color="bg-white" />)
    expect(screen.getByText('—')).toBeInTheDocument()
  })
})

describe('AdoptionStepper', () => {
  it('renders all steps', () => {
    render(<AdoptionStepper status="PENDING" />)
    expect(screen.getByText('PENDING')).toBeInTheDocument()
    expect(screen.getByText('APPROVED')).toBeInTheDocument()
    expect(screen.getByText('COMPLETED')).toBeInTheDocument()
  })
  it('shows REJECTED label when status is REJECTED', () => {
    render(<AdoptionStepper status="REJECTED" />)
    expect(screen.getByText('REJECTED')).toBeInTheDocument()
  })
})

describe('ProtectedRoute', () => {
  it('renders children when user has correct role', () => {
    render(
      <MemoryRouter>
        <ProtectedRoute roles={['ADMIN']}>
          <div>Protected Content</div>
        </ProtectedRoute>
      </MemoryRouter>
    )
    expect(screen.getByText('Protected Content')).toBeInTheDocument()
  })
})
