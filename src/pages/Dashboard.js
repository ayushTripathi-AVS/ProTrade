// src/pages/Dashboard.js
import React, { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { FontAwesomeIcon } from '@fortawesome/react-fontawesome';
import { 
  faChartLine, 
  faArrowUp, 
  faArrowDown, 
  faDollarSign,
  faArrowTrendUp, 
  faEye,
  faClock,
  faCheckCircle,
  faExclamationTriangle
} from '@fortawesome/free-solid-svg-icons';
import API from '../services/api';
import '../styles/components/Dashboard.css';

const Dashboard = () => {
  const navigate = useNavigate();
  const [topStocks, setTopStocks] = useState([]);
  const [recentOrders, setRecentOrders] = useState([]);
  const [loading, setLoading] = useState(true);
  const [portfolioStats, setPortfolioStats] = useState({
    totalValue: 0,
    dailyChange: 0,
    dailyChangePercent: 0,
    totalStocks: 0,
    watchlistCount: 0,
    cashBalance: 0
  });

  // Auto-refresh interval for live data
  const REFRESH_INTERVAL = 5000; // 5 seconds

  const fetchDashboardData = async () => {
    try {
      // Fetch watchlist (all tracked stocks) for display counts
      const watchlistResponse = await API.get('/stock/watchlist');
      const watchlistStocks = watchlistResponse.data || [];

      // Fetch stocks data (user-held stocks) for performance
      const stocksResponse = await API.get('/stock');
      const stocks = stocksResponse.data || [];
      
      // Calculate price changes for top performers
      const stocksWithChanges = stocks.map(stock => {
        const currentPrice = stock.currentPrice || 0;
        const previousClose = stock.previousClose || currentPrice;
        const priceChange = previousClose > 0 ? ((currentPrice - previousClose) / previousClose) * 100 : 0;
        
        return {
          ...stock,
          priceChange: priceChange
        };
      });
      
      // Sort by price change for top performers (top 3)
      const topPerformers = stocksWithChanges
        .sort((a, b) => (b.priceChange) - (a.priceChange))
        .slice(0, 3);
      
      // Fetch recent orders
      const ordersResponse = await API.get('/order');
      const orders = (ordersResponse.data || [])
        .sort((a, b) => new Date(b.orderDate || 0) - new Date(a.orderDate || 0))
        .slice(0, 5);
      
      // Fetch portfolio data
      try {
        const portfolioResponse = await API.get('/portfolio');
        const portfolio = portfolioResponse.data;
        
          setPortfolioStats({
            totalValue: portfolio.totalValue || 0,
            dailyChange: portfolio.dailyGain || 0,
            dailyChangePercent: portfolio.dailyGainPercent || 0,
            totalStocks: portfolio.totalStocks || stocks.length,
            watchlistCount: watchlistStocks.length,
            cashBalance: portfolio.cashBalance || 0
          });
      } catch (portfolioError) {
        // console.debug('Portfolio endpoint failed, using fallback calculation');
        // Fallback calculation if portfolio endpoint fails
        const totalValue = stocks.reduce((sum, stock) => {
          return sum + ((stock.currentPrice || 0) * (stock.volume || 0));
        }, 0);
        
        const previousTotal = stocks.reduce((sum, stock) => {
          return sum + ((stock.previousClose || stock.currentPrice || 0) * (stock.volume || 0));
        }, 0);
        
        const dailyChange = totalValue - previousTotal;
        const dailyChangePercent = previousTotal > 0 ? (dailyChange / previousTotal) * 100 : 0;
        
        setPortfolioStats({
          totalValue,
          dailyChange,
          dailyChangePercent,
          totalStocks: stocks.length,
          watchlistCount: watchlistStocks.length,
          cashBalance: 0
        });
      }
      
      setTopStocks(topPerformers);
      setRecentOrders(orders);
    } catch (error) {
      console.error('Error fetching dashboard data:', error);
      // Set empty arrays on error
      setTopStocks([]);
      setRecentOrders([]);
    } finally {
      setLoading(false);
    }
  };

  // Set up auto-refresh for live data
  useEffect(() => {
    fetchDashboardData(); // Initial load
    
    // Set up interval for automatic updates
    const interval = setInterval(() => {
      fetchDashboardData();
    }, REFRESH_INTERVAL);

    // Cleanup interval on component unmount
    return () => clearInterval(interval);
  }, []);

  const formatCurrency = (amount) => {
    return new Intl.NumberFormat('en-US', {
      style: 'currency',
      currency: 'USD',
      minimumFractionDigits: 0,
      maximumFractionDigits: 0
    }).format(amount);
  };

  const formatPercentage = (value) => {
    return `${value >= 0 ? '+' : ''}${value.toFixed(2)}%`;
  };

  const getStatusIcon = (status) => {
    switch (status?.toLowerCase()) {
      case 'completed':
        return <FontAwesomeIcon icon={faCheckCircle} className="status-icon completed" />;
      case 'pending':
        return <FontAwesomeIcon icon={faClock} className="status-icon pending" />;
      case 'failed':
        return <FontAwesomeIcon icon={faExclamationTriangle} className="status-icon failed" />;
      default:
        return <FontAwesomeIcon icon={faClock} className="status-icon pending" />;
    }
  };

  if (loading) {
    return (
      <div className="dashboard">
        <div className="loading-container">
          <div className="loading-spinner"></div>
          <p>Loading your dashboard...</p>
        </div>
      </div>
    );
  }

  return (
    <div className="dashboard">
      {/* Header Section */}
      <div className="dashboard-header">
        <div className="header-content">
          <div className="welcome-section">
            <h1>Welcome back!</h1>
            <p>Here's your live market overview</p>
          </div>
          <div className="live-indicator">
            <div className="live-dot"></div>
            <span>Live Data</span>
          </div>
        </div>
      </div>

      {/* Portfolio Overview Cards */}
      <div className="portfolio-overview">
        <div className="overview-card primary">
          <div className="card-icon">
            <FontAwesomeIcon icon={faDollarSign} />
          </div>
          <div className="card-content">
            <h3>Portfolio Value</h3>
            <div className="value">{formatCurrency(portfolioStats.totalValue)}</div>
            <div className={`change ${portfolioStats.dailyChange >= 0 ? 'positive' : 'negative'}`}>
              <FontAwesomeIcon icon={portfolioStats.dailyChange >= 0 ? faArrowUp : faArrowDown} />
              {formatCurrency(portfolioStats.dailyChange)} ({formatPercentage(portfolioStats.dailyChangePercent)})
            </div>
          </div>
        </div>

        <div className="overview-card">
          <div className="card-icon">
            <FontAwesomeIcon icon={faDollarSign} />
          </div>
          <div className="card-content">
            <h3>Cash Balance</h3>
            <div className="value">{formatCurrency(portfolioStats.cashBalance)}</div>
            <div className="change">USD</div>
          </div>
        </div>

        <div className="overview-card">
          <div className="card-icon">
            <FontAwesomeIcon icon={faChartLine} />
          </div>
          <div className="card-content">
            <h3>Active Positions</h3>
            <div className="value">{portfolioStats.totalStocks}</div>
            <div className="change">Stocks held</div>
          </div>
        </div>

        <div className="overview-card">
          <div className="card-icon">
            <FontAwesomeIcon icon={faEye} />
          </div>
          <div className="card-content">
            <h3>Watchlist</h3>
            <div className="value">{portfolioStats.watchlistCount}</div>
            <div className="change">Tracked stocks</div>
          </div>
        </div>

        <div className="overview-card">
          <div className="card-icon">
            <FontAwesomeIcon icon={faArrowTrendUp} />
          </div>
          <div className="card-content">
            <h3>Market Status</h3>
            <div className="value">Open</div>
            <div className="change positive">Live trading</div>
          </div>
        </div>
      </div>

      {/* Main Content Grid */}
      <div className="dashboard-content">
        {/* Top Performers Section */}
        <div className="content-section">
          <div className="section-header">
            <h2>Top Performers</h2>
            <button className="view-all-btn" onClick={() => navigate('/top-performers')}>View All</button>
          </div>
          <div className="stocks-grid">
            {topStocks.length > 0 ? (
              topStocks.map((stock) => (
                <div key={stock.stockId} className="stock-card">
                  <div className="stock-header">
                    <div className="stock-symbol">{stock.tickerSymbol || 'N/A'}</div>
                    <div className={`stock-change ${(stock.priceChange || 0) >= 0 ? 'positive' : 'negative'}`}>
                      <FontAwesomeIcon icon={(stock.priceChange || 0) >= 0 ? faArrowUp : faArrowDown} />
                      {Math.abs(stock.priceChange || 0).toFixed(2)}%
                    </div>
                  </div>
                  <div className="stock-name">{stock.companyName || 'Unknown Company'}</div>
                  <div className="stock-price">${(stock.currentPrice || 0).toFixed(2)}</div>
                  <div className="stock-volume">
                    Vol: {(stock.volume || 0).toLocaleString()}
                        </div>
                        </div>
              ))
            ) : (
              <div className="empty-state">
                <FontAwesomeIcon icon={faChartLine} />
                <h3>No stocks yet</h3>
                <p>Your top performing stocks will appear here once you place orders</p>
                        </div>
            )}
          </div>
        </div>

        {/* Recent Activity Section */}
        <div className="content-section">
          <div className="section-header">
            <h2>Order History</h2>
            <button className="view-all-btn" onClick={() => navigate('/orders')}>View All</button>
          </div>
          <div className="activity-list">
            {recentOrders.length > 0 ? (
              recentOrders.map((order) => (
                <div key={order.orderId} className="activity-item">
                  <div className="activity-icon">
                    {getStatusIcon(order.status)}
                  </div>
                  <div className="activity-content">
                    <div className="activity-title">
                      {order.orderType || 'N/A'} {order.quantity || 0} shares of {order.tickerSymbol || 'N/A'}
                    </div>
                    <div className="activity-meta">
                      <span className="activity-time">
                        {order.orderDate ? new Date(order.orderDate).toLocaleDateString() : 'N/A'}
                      </span>
                      <span className={`activity-status ${(order.status || '').toLowerCase()}`}>
                        {order.status || 'PENDING'}
                      </span>
                    </div>
                  </div>
                  <div className="activity-amount">
                    ${((order.price || 0) * (order.quantity || 0)).toFixed(2)}
                  </div>
                </div>
              ))
            ) : (
              <div className="empty-state">
                <FontAwesomeIcon icon={faChartLine} />
                <h3>No recent activity</h3>
                <p>Your recent orders and trades will appear here</p>
              </div>
            )}
          </div>
        </div>
      </div>

      {/* Quick Actions removed per requirements */}
    </div>
  );
};

export default Dashboard;
