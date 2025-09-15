import React, { useState, useEffect } from 'react'
import { BarChart3, Calendar } from 'lucide-react'
import { fetchHistoricalInr } from '../services/api'
import LoadingSpinner from './ui/LoadingSpinner'
import ErrorMessage from './ui/ErrorMessage'

const HistoricalChart = ({ userId }) => {
  const [historicalData, setHistoricalData] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState(null)

  useEffect(() => {
    loadHistoricalData()
  }, [userId])

  const loadHistoricalData = async () => {
    try {
      setLoading(true)
      setError(null)
      const data = await fetchHistoricalInr(userId)
      setHistoricalData(data.sort((a, b) => new Date(a.date) - new Date(b.date)))
    } catch (err) {
      setError('Failed to load historical data')
      console.error('Historical data error:', err)
    } finally {
      setLoading(false)
    }
  }

  if (loading) return <LoadingSpinner />
  if (error) return <ErrorMessage message={error} onRetry={loadHistoricalData} />

  const formatCurrency = (amount) => {
    return new Intl.NumberFormat('en-IN', {
      style: 'currency',
      currency: 'INR',
      minimumFractionDigits: 2
    }).format(amount || 0)
  }

  const formatDate = (dateString) => {
    return new Date(dateString).toLocaleDateString('en-IN', {
      year: 'numeric',
      month: 'short',
      day: 'numeric'
    })
  }

  // Calculate max value for chart scaling
  const maxValue = Math.max(...historicalData.map(d => d.totalInrValue || 0))
  const minValue = Math.min(...historicalData.map(d => d.totalInrValue || 0))

  return (
    <div className="space-y-6">
      <div className="card">
        <div className="flex items-center gap-3 mb-6">
          <div className="flex items-center justify-center w-10 h-10 bg-primary-100 rounded-lg">
            <BarChart3 className="w-6 h-6 text-primary-600" />
          </div>
          <div>
            <h2 className="text-xl font-semibold text-gray-900">Historical Portfolio Value</h2>
            <p className="text-sm text-gray-600">Daily INR valuations for {userId}</p>
          </div>
        </div>

        {historicalData.length > 0 ? (
          <>
            {/* Simple Bar Chart */}
            <div className="mb-8">
              <div className="flex items-end justify-between h-64 bg-gray-50 rounded-lg p-4 gap-1">
                {historicalData.map((data, index) => {
                  const height = maxValue > 0 ? ((data.totalInrValue || 0) / maxValue) * 100 : 0
                  return (
                    <div key={index} className="flex-1 flex flex-col items-center">
                      <div 
                        className="w-full bg-primary-500 rounded-t hover:bg-primary-600 transition-colors cursor-pointer relative group"
                        style={{ height: `${Math.max(height, 2)}%` }}
                        title={`${formatDate(data.date)}: ${formatCurrency(data.totalInrValue)}`}
                      >
                        <div className="absolute bottom-full left-1/2 transform -translate-x-1/2 mb-2 px-2 py-1 bg-gray-800 text-white text-xs rounded opacity-0 group-hover:opacity-100 transition-opacity whitespace-nowrap">
                          {formatCurrency(data.totalInrValue)}
                        </div>
                      </div>
                    </div>
                  )
                })}
              </div>
              
              {/* X-axis labels */}
              <div className="flex justify-between mt-2 text-xs text-gray-500">
                {historicalData.map((data, index) => {
                  // Show only every nth label to avoid crowding
                  const showLabel = historicalData.length <= 7 || index % Math.ceil(historicalData.length / 7) === 0
                  return (
                    <div key={index} className="flex-1 text-center">
                      {showLabel && formatDate(data.date)}
                    </div>
                  )
                })}
              </div>
            </div>

            {/* Data Table */}
            <div className="overflow-x-auto">
              <table className="min-w-full divide-y divide-gray-200">
                <thead className="bg-gray-50">
                  <tr>
                    <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                      Date
                    </th>
                    <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                      Portfolio Value (INR)
                    </th>
                    <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                      Change
                    </th>
                  </tr>
                </thead>
                <tbody className="bg-white divide-y divide-gray-200">
                  {historicalData.map((data, index) => {
                    const previousValue = index > 0 ? historicalData[index - 1].totalInrValue : data.totalInrValue
                    const change = data.totalInrValue - previousValue
                    const changePercent = previousValue > 0 ? (change / previousValue) * 100 : 0

                    return (
                      <tr key={index} className="hover:bg-gray-50">
                        <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-900">
                          <div className="flex items-center gap-2">
                            <Calendar className="w-4 h-4 text-gray-400" />
                            {formatDate(data.date)}
                          </div>
                        </td>
                        <td className="px-6 py-4 whitespace-nowrap text-sm font-medium text-gray-900">
                          {formatCurrency(data.totalInrValue)}
                        </td>
                        <td className="px-6 py-4 whitespace-nowrap text-sm">
                          {index === 0 ? (
                            <span className="text-gray-500">-</span>
                          ) : (
                            <div className={`flex items-center gap-1 ${
                              change >= 0 ? 'text-green-600' : 'text-red-600'
                            }`}>
                              <span>{change >= 0 ? '+' : ''}{formatCurrency(change)}</span>
                              <span className="text-xs">
                                ({change >= 0 ? '+' : ''}{changePercent.toFixed(2)}%)
                              </span>
                            </div>
                          )}
                        </td>
                      </tr>
                    )
                  })}
                </tbody>
              </table>
            </div>

            {/* Summary Stats */}
            <div className="grid grid-cols-1 md:grid-cols-3 gap-4 mt-6 pt-6 border-t border-gray-200">
              <div className="text-center">
                <p className="text-sm font-medium text-gray-600">Highest Value</p>
                <p className="text-lg font-bold text-green-600">
                  {formatCurrency(maxValue)}
                </p>
              </div>
              <div className="text-center">
                <p className="text-sm font-medium text-gray-600">Lowest Value</p>
                <p className="text-lg font-bold text-red-600">
                  {formatCurrency(minValue)}
                </p>
              </div>
              <div className="text-center">
                <p className="text-sm font-medium text-gray-600">Total Days</p>
                <p className="text-lg font-bold text-gray-900">
                  {historicalData.length}
                </p>
              </div>
            </div>
          </>
        ) : (
          <div className="text-center py-12">
            <BarChart3 className="w-12 h-12 text-gray-400 mx-auto mb-4" />
            <h3 className="text-lg font-medium text-gray-900 mb-2">No Historical Data</h3>
            <p className="text-gray-500">No historical portfolio valuations found for this user.</p>
          </div>
        )}
      </div>
    </div>
  )
}

export default HistoricalChart