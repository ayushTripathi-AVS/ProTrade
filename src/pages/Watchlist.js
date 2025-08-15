import React, { useState, useEffect } from 'react';
import { FontAwesomeIcon } from '@fortawesome/react-fontawesome';
import { 
  faPlus, 
  faArrowUp,
  faArrowDown,
  faEye
} from '@fortawesome/free-solid-svg-icons';
import { useNavigate } from 'react-router-dom';
import API from '../services/api';
import '../styles/components/Watchlist.css';

const Watchlist = () => {
  const [stocks, setStocks] = useState([]);
  const [loading, setLoading] = useState(true);
  const [newStockSymbol, setNewStockSymbol] = useState('');
  // No local trading form
  const [notification, setNotification] = useState(null);
  const navigate = useNavigate();

  // Auto-refresh interval for live data
  const REFRESH_INTERVAL = 5000; // 5 seconds

  const fetchStocks = async () => {
    try {
      // Use full watchlist endpoint so zero-volume tracked stocks also show
      const response = await API.get('/stock/watchlist');
      setStocks(response.data);
    } catch (error) {
      console.error('Error fetching stocks:', error);
    } finally {
      setLoading(false);
    }
  };

  // Set up auto-refresh for live data
  useEffect(() => {
    fetchStocks(); // Initial load
    
    // Set up interval for automatic updates
    const interval = setInterval(() => {
      fetchStocks();
    }, REFRESH_INTERVAL);

    // Cleanup interval on component unmount
    return () => clearInterval(interval);
  }, []);

  const handleAddStock = async () => {
    if (!newStockSymbol.trim()) {
      showNotification('Please enter a stock symbol');
      return;
    }

    try {
      // Add stock to watchlist
      await API.post(`/stock/${newStockSymbol.toUpperCase()}`);
      setNewStockSymbol('');
      fetchStocks();
      showNotification(`${newStockSymbol.toUpperCase()} added to watchlist`);
    } catch (error) {
      showNotification(`Failed to add ${newStockSymbol}: ${error.message}`);
    }
  };

  const handleKeyPress = (e) => {
    if (e.key === 'Enter') {
      handleAddStock();
    }
  };

  //

  //

  const showNotification = (message) => {
    setNotification(message);
    setTimeout(() => setNotification(null), 5000);
  };

  //

  const formatPercentage = (value) => {
    return `${value >= 0 ? '+' : ''}${value.toFixed(2)}%`;
  };

  if (loading) {
    return (
      <div className="watchlist">
        <div className="loading">Loading watchlist...</div>
      </div>
    );
  }

  return (
    <div className="watchlist">
      <div className="watchlist-header">
        <h1>Watchlist</h1>
        <div className="live-indicator">
          <div className="live-dot"></div>
          <span>Live Data</span>
        </div>
      </div>

      <div className="add-stock-section">
        <div className="input-group">
          <input
            type="text"
            placeholder="Enter stock symbol (e.g., AAPL)"
            value={newStockSymbol}
            onChange={(e) => setNewStockSymbol(e.target.value)}
            onKeyPress={handleKeyPress}
            className="stock-input"
          />
          <button onClick={handleAddStock} className="add-btn">
            <FontAwesomeIcon icon={faPlus} />
            Add Stock
          </button>
        </div>
      </div>

      <div className="stocks-grid">
        {stocks.length > 0 ? (
          stocks.map((stock) => (
            <div key={stock.stockId} className="stock-card">
              <div className="stock-header">
                <div className="stock-symbol">{stock.tickerSymbol}</div>
                <div className="stock-actions">
                  <button 
                    className="trade-btn"
                    onClick={() => navigate(`/trade?symbol=${encodeURIComponent(stock.tickerSymbol)}&type=BUY`) }
                    title="Buy this stock"
                  >
                    Buy
                  </button>
                  {(stock.volume || 0) > 0 && (
                    <button 
                      className="trade-btn"
                      onClick={() => navigate(`/trade?symbol=${encodeURIComponent(stock.tickerSymbol)}&type=SELL`) }
                      title="Sell this stock"
                      style={{ marginLeft: 8 }}
                    >
                      Sell
                    </button>
                  )}
                </div>
              </div>
              
              <div className="stock-name">{stock.companyName || 'Unknown Company'}</div>
              
              <div className="stock-price-section">
                <div className="current-price">${(stock.currentPrice || 0).toFixed(2)}</div>
                {stock.previousClose && stock.currentPrice && (
                  <div className={`price-change ${(stock.currentPrice - stock.previousClose) >= 0 ? 'positive' : 'negative'}`}>
                    <FontAwesomeIcon icon={(stock.currentPrice - stock.previousClose) >= 0 ? faArrowUp : faArrowDown} />
                    {formatPercentage(((stock.currentPrice - stock.previousClose) / stock.previousClose) * 100)}
                  </div>
                )}
              </div>
              
              <div className="stock-details">
                <div className="detail-item">
                  <span className="label">Volume:</span>
                  <span className="value">{(stock.volume || 0).toLocaleString()}</span>
                </div>
                <div className="detail-item">
                  <span className="label">Last Updated:</span>
                  <span className="value">
                    {stock.lastUpdated ? new Date(stock.lastUpdated).toLocaleTimeString() : 'N/A'}
                  </span>
                </div>
              </div>
            </div>
          ))
        ) : (
          <div className="empty-state">
            <FontAwesomeIcon icon={faEye} />
            <h3>No stocks in watchlist</h3>
            <p>Add stocks from the Marketplace to start tracking them</p>
          </div>
        )}
      </div>

      {/* Trading Modal removed; using central Place Order page */}

      {/* Notification */}
      {notification && (
        <div className="notification">
          {notification}
        </div>
      )}
    </div>
  );
};

export default Watchlist;
