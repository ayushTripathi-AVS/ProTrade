// src/components/AddStockForm.js
import React, { useState, useEffect } from 'react';
import API from '../../services/api';
import '../../styles/components/AddStockForm.css';

const AddStockForm = () => {
  const [formData, setFormData] = useState({
    tickerSymbol: ''
  });
  const [availableSymbols, setAvailableSymbols] = useState([]);
  const [loading, setLoading] = useState(false);
  const [searchResults, setSearchResults] = useState([]);
  const [showSearchResults, setShowSearchResults] = useState(false);

  useEffect(() => {
    // Load available symbols from market data
    API.get('/market/symbols')
      .then(response => setAvailableSymbols(response.data))
      .catch(error => console.error('Error fetching symbols:', error));
  }, []);

  const handleChange = e => {
    const value = e.target.value.toUpperCase();
    setFormData({ ...formData, [e.target.name]: value });
    
    // Search for matching symbols
    if (value.length >= 2) {
      const filtered = availableSymbols.filter(symbol => 
        symbol.symbol.includes(value) || 
        symbol.companyName.toLowerCase().includes(value.toLowerCase())
      ).slice(0, 10);
      setSearchResults(filtered);
      setShowSearchResults(true);
    } else {
      setShowSearchResults(false);
    }
  };

  const handleSymbolSelect = (symbol) => {
    setFormData({ tickerSymbol: symbol.symbol });
    setShowSearchResults(false);
  };

  const handleSubmit = e => {
    e.preventDefault();
    setLoading(true);
    
    // Add stock from market data
    API.post(`/stock/market/${formData.tickerSymbol}`)
      .then(() => {
        alert('Stock added successfully with real market data!');
        setFormData({ tickerSymbol: '' });
        setShowSearchResults(false);
      })
      .catch(err => {
        console.error('Error adding stock', err);
        alert('Failed to add stock. Please check the symbol and try again.');
      })
      .finally(() => setLoading(false));
  };

  return (
    <form className="add-stock-form" onSubmit={handleSubmit}>
      <h2>Add Stock from Market</h2>
      <p className="form-description">
        Search and add stocks with real-time market data
      </p>

      <div className="form-group">
        <label htmlFor="tickerSymbol">Ticker Symbol:</label>
        <input
          type="text"
          name="tickerSymbol"
          id="tickerSymbol"
          placeholder="e.g. AAPL, GOOGL, MSFT"
          value={formData.tickerSymbol}
          onChange={handleChange}
          required
          disabled={loading}
        />
        
        {showSearchResults && searchResults.length > 0 && (
          <div className="search-results">
            {searchResults.map((symbol, index) => (
              <div 
                key={index} 
                className="search-result-item"
                onClick={() => handleSymbolSelect(symbol)}
              >
                <strong>{symbol.symbol}</strong> - {symbol.companyName}
              </div>
            ))}
          </div>
        )}
      </div>

      <button type="submit" disabled={loading}>
        {loading ? 'Adding...' : 'Add Stock'}
      </button>
    </form>
  );
};

export default AddStockForm;
