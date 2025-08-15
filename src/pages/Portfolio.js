import React, { useState, useEffect } from 'react';
import { FontAwesomeIcon } from '@fortawesome/react-fontawesome';
import { 
  faDollarSign, 
  faArrowUp, 
  faArrowDown,
  faChartLine,
  faEye
} from '@fortawesome/free-solid-svg-icons';
import { useNavigate } from 'react-router-dom';
import API from '../services/api';
import '../styles/components/Portfolio.css';

const Portfolio = () => {
  const [portfolioData, setPortfolioData] = useState({
    totalValue: 0,
    totalInvested: 0,
    totalGain: 0,
    totalGainPercent: 0,
    dailyGain: 0,
    dailyGainPercent: 0,
    totalStocks: 0
  });
  const [holdings, setHoldings] = useState([]);
  const [loading, setLoading] = useState(true);
  // Removed inline sell state; trading handled via central Place Order page
  const [search, setSearch] = useState('');
  const navigate = useNavigate();

  // Auto-refresh interval for live data
  const REFRESH_INTERVAL = 5000; // 5 seconds

  const fetchPortfolioData = async () => {
    try {
      // console.debug('Fetching portfolio data...');
      
      // Fetch portfolio summary data
      const portfolioResponse = await API.get('/portfolio');
      const portfolio = portfolioResponse.data;
      // console.debug('Portfolio data received:', portfolio);
      
      // Fetch holdings data
      const holdingsResponse = await API.get('/portfolio/holdings');
      const holdingsData = (holdingsResponse.data || []).filter(h => (h.shares || 0) > 0);
      // console.debug('Holdings data received:', holdingsData);
      
      setPortfolioData({
        totalValue: portfolio.totalValue || 0,
        totalInvested: portfolio.totalInvested || 0,
        totalGain: portfolio.totalGain || 0,
        totalGainPercent: portfolio.totalGainPercent || 0,
        dailyGain: portfolio.dailyGain || 0,
        dailyGainPercent: portfolio.dailyGainPercent || 0,
        totalStocks: portfolio.totalStocks || 0
      });
      
      setHoldings(holdingsData);
    } catch (error) {
      console.error('Error fetching portfolio data:', error);
      // Fallback to stocks data if portfolio endpoint fails
      try {
        // console.debug('Falling back to stocks data...');
        const stocksResponse = await API.get('/stock');
        const stocks = (stocksResponse.data || []).filter(s => (s.volume || 0) > 0);
        // console.debug('Stocks data received:', stocks);
        
        // Calculate basic portfolio metrics from stocks
        const totalValue = stocks.reduce((sum, stock) => {
          return sum + ((stock.currentPrice || 0) * (stock.volume || 0));
        }, 0);
        
        const totalInvested = stocks.reduce((sum, stock) => {
          return sum + ((stock.previousClose || stock.currentPrice || 0) * (stock.volume || 0));
        }, 0);
        
        const totalGain = totalValue - totalInvested;
        const totalGainPercent = totalInvested > 0 ? (totalGain / totalInvested) * 100 : 0;
        
        setPortfolioData({
          totalValue,
          totalInvested,
          totalGain,
          totalGainPercent,
          dailyGain: totalGain,
          dailyGainPercent: totalGainPercent,
          totalStocks: stocks.length
        });
        
        // Create holdings from stocks
        const holdingsData = stocks.map(stock => ({
          stockId: stock.stockId,
          symbol: stock.tickerSymbol,
          companyName: stock.companyName,
          shares: stock.volume || 0,
          avgPrice: stock.previousClose || stock.currentPrice || 0,
          currentPrice: stock.currentPrice || 0,
          marketValue: (stock.currentPrice || 0) * (stock.volume || 0),
          gainLoss: ((stock.currentPrice || 0) - (stock.previousClose || stock.currentPrice || 0)) * (stock.volume || 0),
          gainLossPercent: stock.previousClose ? ((stock.currentPrice - stock.previousClose) / stock.previousClose) * 100 : 0
        }));
        
        setHoldings(holdingsData);
      } catch (fallbackError) {
        console.error('Fallback error:', fallbackError);
      }
    } finally {
      setLoading(false);
    }
  };

  // Set up auto-refresh for live data
  useEffect(() => {
    fetchPortfolioData(); // Initial load
    
    // Set up interval for automatic updates
    const interval = setInterval(() => {
      fetchPortfolioData();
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

  if (loading) {
    return (
      <div className="portfolio">
        <div className="loading">Loading portfolio...</div>
      </div>
    );
  }

  return (
    <div className="portfolio">
      <div className="portfolio-header">
        <h1>Portfolio</h1>
        <div className="live-indicator">
          <div className="live-dot"></div>
          <span>Live Data</span>
        </div>
      </div>

      {/* Portfolio Summary */}
      <div className="portfolio-summary">
        <div className="summary-card primary">
          <div className="card-icon">
            <FontAwesomeIcon icon={faDollarSign} />
          </div>
          <div className="card-content">
            <h3>Total Portfolio Value</h3>
            <div className="value">{formatCurrency(portfolioData.totalValue)}</div>
            <div className={`change ${portfolioData.totalGain >= 0 ? 'positive' : 'negative'}`}>
              <FontAwesomeIcon icon={portfolioData.totalGain >= 0 ? faArrowUp : faArrowDown} />
              {formatCurrency(portfolioData.totalGain)} ({formatPercentage(portfolioData.totalGainPercent)})
            </div>
          </div>
        </div>

        <div className="summary-card">
          <div className="card-icon">
            <FontAwesomeIcon icon={faChartLine} />
          </div>
          <div className="card-content">
            <h3>Total Invested</h3>
            <div className="value">{formatCurrency(portfolioData.totalInvested)}</div>
            <div className="change">Initial investment</div>
          </div>
        </div>

        <div className="summary-card">
          <div className="card-icon">
            <FontAwesomeIcon icon={faArrowUp} />
          </div>
          <div className="card-content">
            <h3>Today's P&L</h3>
            <div className="value">{formatCurrency(portfolioData.dailyGain)}</div>
            <div className={`change ${portfolioData.dailyGain >= 0 ? 'positive' : 'negative'}`}>
              <FontAwesomeIcon icon={portfolioData.dailyGain >= 0 ? faArrowUp : faArrowDown} />
              {formatPercentage(portfolioData.dailyGainPercent)}
            </div>
          </div>
        </div>

        <div className="summary-card">
          <div className="card-icon">
            <FontAwesomeIcon icon={faEye} />
          </div>
          <div className="card-content">
            <h3>Holdings</h3>
            <div className="value">{portfolioData.totalStocks}</div>
            <div className="change">Active positions</div>
          </div>
        </div>
      </div>

      {/* Holdings Table */}
      <div className="holdings-section">
        <div className="section-header">
          <h2>Holdings & Positions</h2>
          <div className="holdings-controls">
            <input
              type="text"
              className="holdings-search"
              placeholder="Search by symbol or company..."
              value={search}
              onChange={(e) => setSearch(e.target.value)}
            />
            <span className="holdings-count">{holdings.length} positions</span>
          </div>
        </div>
        
        <div className="holdings-table">
          <div className="table-header sticky-header">
            <div className="header-cell">Stock</div>
            <div className="header-cell">Shares</div>
            <div className="header-cell">Avg Price</div>
            <div className="header-cell">Current Price</div>
            <div className="header-cell">Market Value</div>
            <div className="header-cell">Gain/Loss</div>
            <div className="header-cell">Actions</div>
          </div>
          
          <div className="table-body">
            {holdings
              .filter(h =>
                !search || h.symbol?.toLowerCase().includes(search.toLowerCase()) ||
                h.companyName?.toLowerCase().includes(search.toLowerCase())
              )
              .map((holding) => (
              <div key={holding.stockId} className="table-row">
                <div className="cell stock-info">
                  <div className="stock-symbol">{holding.symbol}</div>
                  <div className="stock-name">{holding.companyName}</div>
                </div>
                <div className="cell">{holding.shares.toLocaleString()}</div>
                <div className="cell">{formatCurrency(holding.avgPrice)}</div>
                <div className="cell">{formatCurrency(holding.currentPrice)}</div>
                <div className="cell">{formatCurrency(holding.marketValue)}</div>
                <div className={`cell ${holding.gainLoss >= 0 ? 'positive' : 'negative'}`}>
                  <div className="gain-loss-amount">{formatCurrency(holding.gainLoss)}</div>
                  <div className="gain-loss-percent">{formatPercentage(holding.gainLossPercent)}</div>
                </div>
                <div className="cell actions-cell">
                  <button className="btn btn-sm btn-primary" onClick={() => navigate(`/trade?symbol=${encodeURIComponent(holding.symbol)}&type=BUY`)}>Buy</button>
                  <button className="btn btn-sm btn-danger" onClick={() => navigate(`/trade?symbol=${encodeURIComponent(holding.symbol)}&type=SELL`)}>Sell</button>
                </div>
              </div>
            ))}
          </div>
        </div>

        {holdings.length === 0 && (
          <div className="empty-state">
            <FontAwesomeIcon icon={faChartLine} />
            <h3>No holdings found</h3>
            <p>Your portfolio holdings will appear here</p>
          </div>
        )}
      </div>

      {/* Admin Actions removed per requirements */}
    </div>
  );
};

export default Portfolio;
