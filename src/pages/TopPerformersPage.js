import React, { useEffect, useState } from 'react';
import API from '../services/api';
import { Button } from '@mui/material';
import ArrowBackIcon from '@mui/icons-material/ArrowBack';

const TopPerformersPage = () => {
  const [stocks, setStocks] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    const load = async () => {
      try {
        const resp = await API.get('/stock');
        const list = (resp.data || []).map(s => {
          const currentPrice = s.currentPrice || 0;
          const previousClose = s.previousClose || currentPrice;
          const pct = previousClose > 0 ? ((currentPrice - previousClose) / previousClose) * 100 : 0;
          return { ...s, priceChange: pct };
        }).sort((a, b) => (b.priceChange) - (a.priceChange));
        setStocks(list);
      } finally {
        setLoading(false);
      }
    };
    load();
  }, []);

  if (loading) {
    return <div style={{ padding: 24 }}>Loading...</div>;
  }

  return (
    <div style={{ padding: 24 }}>
      <Button variant="text" startIcon={<ArrowBackIcon />} onClick={() => window.history.back()} sx={{ mb: 2 }}>
        Back
      </Button>
      <h2>Top Performers</h2>
      {stocks.length === 0 ? (
        <p>No stocks found</p>
      ) : (
        <div className="stocks-grid">
          {stocks.map(stock => (
            <div key={stock.stockId} className="stock-card">
              <div className="stock-header">
                <div className="stock-symbol">{stock.tickerSymbol || 'N/A'}</div>
                <div className={`stock-change ${(stock.priceChange || 0) >= 0 ? 'positive' : 'negative'}`}>
                  {Math.abs(stock.priceChange || 0).toFixed(2)}%
                </div>
              </div>
              <div className="stock-name">{stock.companyName || 'Unknown Company'}</div>
              <div className="stock-price">${(stock.currentPrice || 0).toFixed(2)}</div>
            </div>
          ))}
        </div>
      )}
    </div>
  );
};

export default TopPerformersPage;


