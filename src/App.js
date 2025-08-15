import React, { useState, useEffect, useMemo } from 'react';
import { BrowserRouter as Router, Routes, Route } from 'react-router-dom';
import Sidebar from './components/ui/Sidebar';
import Header from './components/ui/Header';
import Dashboard from './pages/Dashboard';
import Marketplace from './pages/Marketplace';
import Watchlist from './pages/Watchlist';
import Portfolio from './pages/Portfolio';
import Profile from './pages/Profile';
import OrderList from './pages/OrderList';
import PlaceOrderForm from './pages/PlaceOrderForm';
import MarketOverview from './components/features/MarketOverview';
import TopPerformersPage from './pages/TopPerformersPage';
import './styles/global/App.css';
import { createTheme, ThemeProvider, CssBaseline } from '@mui/material';

function App() {
  const [sidebarOpen, setSidebarOpen] = useState(true);
  // theme state no longer used; fixed to light theme

  useEffect(() => {
    const root = document.documentElement;
    root.style.setProperty('--bg-primary', '#ffffff');
    root.style.setProperty('--bg-secondary', '#f8f9fa');
    root.style.setProperty('--bg-tertiary', '#e9ecef');
    root.style.setProperty('--text-primary', '#212529');
    root.style.setProperty('--text-secondary', '#6c757d');
    root.style.setProperty('--border', '#dee2e6');
    root.style.setProperty('--accent', '#007bff');
  }, []);

  // MUI theme
  const muiTheme = useMemo(() => createTheme({
    palette: {
      mode: 'light',
      primary: { main: '#1976d2' },
      success: { main: '#2e7d32' },
      error: { main: '#d32f2f' }
    },
    shape: { borderRadius: 12 },
    typography: { fontFamily: 'Roboto, Inter, -apple-system, BlinkMacSystemFont, "Segoe UI", sans-serif' }
  }), []);

  return (
    <ThemeProvider theme={muiTheme}>
      <CssBaseline />
      <Router>
        <div className={`app ${sidebarOpen ? 'sidebar-open' : 'sidebar-closed'}`}>
          <Sidebar isOpen={sidebarOpen} setIsOpen={setSidebarOpen} />
          <div className="main-content">
            <Header sidebarOpen={sidebarOpen} setSidebarOpen={setSidebarOpen} />
            <div className="content-area">
              <Routes>
                <Route path="/" element={<Dashboard />} />
                <Route path="/marketplace" element={<Marketplace />} />
                <Route path="/portfolio" element={<Portfolio />} />
                <Route path="/profile" element={<Profile />} />
                <Route path="/watchlist" element={<Watchlist />} />
                <Route path="/orders" element={<OrderList />} />
                <Route path="/trade" element={<PlaceOrderForm />} />
                <Route path="/market" element={<MarketOverview />} />
                <Route path="/top-performers" element={<TopPerformersPage />} />
              </Routes>
            </div>
          </div>
        </div>
      </Router>
    </ThemeProvider>
  );
}

export default App;