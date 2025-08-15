// src/components/StockList.js
import React, { useEffect, useState } from 'react';
import API from '../../services/api';
import '../../styles/components/StockList.css';
import { FontAwesomeIcon } from '@fortawesome/react-fontawesome';
import { faSearch, faRefresh, faChartLine } from '@fortawesome/free-solid-svg-icons';

const StockList = () => {
  const [stocks, setStocks] = useState([]);
  const [currentPage, setCurrentPage] = useState(1);
  const [searchQuery, setSearchQuery] = useState('');
  const [loading, setLoading] = useState(false);
  const [refreshing, setRefreshing] = useState(false);
  const stocksPerPage = 10;

  const fetchStocks = async () => {
    setLoading(true);
    try {
      const response = await API.get('/stock');
      setStocks(response.data);
    } catch (error) {
      console.error('Error fetching stocks', error);
    } finally {
      setLoading(false);
    }
  };

  const refreshPrices = async () => {
    setRefreshing(true);
    try {
      // Refresh prices for all stocks
      const updatedStocks = await Promise.all(
        stocks.map(async (stock) => {
          try {
            const response = await API.get(`/stock/live/${stock.tickerSymbol}`);
            const live = response.data;
            if (!live) return stock;
            return {
              ...stock,
              previousClose: stock.currentPrice,
              currentPrice: live.price
            };
          } catch (error) {
            return stock; // Return original stock if refresh fails
          }
        })
      );
      setStocks(updatedStocks);
    } catch (error) {
      console.error('Error refreshing prices', error);
    } finally {
      setRefreshing(false);
    }
  };

  useEffect(() => {
    fetchStocks();
  }, []);

  const filteredStocks = stocks.filter(stock =>
    stock.tickerSymbol.toLowerCase().includes(searchQuery.toLowerCase()) ||
    stock.companyName.toLowerCase().includes(searchQuery.toLowerCase())
  );

  const totalPages = Math.ceil(filteredStocks.length / stocksPerPage);

  const handlePrev = () => {
    if (currentPage > 1) setCurrentPage(currentPage => currentPage - 1);
  };

  const handleNext = () => {
    if (currentPage < totalPages) setCurrentPage(currentPage => currentPage + 1);
  };

  const indexOfLast = currentPage * stocksPerPage;
  const indexOfFirst = indexOfLast - stocksPerPage;
  const currentStocks = filteredStocks.slice(indexOfFirst, indexOfLast);

  const formatPrice = (price) => {
    if (!price) return 'N/A';
    return `$${parseFloat(price).toFixed(2)}`;
  };

  const formatDateTime = (dateTime) => {
    if (!dateTime) return 'N/A';
    return new Date(dateTime).toLocaleString();
  };

  const getPriceChange = (currentPrice, previousClose) => {
    if (!currentPrice || !previousClose) return null;
    const change = currentPrice - previousClose;
    const percentChange = (change / previousClose) * 100;
    return { change, percentChange };
  };

  return (
    <div className="stock-list">
      <div className="stock-list-header">
        <h2>Live Market Data</h2>
        <button 
          className="refresh-button" 
          onClick={refreshPrices}
          disabled={refreshing}
        >
          <FontAwesomeIcon icon={faRefresh} spin={refreshing} />
          {refreshing ? ' Refreshing...' : ' Refresh Prices'}
        </button>
      </div>

      <div className="search-container">
        <FontAwesomeIcon icon={faSearch} className="search-icon" />
        <input
          type="text"
          placeholder="Search by Ticker Symbol or Company Name"
          value={searchQuery}
          onChange={e => {
            setSearchQuery(e.target.value);
            setCurrentPage(1);
          }}
          className="search-input"
        />
      </div>
        
      {loading ? (
        <div className="loading">Loading stocks...</div>
      ) : (
        <table>
          <thead>
            <tr>
              <th>Symbol</th>
              <th>Company</th>
              <th>Current Price</th>
              <th>Change</th>
              <th>Volume</th>
              <th>Last Updated</th>
              <th>Actions</th>
            </tr>
          </thead>
          <tbody>
            {currentStocks.map(stock => {
              const priceChange = getPriceChange(stock.currentPrice, stock.previousClose);
              return (
                <tr key={stock.stockId}>
                  <td className="symbol-cell">
                    <strong>{stock.tickerSymbol}</strong>
                  </td>
                  <td>{stock.companyName}</td>
                  <td className="price-cell">
                    {formatPrice(stock.currentPrice)}
                  </td>
                  <td className={`change-cell ${priceChange ? (priceChange.change >= 0 ? 'positive' : 'negative') : ''}`}>
                    {priceChange ? (
                      <>
                        {priceChange.change >= 0 ? '+' : ''}{formatPrice(priceChange.change)}
                        <br />
                        <small>({priceChange.percentChange >= 0 ? '+' : ''}{priceChange.percentChange.toFixed(2)}%)</small>
                      </>
                    ) : 'N/A'}
                  </td>
                  <td>{stock.volume ? stock.volume.toLocaleString() : 'N/A'}</td>
                  <td>{formatDateTime(stock.lastUpdated)}</td>
                  <td>
                    <button 
                      className="chart-button"
                      onClick={() => window.open(`/stock/${stock.tickerSymbol}/chart`, '_blank')}
                    >
                      <FontAwesomeIcon icon={faChartLine} />
                    </button>
                  </td>
                </tr>
              );
            })}
          </tbody>
        </table>
      )}

      <div className="pagination">
        <button onClick={handlePrev} disabled={currentPage === 1}>
          ◀ Prev
        </button>
        <span>
          Page {currentPage} of {totalPages}
        </span>
        <button onClick={handleNext} disabled={currentPage === totalPages}>
          Next ▶
        </button>
      </div>
    </div>
  );
};

export default StockList;
