import axios from 'axios'

const API_BASE_URL = '/api'

// Create axios instance with default config
const api = axios.create({
  baseURL: API_BASE_URL,
  timeout: 10000,
  headers: {
    'Content-Type': 'application/json',
  },
})

// Request interceptor for logging
api.interceptors.request.use(
  (config) => {
    console.log(`API Request: ${config.method?.toUpperCase()} ${config.url}`, config.data)
    return config
  },
  (error) => {
    console.error('API Request Error:', error)
    return Promise.reject(error)
  }
)

// Response interceptor for error handling
api.interceptors.response.use(
  (response) => {
    console.log(`API Response: ${response.status}`, response.data)
    return response
  },
  (error) => {
    console.error('API Response Error:', error.response?.data || error.message)
    return Promise.reject(error)
  }
)

// API functions
export const createReward = async (rewardData) => {
  const response = await api.post('/reward', rewardData)
  return response.data
}

export const fetchTodayStocks = async (userId) => {
  const response = await api.get(`/today-stocks/${userId}`)
  return response.data
}

export const fetchHistoricalInr = async (userId) => {
  const response = await api.get(`/historical-inr/${userId}`)
  return response.data
}

export const fetchUserStats = async (userId) => {
  const response = await api.get(`/stats/${userId}`)
  return response.data
}

export const fetchPortfolio = async (userId) => {
  const response = await api.get(`/portfolio/${userId}`)
  return response.data
}

export default api