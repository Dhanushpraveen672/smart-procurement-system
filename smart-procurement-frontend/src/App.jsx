import React, { useState } from 'react';
import { AuthProvider, useAuth } from './context/AuthContext';
import Sidebar from './components/Sidebar';
import Navbar from './components/Navbar';
import LoginPage from './pages/LoginPage';
import DashboardPage from './pages/DashboardPage';
import VendorsPage from './pages/VendorsPage';
import RequisitionsOrdersPage from './pages/RequisitionsOrdersPage';
import VendorEvaluationPage from './pages/VendorEvaluationPage';

const MainContent = () => {
  const { user } = useAuth();
  const [activeTab, setActiveTab] = useState('dashboard');
  const [searchTerm, setSearchTerm] = useState('');

  if (!user) {
    return <LoginPage />;
  }

  const renderActiveView = () => {
    switch (activeTab) {
      case 'dashboard':
        return <DashboardPage setActiveTab={setActiveTab} />;
      case 'vendors':
        return <VendorsPage globalSearch={searchTerm} />;
      case 'requisitions':
        return <RequisitionsOrdersPage />;
      case 'evaluations':
        return <VendorEvaluationPage />;
      default:
        return <DashboardPage setActiveTab={setActiveTab} />;
    }
  };

  return (
    <div className="flex min-h-screen bg-[#F5F3FF]">
      {/* Dark Violet Sidebar #4C1D95 */}
      <Sidebar activeTab={activeTab} setActiveTab={setActiveTab} />

      {/* Main Content Area */}
      <div className="flex-1 flex flex-col min-w-0">
        <Navbar activeTab={activeTab} searchTerm={searchTerm} setSearchTerm={setSearchTerm} />

        <main className="flex-1 p-8 overflow-y-auto">
          {renderActiveView()}
        </main>
      </div>
    </div>
  );
};

function App() {
  return (
    <AuthProvider>
      <MainContent />
    </AuthProvider>
  );
}

export default App;
