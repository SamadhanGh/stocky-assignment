import React, { useState, useEffect } from 'react'
import { PieChart, TrendingUp, TrendingDown } from 'lucide-react'
import { fetchPortfolio } from '../services/api'
import LoadingSpinner from './ui/LoadingSpinner'
import ErrorMessage from './ui/ErrorMessage'

const Portfolio = ({ userId }) => {
  const [portfolio, setPortfolio] = useState(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState(null)

  useEffect(() => {
    loadPortfolio()
  }, [userId])

  const loadPortfolio = async () => {
    try {
      setLoading(true)
      setError(null)
      const data = await fetchPortfolio(userId)
      setPortfolio(data)
    } catch (err) {
      setError('Failed to load portfolio data')
      console.error('Portfolio error:', err)
    } finally {
      setLoading(false)
    }
  }

  if (loading) return <LoadingSpinner />
  if (error) return <ErrorMessage message={error} onRetry={loadPortfolio} />

  const formatCurrency = (amount) => {
    return new Intl.NumberFormat('en-IN', {
      style: 'currency',
      currency: 'INR',
      minimumFractionDigits: 2
    }).format(amount || 0)
  }

  const formatNumber = (num) => {
    return new Intl.NumberFormat('en-IN', {
      minimumFractionDigits: 2,
      maximumFractionDigits: 6
    }).format(num || 0)
  }

  const getGainLossColor = (value) => {
    if (!value) return 'text-gray-500'
    return value >= 0 ? 'text-green-600' : 'text-red-600'
  }

  const getGainLossIcon = (value) => {
    if (!value) return null
    return value >= 0 ? 
      <TrendingUp className="w-4 h-4" /> : 
      <TrendingDown className="w-4 h-4" />
  }

  return (
    <div className="space-y-6">
      {/* Portfolio Summary */}
      <div className="card">
        <div className="flex items-center justify-between mb-6">
          <div className="flex items-center gap-3">
            <div className="flex items-center justify-center w-10 h-10 bg-primary-100 rounded-lg">
              <PieChart className="w-6 h-6 text-primary-600" />
            </div>
            <div>
              <h2 className="text-xl font-semibold text-gray-900">Portfolio Overview</h2>
              <p className="text-sm text-gray-600">User: {userId}</p>
            </div>
          </div>
          <div className="text-right">
            <p className="text-sm text-gray-600">Total Value</p>
            <p className="text-2xl font-bold text-gray-900">
              {formatCurrency(portfolio?.totalValueInr)}
            </p>
          </div>
        </div>

        {/* Holdings Table */}
        {portfolio?.holdings && portfolio.holdings.length > 0 ? (
          <div className="overflow-x-auto">
            <table className="min-w-full divide-y divide-gray-200">
              <thead className="bg-gray-50">
                <tr>
                  <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                    Symbol
                  </th>
                  <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                    Quantity
                  </th>
                  <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                    Current Price
                  </th>
                  <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                    Current Value
                  </th>
                  <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                    Avg Cost
                  </th>
                  <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                    Gain/Loss
                  </th>
                  <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                    Allocation
                  </th>
                </tr>
              </thead>
              <tbody className="bg-white divide-y divide-gray-200">
                {portfolio.holdings.map((holding, index) => {
                  const allocation = portfolio.totalValueInr > 0 
                    ? (holding.currentValue / portfolio.totalValueInr * 100) 
                    : 0
                  
                  return (
                    <tr key={holding.symbol || index} className="hover:bg-gray-50">
                      <td className="px-6 py-4 whitespace-nowrap">
                        <span className="inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-medium bg-blue-100 text-blue-800">
                          {holding.symbol}
                        </span>
                      </td>
                      <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-900">
                        {formatNumber(holding.quantity)}
                      </td>
                      <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-900">
                        {formatCurrency(holding.currentPrice)}
                      </td>
                      <td className="px-6 py-4 whitespace-nowrap text-sm font-medium text-gray-900">
                        {formatCurrency(holding.currentValue)}
                      </td>
                      <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-500">
                        {holding.avgCostBasis ? formatCurrency(holding.avgCostBasis) : 'N/A'}
                      </td>
                      <td className={`px-6 py-4 whitespace-nowrap text-sm font-medium ${getGainLossColor(holding.unrealizedGainLoss)}`}>
                        <div className="flex items-center gap-1">
                          {getGainLossIcon(holding.unrealizedGainLoss)}
                          {holding.unrealizedGainLoss ? formatCurrency(Math.abs(holding.unrealizedGainLoss)) : 'N/A'}
                        </div>
                      </td>
                      <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-500">
                        <div className="flex items-center gap-2">
                          <div className="flex-1 bg-gray-200 rounded-full h-2">
                            <div 
                              className="bg-primary-600 h-2 rounded-full" 
                              style={{ width: `${Math.min(allocation, 100)}%` }}
                            />
                          </div>
                          <span className="text-xs font-medium">
                            {allocation.toFixed(1)}%
                          </span>
                        </div>
                      </td>
                    </tr>
                  )
                })}
              </tbody>
            </table>
          </div>
        ) : (
          <div className="text-center py-12">
            <PieChart className="w-12 h-12 text-gray-400 mx-auto mb-4" />
            <h3 className="text-lg font-medium text-gray-900 mb-2">No Holdings</h3>
            <p className="text-gray-500">This user doesn't have any stock holdings yet.</p>
          </div>
        )}
      </div>

      {/* Portfolio Stats */}
      {portfolio?.holdings && portfolio.holdings.length > 0 && (
        <div className="grid grid-cols-1 md:grid-cols-3 gap-6">
          <div className="card">
            <div className="text-center">
              <p className="text-sm font-medium text-gray-600">Total Holdings</p>
              <p className="text-2xl font-bold text-gray-900">
                {portfolio.holdings.length}
              </p>
              <p className="text-xs text-gray-500 mt-1">Different stocks</p>
            </div>
          </div>

          <div className="card">
            <div className="text-center">
              <p className="text-sm font-medium text-gray-600">Total Shares</p>
              <p className="text-2xl font-bold text-gray-900">
                {formatNumber(
                  portfolio.holdings.reduce((sum, holding) => sum + (holding.quantity || 0), 0)
                )}
              </p>
              <p className="text-xs text-gray-500 mt-1">Across all positions</p>
            </div>
          </div>

          <div className="card">
            <div className="text-center">
              <p className="text-sm font-medium text-gray-600">Total Gain/Loss</p>
              <p className={`text-2xl font-bold ${getGainLossColor(
                portfolio.holdings.reduce((sum, holding) => sum + (holding.unrealizedGainLoss || 0), 0)
              )}`}>
                {formatCurrency(Math.abs(
                  portfolio.holdings.reduce((sum, holding) => sum + (holding.unrealizedGainLoss || 0), 0)
                ))}
              </p>
              <p className="text-xs text-gray-500 mt-1">Unrealized P&L</p>
            </div>
          </div>
        </div>
      )}
    </div>
  )
}

export default Portfolio