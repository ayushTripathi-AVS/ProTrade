import React, { useState, useEffect } from 'react';
import { FontAwesomeIcon } from '@fortawesome/react-fontawesome';
import { 
  faGlobe, 
  faArrowTrendUp, 
  faArrowTrendDown,
  faChartLine,
  faRefresh
} from '@fortawesome/free-solid-svg-icons';
import API from '../../services/api';
import '../../styles/components/MarketOverview.css';

const MarketOverview = () => {
  const [marketData] = useState({
    indices: [
      { symbol: 'S&P 500', value: 4567.89, change: 23.45, changePercent: 0.52 },
      { symbol: 'NASDAQ', value: 14234.56, change: -45.67, changePercent: -0.32 },
      { symbol: 'DOW', value: 34567.89, change: 123.45, changePercent: 0.36 },
      { symbol: 'RUSSELL 2000', value: 1890.12, change: -12.34, changePercent: -0.65 }
    ],
    sectors: [
      { name: 'Technology', change: 1.2, volume: '2.3B' },
      { name: 'Healthcare', change: -0.8, volume: '1.8B' },
      { name: 'Finance', change: 0.5, volume: '1.5B' },
      { name: 'Energy', change: 2.1, volume: '900M' },
      { name: 'Consumer', change: -0.3, volume: '1.2B' }
    ]
  });
  const [topGainers, setTopGainers] = useState([]);
  const [topLosers, setTopLosers] = useState([]);
  const [mostActive, setMostActive] = useState([]);
  const [loading, setLoading] = useState(true);
  const REFRESH_INTERVAL = 15000; // 15 seconds for market overview

  useEffect(() => {
    fetchMarketData();
    const interval = setInterval(() => {
      fetchMarketData();
    }, REFRESH_INTERVAL);
    return () => clearInterval(interval);
  }, []);

  // US market open status (NYSE/NASDAQ): 9:30-16:00 America/New_York, Mon-Fri (DST-aware)
  const isUsMarketOpen = () => {
    const parts = new Intl.DateTimeFormat('en-US', {
      timeZone: 'America/New_York',
      weekday: 'short', hour: '2-digit', minute: '2-digit', hour12: false
    }).formatToParts(new Date());
    const byType = Object.fromEntries(parts.map(p => [p.type, p.value]));
    const weekday = byType.weekday; // Mon, Tue, ...
    if (!weekday || weekday === 'Sat' || weekday === 'Sun') return false;
    const hour = parseInt(byType.hour || '0', 10);
    const minute = parseInt(byType.minute || '0', 10);
    const total = hour * 60 + minute;
    return total >= (9 * 60 + 30) && total <= (16 * 60);
  };

  const fetchMarketData = async () => {
    try {
      setLoading(true);
      const symbolsResponse = await API.get('/stock/symbols');
      const symbols = (symbolsResponse.data || []).filter(Boolean);
      
      if (symbols.length === 0) {
        console.warn('No symbols received from API for market overview.');
        setTopGainers([]);
        setTopLosers([]);
        setMostActive([]);
        setLoading(false);
        return;
      }

      const allStocksData = await Promise.all(symbols.slice(0, 30).map(async (symbol) => {
        try {
          const liveDataResponse = await API.get(`/stock/live/${symbol}`);
          return liveDataResponse.data ? { ...liveDataResponse.data, symbol } : null;
        } catch (error) {
          console.error(`Error fetching live data for ${symbol}:`, error);
          return null;
        }
      }));

      const validStocks = allStocksData.filter(Boolean);

      // Simple simulation for now, to be replaced by actual logic if API supports
      const gainers = validStocks.slice(0, 5).map(stock => ({
        ...stock,
        change: Math.random() * 10 + 2,
        changePercent: Math.random() * 5 + 1
      }));
      
      const losers = validStocks.slice(5, 10).map(stock => ({
        ...stock,
        change: -(Math.random() * 8 + 1),
        changePercent: -(Math.random() * 4 + 0.5)
      }));
      
      const active = validStocks.slice(10, 15).map(stock => ({
        ...stock,
        volume: Math.floor(Math.random() * 1000000) + 500000
      }));

      setTopGainers(gainers);
      setTopLosers(losers);
      setMostActive(active);

    } catch (error) {
      console.error('Error fetching market data:', error);
    } finally {
      setLoading(false);
    }
  };

  const formatCurrency = (amount) => {
    return new Intl.NumberFormat('en-US', {
      style: 'currency',
      currency: 'USD',
      minimumFractionDigits: 2
    }).format(amount);
  };

  const formatPercentage = (value) => {
    return `${value >= 0 ? '+' : ''}${value.toFixed(2)}%`;
  };

  const getChangeClass = (change) => {
    if (change > 0) return 'change-positive';
    if (change < 0) return 'change-negative';
    return 'change-neutral';
  };

  if (loading) {
    return (
      <div className="market-loading">
        <div className="loading">Loading market data...</div>
      </div>
    );
  }

  return (
    <div className="market-overview fade-in">
      {/* Header */}
      <div className="market-header">
        <div className="market-title">
          <h1>Market Overview</h1>
          <p>Real-time market data and trends</p>
        </div>
        <button className="btn btn-primary" onClick={fetchMarketData}>
          <FontAwesomeIcon icon={faRefresh} />
          Refresh
        </button>
        <div className="live-indicator">
          <div className="live-dot"></div>
          <span>{isUsMarketOpen() ? 'Market Open (US)' : 'Market Closed (US)'}</span>
        </div>
      </div>

      {/* Market Indices */}
      <div className="market-indices">
        <h2>Major Indices</h2>
        <div className="indices-grid">
          {marketData.indices.map((index) => (
            <div key={index.symbol} className="index-card">
              <div className="index-header">
                <h3>{index.symbol}</h3>
                <div className={`index-change ${getChangeClass(index.change)}`}>
                  <FontAwesomeIcon icon={index.change >= 0 ? faArrowTrendUp : faArrowTrendDown} />
                </div>
              </div>
              <div className="index-value">{formatCurrency(index.value)}</div>
              <div className={`index-change-details ${getChangeClass(index.change)}`}>
                {formatCurrency(index.change)} ({formatPercentage(index.changePercent)})
              </div>
            </div>
          ))}
        </div>
      </div>

      {/* Market Movers */}
      <div className="market-movers">
        <div className="grid grid-3">
          {/* Top Gainers */}
          <div className="card">
            <div className="card-header">
              <h2>Top Gainers</h2>
              <FontAwesomeIcon icon={faArrowTrendUp} className="header-icon positive" />
            </div>
            <div className="movers-list">
              {topGainers.map((stock, index) => (
                <div key={stock.stockId} className="mover-item">
                  <div className="mover-rank">{index + 1}</div>
                  <div className="mover-info">
                    <div className="mover-symbol">{stock.tickerSymbol}</div>
                    <div className="mover-name">{stock.companyName}</div>
                  </div>
                  <div className="mover-price">{formatCurrency(stock.currentPrice || 0)}</div>
                  <div className="mover-change positive">
                    {formatCurrency(stock.change)} ({formatPercentage(stock.changePercent)})
                  </div>
                </div>
              ))}
            </div>
          </div>

          {/* Top Losers */}
          <div className="card">
            <div className="card-header">
              <h2>Top Losers</h2>
              <FontAwesomeIcon icon={faArrowTrendDown} className="header-icon negative" />
            </div>
            <div className="movers-list">
              {topLosers.map((stock, index) => (
                <div key={stock.stockId} className="mover-item">
                  <div className="mover-rank">{index + 1}</div>
                  <div className="mover-info">
                    <div className="mover-symbol">{stock.tickerSymbol}</div>
                    <div className="mover-name">{stock.companyName}</div>
                  </div>
                  <div className="mover-price">{formatCurrency(stock.currentPrice || 0)}</div>
                  <div className="mover-change negative">
                    {formatCurrency(stock.change)} ({formatPercentage(stock.changePercent)})
                  </div>
                </div>
              ))}
            </div>
          </div>

          {/* Most Active */}
          <div className="card">
            <div className="card-header">
              <h2>Most Active</h2>
              <FontAwesomeIcon icon={faChartLine} className="header-icon" />
            </div>
            <div className="movers-list">
              {mostActive.map((stock, index) => (
                <div key={stock.stockId} className="mover-item">
                  <div className="mover-rank">{index + 1}</div>
                  <div className="mover-info">
                    <div className="mover-symbol">{stock.tickerSymbol}</div>
                    <div className="mover-name">{stock.companyName}</div>
                  </div>
                  <div className="mover-price">{formatCurrency(stock.currentPrice || 0)}</div>
                  <div className="mover-volume">{stock.volume.toLocaleString()}</div>
                </div>
              ))}
            </div>
          </div>
        </div>
      </div>

      {/* Sector Performance */}
      <div className="sector-performance">
        <div className="card">
          <div className="card-header">
            <h2>Sector Performance</h2>
          </div>
          <div className="sectors-grid">
            {marketData.sectors.map((sector) => (
              <div key={sector.name} className="sector-card">
                <div className="sector-header">
                  <h3>{sector.name}</h3>
                  <div className={`sector-change ${getChangeClass(sector.change)}`}>
                    {formatPercentage(sector.change)}
                  </div>
                </div>
                <div className="sector-volume">Volume: {sector.volume}</div>
                <div className="sector-bar">
                  <div 
                    className={`sector-bar-fill ${getChangeClass(sector.change)}`}
                    style={{ width: `${Math.abs(sector.change) * 10}%` }}
                  ></div>
                </div>
              </div>
            ))}
          </div>
        </div>
      </div>

      {/* Market Statistics */}
      <div className="market-stats">
        <div className="grid grid-4">
          <div className="stat-card">
            <div className="stat-icon">
              <FontAwesomeIcon icon={faGlobe} />
            </div>
            <div className="stat-content">
              <h3>Market Cap</h3>
              <div className="stat-value">$45.2T</div>
            </div>
          </div>
          
          <div className="stat-card">
            <div className="stat-icon">
              <FontAwesomeIcon icon={faChartLine} />
            </div>
            <div className="stat-content">
              <h3>Volume</h3>
              <div className="stat-value">8.7B</div>
            </div>
          </div>
          
          <div className="stat-card">
            <div className="stat-icon">
              <FontAwesomeIcon icon={faArrowTrendUp} />
            </div>
            <div className="stat-content">
              <h3>Advancing</h3>
              <div className="stat-value">2,847</div>
            </div>
          </div>
          
          <div className="stat-card">
            <div className="stat-icon">
              <FontAwesomeIcon icon={faArrowTrendDown} />
            </div>
            <div className="stat-content">
              <h3>Declining</h3>
              <div className="stat-value">1,234</div>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
};

export default MarketOverview;
