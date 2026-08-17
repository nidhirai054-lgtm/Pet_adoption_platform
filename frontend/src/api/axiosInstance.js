import axios from 'axios'

const api = axios.create({ baseURL: 'http://localhost:8080/api' })

// Request interceptor - attach JWT token
api.interceptors.request.use(config => {
  const token = localStorage.getItem('token')
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

// Response interceptor - handle errors + retry logic
api.interceptors.response.use(
  res => res,
  async err => {
    const config = err.config

    // Retry logic: retry up to 2 times on network errors or 5xx
    if (!config._retryCount) config._retryCount = 0
    const shouldRetry = !err.response || err.response.status >= 500
    if (shouldRetry && config._retryCount < 2) {
      config._retryCount += 1
      const delay = config._retryCount * 1000
      await new Promise(resolve => setTimeout(resolve, delay))
      return api(config)
    }

    // Redirect on 401 (Unauthorized)
    if (err.response?.status === 401) {
      localStorage.clear()
      window.location.href = '/login'
    }
    return Promise.reject(err)
  }
)

export default api
