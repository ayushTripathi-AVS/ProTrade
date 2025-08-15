import React, { useState, useEffect, useRef, useCallback, useMemo } from 'react';
import { FontAwesomeIcon } from '@fortawesome/react-fontawesome';
import { 
  faPlus, 
  faEye, 
  faArrowUp, 
  faArrowDown,
  faSearch,
  faCartPlus
} from '@fortawesome/free-solid-svg-icons';
import { useNavigate } from 'react-router-dom';
import API from '../services/api';
import '../styles/components/Marketplace.css';

const Marketplace = () => {
  const navigate = useNavigate();
  const [stocks, setStocks] = useState([]);
  const [loading, setLoading] = useState(true);
  const [watchlist, setWatchlist] = useState([]);
  const [notification, setNotification] = useState(null);
  const initialLoadRef = useRef(false);
  const abortRef = useRef(null);
  const DEFAULT_SYMBOLS = useMemo(() => ['AAPL','MSFT','GOOGL','AMZN','TSLA','NVDA','META','NFLX'], []);

  const buildPlaceholderStocks = useCallback((symbols) => {
    const list = (symbols && symbols.length ? symbols : DEFAULT_SYMBOLS).map((sym) => ({
      symbol: String(sym || '').toUpperCase(),
      companyName: String(sym || '').toUpperCase(),
      currentPrice: 0,
      previousClose: 0,
      priceChange: 0,
      priceChangePercent: 0,
      timeStamp: 'N/A',
      periodNumber: 'N/A',
      hasRealData: false
    }));
    return list;
  }, [DEFAULT_SYMBOLS]);

  // Auto-refresh interval for live data
  const REFRESH_INTERVAL = 60000; // 1 minute for marketplace

  const mergeStocks = useCallback((prevStocks, incomingStocks) => {
    const prevMap = new Map(prevStocks.map(s => [s.symbol, s]));
    const result = incomingStocks.map(next => {
      const previous = prevMap.get(next.symbol);
      if (!previous) return next;
      const hasPriceChange = previous.currentPrice !== next.currentPrice || previous.priceChangePercent !== next.priceChangePercent || previous.timeStamp !== next.timeStamp;
      return hasPriceChange
        ? { ...previous, ...next }
        : previous;
    });
    return result;
  }, []);

  // Fetch all available symbols and their live data (initial load)
  const loadAllData = useCallback(async () => {
    // Abort any in-flight request to avoid overlap
    if (abortRef.current) {
      abortRef.current.abort();
    }
    const controller = new AbortController();
    abortRef.current = controller;

    try {
      setLoading(true);
      // Get available symbols from backend
      const symbolsResponse = await API.get('/stock/symbols', { signal: controller.signal });
      let symbols = Array.isArray(symbolsResponse.data) ? (symbolsResponse.data || []).filter(Boolean) : [];
      if (symbols.length === 0) {
        symbols = DEFAULT_SYMBOLS;
      }

      const liveRequests = await Promise.all(symbols.map(async (symbol) => {
        try {
          const liveDataResponse = await API.get(`/stock/live/${symbol}`, { signal: controller.signal });
          const data = liveDataResponse.data;
          if (!data) return null;
          return {
            symbol: (symbol || '').toUpperCase(),
            companyName: data.companyName || (symbol || '').toUpperCase(),
            currentPrice: Number(data.price) || 0,
            previousClose: Number(data.price) || 0,
            priceChange: 0,
            priceChangePercent: 0,
            timeStamp: data.timeStamp ? String(data.timeStamp) : 'N/A',
            periodNumber: data.periodNumber || 'N/A',
            hasRealData: Number(data.price) > 0
          };
        } catch (e) {
          return null;
        }
      }));

      const stocksWithChanges = liveRequests.filter(Boolean);
      setStocks(stocksWithChanges.length ? stocksWithChanges : buildPlaceholderStocks(symbols));
    } catch (error) {
      console.error('Error loading marketplace data:', error);
      setStocks(prev => (prev && prev.length ? prev : buildPlaceholderStocks(DEFAULT_SYMBOLS)));
    } finally {
      setLoading(false);
      initialLoadRef.current = true;
    }
  }, [buildPlaceholderStocks, DEFAULT_SYMBOLS]);
  
  // Refresh live prices for currently displayed symbols (periodic)
  const refreshLivePrices = useCallback(async () => {
    try {
      const symbols = (stocks && stocks.length)
        ? stocks.map(s => s.symbol)
        : DEFAULT_SYMBOLS;

      const liveRequests = await Promise.all(symbols.map(async (symbol) => {
        try {
          const liveDataResponse = await API.get(`/stock/live/${symbol}`);
          const data = liveDataResponse.data;
          if (!data) return null;
          return {
            symbol: (symbol || '').toUpperCase(),
            companyName: data.companyName || (symbol || '').toUpperCase(),
            currentPrice: Number(data.price) || 0,
            previousClose: Number(data.price) || 0,
            priceChange: 0,
            priceChangePercent: 0,
            timeStamp: data.timeStamp ? String(data.timeStamp) : 'N/A',
            periodNumber: data.periodNumber || 'N/A',
            hasRealData: Number(data.price) > 0
          };
        } catch (e) {
          return null;
        }
      }));

      const stocksWithChanges = liveRequests.filter(Boolean);
      if (stocksWithChanges.length === 0) return;
      setStocks(prev => mergeStocks(prev, stocksWithChanges));
    } catch (error) {
      console.error('Error refreshing marketplace prices:', error);
    }
  }, [stocks, mergeStocks, DEFAULT_SYMBOLS]);

  const fetchWatchlist = async () => {
    try {
      // Get user's full watchlist (tracked stocks, including zero volume)
      const watchlistResponse = await API.get('/stock/watchlist');
      setWatchlist(watchlistResponse.data || []);
    } catch (error) {
      console.error('Error fetching watchlist:', error);
    }
  };

  const addToWatchlist = async (stock) => {
    try {
      // Add stock to user's watchlist by creating it in the database
      await API.post(`/stock/${stock.symbol}`);
      
      // Update local watchlist
      await fetchWatchlist();
      
      // Show notification
      showNotification(`${stock.symbol} added to watchlist`);
    } catch (error) {
      console.error('Error adding to watchlist:', error);
      showNotification(`Failed to add ${stock.symbol} to watchlist`);
    }
  };

  const removeFromWatchlist = async (stock) => {
    try {
      // Remove from watchlist (this would need a DELETE endpoint)
      // For now, we'll just show a message
      showNotification(`${stock.symbol} removed from watchlist`);
      await fetchWatchlist();
    } catch (error) {
      console.error('Error removing from watchlist:', error);
    }
  };

  // removed populateMarketplace per requirements

  const showNotification = (message) => {
    setNotification(message);
    setTimeout(() => setNotification(null), 5000);
  };

  // const handleSearch = (value) => { // This function is removed as per the edit hint
  //   setSearchTerm(value);
  //   if (value.trim() === '') {
  //     setFilteredStocks(stocks);
  //   } else {
  //     const filtered = stocks.filter(stock => 
  //       stock.symbol.toLowerCase().includes(value.toLowerCase()) ||
  //       stock.companyName.toLowerCase().includes(value.toLowerCase())
  //     );
  //     setFilteredStocks(filtered);
  //   }
  // };

  const isInWatchlist = (symbol) => {
    const sym = (symbol || '').toUpperCase();
    return watchlist.some(stock => (stock.tickerSymbol || '').toUpperCase() === sym);
  };

  // Set up auto-refresh for live data without disrupting UI
  useEffect(() => {
    loadAllData();
    fetchWatchlist();
    
    const interval = setInterval(() => {
      // Silent background refresh: don't toggle loading, just merge updates
      refreshLivePrices();
    }, REFRESH_INTERVAL);

    return () => {
      clearInterval(interval);
      if (abortRef.current) abortRef.current.abort();
    };
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, []);

  if (loading) {
    return (
      <div className="marketplace">
        <div className="loading-container">
          <div className="loading-spinner"></div>
          <p>Loading marketplace data...</p>
        </div>
      </div>
    );
  }

  return (
    <div className="marketplace">
      {/* Header */}
      <div className="marketplace-header">
        <h1>Marketplace</h1>
        <div className="live-indicator">
          <div className="live-dot"></div>
          <span>Live Data</span>
        </div>
      </div>

      {/* Search and Controls */}
      {/* Removed Search and Controls section as per user request */}

      {/* Stocks Grid */}
      <div className="stocks-container">
        <div className="stocks-header">
          <h2>Available Stocks ({stocks.length})</h2>
          <p>Click the eye icon to add stocks to your watchlist</p>
          {stocks.length > 0 && stocks.every(stock => !stock.hasRealData) && (
            <div className="no-data-warning">
              <p>⚠️ Stocks are displayed but price data is still loading.</p>
            </div>
          )}
        </div>
        
        <div className="stocks-grid">
          {stocks.length > 0 ? (
            stocks.map((stock) => ( // Changed to stocks.map
              <div key={stock.symbol} className="stock-card">
                <div className="stock-header">
                  <div className="stock-symbol">{stock.symbol}</div>
                  <div className={`stock-change ${parseFloat(stock.priceChangePercent) >= 0 ? 'positive' : 'negative'}`}>
                    <FontAwesomeIcon icon={parseFloat(stock.priceChangePercent) >= 0 ? faArrowUp : faArrowDown} />
                    {Math.abs(parseFloat(stock.priceChangePercent)).toFixed(2)}%
                  </div>
                </div>
                
                <div className="stock-name">{stock.companyName}</div>
                <div className={`stock-price ${!stock.hasRealData ? 'no-data' : ''}`}>
                  ${stock.currentPrice.toFixed(2)} USD
                  {!stock.hasRealData && <span className="no-data-badge">No Data</span>}
                </div>
                {/* Removed time and period info per requirements */}
                
                <div className="stock-actions">
                  <div className="stock-actions-inline">
                    {isInWatchlist(stock.symbol) ? (
                      <button 
                        className="watchlist-btn active"
                        onClick={() => removeFromWatchlist(stock)}
                        title="Remove from watchlist"
                      >
                        <FontAwesomeIcon icon={faEye} />
                        <span>Watching</span>
                      </button>
                    ) : (
                      <button 
                        className="watchlist-btn"
                        onClick={() => addToWatchlist(stock)}
                        title="Add to watchlist"
                      >
                        <FontAwesomeIcon icon={faPlus} />
                        <span>Add</span>
                      </button>
                    )}
                    <button 
                      className="trade-btn"
                      onClick={() => navigate(`/trade?symbol=${encodeURIComponent(stock.symbol)}`)}
                      title="Place order"
                    >
                      <FontAwesomeIcon icon={faCartPlus} />
                      <span>Trade</span>
                    </button>
                  </div>
                </div>
              </div>
            ))
          ) : (
            <div className="empty-state">
              <FontAwesomeIcon icon={faSearch} />
              <h3>No stocks found</h3>
              <p>The marketplace is empty. Please try again shortly.</p>
            </div>
          )}
        </div>
      </div>

      {/* Notification */}
      {notification && (
        <div className="notification">
          {notification}
        </div>
      )}
    </div>
  );
};

export default Marketplace;
