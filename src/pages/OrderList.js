// src/components/OrderList.js
import React, { useEffect, useState } from 'react';
import API from '../services/api';
import '../styles/components/OrderList.css';
import { Button } from '@mui/material';
import ArrowBackIcon from '@mui/icons-material/ArrowBack';

const OrderList = () => {
  const [orders, setOrders] = useState([]);
  const [currentPage, setCurrentPage] = useState(1);
  const [searchQuery, setSearchQuery] = useState('');
  const ordersPerPage = 7;

  useEffect(() => {
    API.get('/order')
      .then(response => {
        const sorted = (response.data || [])
          .slice()
          .sort((a, b) => new Date(b.orderDate || 0) - new Date(a.orderDate || 0));
        setOrders(sorted);
      })
      .catch(error => console.error('Error fetching orders:', error));
  }, []);

  const filteredOrders = orders.filter(order =>
    order.tickerSymbol?.toString().toLowerCase().includes(searchQuery.toLowerCase())
  );

  const totalPages = Math.ceil(filteredOrders.length / ordersPerPage);

  const handlePrev = () => {
    if (currentPage > 1) setCurrentPage(currentPage - 1);
  };

  const handleNext = () => {
    if (currentPage < totalPages) setCurrentPage(currentPage + 1);
  };

  const indexOfLast = currentPage * ordersPerPage;
  const indexOfFirst = indexOfLast - ordersPerPage;
  const currentOrders = filteredOrders.slice(indexOfFirst, indexOfLast);

  return (
    <div className="order-list">
      <h2>Orders List</h2>

      <input
        type="text"
        placeholder="Search by Stock ID"
        value={searchQuery}
        onChange={e => {
          setSearchQuery(e.target.value);
          setCurrentPage(1); // Reset to page 1 on search
        }}
        className="search-input"
      />

      <Button variant="text" startIcon={<ArrowBackIcon />} onClick={() => window.history.back()} sx={{ mb: 2 }}>
        Back
      </Button>
      <table>
        <thead>
          <tr>
            <th>Order ID</th>
            <th>Stock ID</th>
            <th>Price</th>
            <th>Volume</th>
            <th>Buy/Sell</th>
            <th>Status</th>
            <th>Timestamp</th>
          </tr>
        </thead>
        <tbody>
          {currentOrders.map(order => (
            <tr key={order.orderId}>
              <td>{order.orderId}</td>
              <td>{order.tickerSymbol ?? 'N/A'}</td>
              <td>{order.price}</td>
              <td>{order.quantity}</td>
              <td>{order.orderType}</td>
              <td>{order.status || 'PENDING'}</td>
              <td>
                {order.orderDate
                  ? new Date(order.orderDate).toLocaleString()
                  : 'N/A'}
              </td>
            </tr>
          ))}
        </tbody>
      </table>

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

export default OrderList;
