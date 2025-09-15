import React from 'react'
import { TrendingUp, User } from 'lucide-react'

const Header = ({ selectedUserId, onUserChange }) => {
  const commonUsers = ['user123', 'user456', 'user789', 'alice', 'bob']

  return (
    <header className="bg-white shadow-sm border-b border-gray-200">
      <div className="container mx-auto px-4 py-4">
        <div className="flex items-center justify-between">
          <div className="flex items-center space-x-3">
            <div className="flex items-center justify-center w-10 h-10 bg-primary-600 rounded-lg">
              <TrendingUp className="w-6 h-6 text-white" />
            </div>
            <div>
              <h1 className="text-2xl font-bold text-gray-900">Stocky</h1>
              <p className="text-sm text-gray-600">Stock Rewards Management</p>
            </div>
          </div>
          
          <div className="flex items-center space-x-4">
            <div className="flex items-center space-x-2">
              <User className="w-4 h-4 text-gray-500" />
              <select
                value={selectedUserId}
                onChange={(e) => onUserChange(e.target.value)}
                className="input-field min-w-32"
              >
                {commonUsers.map(userId => (
                  <option key={userId} value={userId}>
                    {userId}
                  </option>
                ))}
              </select>
            </div>
          </div>
        </div>
      </div>
    </header>
  )
}

export default Header