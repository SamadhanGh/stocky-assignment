import React, { useState } from 'react'
import { Gift, CheckCircle, AlertCircle } from 'lucide-react'
import { createReward } from '../services/api'

const RewardForm = () => {
  const [formData, setFormData] = useState({
    eventId: '',
    userId: 'user123',
    symbol: '',
    quantity: '',
    reason: '',
    timestamp: new Date().toISOString().slice(0, 16),
    metadata: ''
  })
  
  const [loading, setLoading] = useState(false)
  const [result, setResult] = useState(null)

  const handleSubmit = async (e) => {
    e.preventDefault()
    setLoading(true)
    setResult(null)

    try {
      const payload = {
        ...formData,
        quantity: parseFloat(formData.quantity),
        timestamp: new Date(formData.timestamp).toISOString(),
        metadata: formData.metadata ? JSON.parse(formData.metadata) : null
      }

      const response = await createReward(payload)
      setResult({ type: 'success', data: response })
      
      // Reset form on success
      if (response.status === 'SUCCESS') {
        setFormData({
          ...formData,
          eventId: '',
          symbol: '',
          quantity: '',
          reason: '',
          metadata: ''
        })
      }
    } catch (error) {
      setResult({ 
        type: 'error', 
        message: error.response?.data?.message || error.message || 'Failed to create reward'
      })
    } finally {
      setLoading(false)
    }
  }

  const handleChange = (e) => {
    const { name, value } = e.target
    setFormData(prev => ({ ...prev, [name]: value }))
  }

  const generateEventId = () => {
    const timestamp = Date.now()
    const random = Math.random().toString(36).substring(2, 8)
    setFormData(prev => ({ 
      ...prev, 
      eventId: `reward_${timestamp}_${random}` 
    }))
  }

  const commonSymbols = ['AAPL', 'GOOGL', 'MSFT', 'TSLA', 'AMZN', 'RELIANCE', 'TCS', 'INFY']

  return (
    <div className="max-w-2xl mx-auto">
      <div className="card">
        <div className="flex items-center gap-3 mb-6">
          <div className="flex items-center justify-center w-10 h-10 bg-primary-100 rounded-lg">
            <Gift className="w-6 h-6 text-primary-600" />
          </div>
          <div>
            <h2 className="text-xl font-semibold text-gray-900">Create Stock Reward</h2>
            <p className="text-sm text-gray-600">Record a new stock reward for a user</p>
          </div>
        </div>

        <form onSubmit={handleSubmit} className="space-y-6">
          <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
            <div>
              <label className="label">Event ID</label>
              <div className="flex gap-2">
                <input
                  type="text"
                  name="eventId"
                  value={formData.eventId}
                  onChange={handleChange}
                  className="input-field flex-1"
                  placeholder="unique-event-id"
                  required
                />
                <button
                  type="button"
                  onClick={generateEventId}
                  className="btn-secondary whitespace-nowrap"
                >
                  Generate
                </button>
              </div>
            </div>

            <div>
              <label className="label">User ID</label>
              <input
                type="text"
                name="userId"
                value={formData.userId}
                onChange={handleChange}
                className="input-field"
                placeholder="user123"
                required
              />
            </div>

            <div>
              <label className="label">Stock Symbol</label>
              <div className="space-y-2">
                <input
                  type="text"
                  name="symbol"
                  value={formData.symbol}
                  onChange={handleChange}
                  className="input-field"
                  placeholder="AAPL"
                  required
                />
                <div className="flex flex-wrap gap-1">
                  {commonSymbols.map(symbol => (
                    <button
                      key={symbol}
                      type="button"
                      onClick={() => setFormData(prev => ({ ...prev, symbol }))}
                      className="px-2 py-1 text-xs bg-gray-100 hover:bg-gray-200 rounded transition-colors"
                    >
                      {symbol}
                    </button>
                  ))}
                </div>
              </div>
            </div>

            <div>
              <label className="label">Quantity</label>
              <input
                type="number"
                name="quantity"
                value={formData.quantity}
                onChange={handleChange}
                className="input-field"
                placeholder="10.5"
                step="0.000001"
                min="0"
                required
              />
            </div>

            <div className="md:col-span-2">
              <label className="label">Reason</label>
              <input
                type="text"
                name="reason"
                value={formData.reason}
                onChange={handleChange}
                className="input-field"
                placeholder="Performance bonus Q4"
              />
            </div>

            <div>
              <label className="label">Timestamp</label>
              <input
                type="datetime-local"
                name="timestamp"
                value={formData.timestamp}
                onChange={handleChange}
                className="input-field"
                required
              />
            </div>

            <div>
              <label className="label">Metadata (JSON)</label>
              <textarea
                name="metadata"
                value={formData.metadata}
                onChange={handleChange}
                className="input-field"
                placeholder='{"campaign": "Q4_BONUS"}'
                rows="3"
              />
            </div>
          </div>

          <div className="flex justify-end">
            <button
              type="submit"
              disabled={loading}
              className="btn-primary disabled:opacity-50 disabled:cursor-not-allowed"
            >
              {loading ? 'Creating...' : 'Create Reward'}
            </button>
          </div>
        </form>

        {/* Result Display */}
        {result && (
          <div className={`mt-6 p-4 rounded-lg ${
            result.type === 'success' ? 'bg-green-50 border border-green-200' : 'bg-red-50 border border-red-200'
          }`}>
            <div className="flex items-start gap-3">
              {result.type === 'success' ? (
                <CheckCircle className="w-5 h-5 text-green-600 mt-0.5" />
              ) : (
                <AlertCircle className="w-5 h-5 text-red-600 mt-0.5" />
              )}
              <div className="flex-1">
                <h4 className={`font-medium ${
                  result.type === 'success' ? 'text-green-900' : 'text-red-900'
                }`}>
                  {result.type === 'success' ? 'Reward Created Successfully' : 'Error Creating Reward'}
                </h4>
                {result.type === 'success' ? (
                  <div className="mt-2 text-sm text-green-700">
                    <p><strong>Reward ID:</strong> {result.data.rewardId}</p>
                    <p><strong>Event ID:</strong> {result.data.eventId}</p>
                    <p><strong>Status:</strong> {result.data.status}</p>
                    {result.data.message && <p><strong>Message:</strong> {result.data.message}</p>}
                  </div>
                ) : (
                  <p className="mt-1 text-sm text-red-700">{result.message}</p>
                )}
              </div>
            </div>
          </div>
        )}
      </div>
    </div>
  )
}

export default RewardForm