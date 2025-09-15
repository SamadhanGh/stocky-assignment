import React, { useState } from 'react'
import { Tabs, TabsContent, TabsList, TabsTrigger } from './components/ui/Tabs'
import Dashboard from './components/Dashboard'
import RewardForm from './components/RewardForm'
import Portfolio from './components/Portfolio'
import HistoricalChart from './components/HistoricalChart'
import Header from './components/Header'
import { TrendingUp, Gift, PieChart, BarChart3 } from 'lucide-react'

function App() {
  const [activeTab, setActiveTab] = useState('dashboard')
  const [selectedUserId, setSelectedUserId] = useState('user123')

  return (
    <div className="min-h-screen bg-gradient-to-br from-gray-50 to-gray-100">
      <Header 
        selectedUserId={selectedUserId} 
        onUserChange={setSelectedUserId} 
      />
      
      <main className="container mx-auto px-4 py-8">
        <div className="max-w-7xl mx-auto">
          <Tabs value={activeTab} onValueChange={setActiveTab} className="space-y-6">
            <TabsList className="grid w-full grid-cols-4 lg:w-auto lg:grid-cols-4">
              <TabsTrigger value="dashboard" className="flex items-center gap-2">
                <TrendingUp className="w-4 h-4" />
                <span className="hidden sm:inline">Dashboard</span>
              </TabsTrigger>
              <TabsTrigger value="reward" className="flex items-center gap-2">
                <Gift className="w-4 h-4" />
                <span className="hidden sm:inline">Add Reward</span>
              </TabsTrigger>
              <TabsTrigger value="portfolio" className="flex items-center gap-2">
                <PieChart className="w-4 h-4" />
                <span className="hidden sm:inline">Portfolio</span>
              </TabsTrigger>
              <TabsTrigger value="historical" className="flex items-center gap-2">
                <BarChart3 className="w-4 h-4" />
                <span className="hidden sm:inline">Historical</span>
              </TabsTrigger>
            </TabsList>

            <TabsContent value="dashboard" className="animate-fade-in">
              <Dashboard userId={selectedUserId} />
            </TabsContent>

            <TabsContent value="reward" className="animate-fade-in">
              <RewardForm />
            </TabsContent>

            <TabsContent value="portfolio" className="animate-fade-in">
              <Portfolio userId={selectedUserId} />
            </TabsContent>

            <TabsContent value="historical" className="animate-fade-in">
              <HistoricalChart userId={selectedUserId} />
            </TabsContent>
          </Tabs>
        </div>
      </main>
    </div>
  )
}

export default App