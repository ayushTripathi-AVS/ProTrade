// src/components/OrderChart.js
import React, { useEffect, useState } from 'react';
import API from '../../services/api';
import {
  ResponsiveContainer,
  ComposedChart,
  XAxis,
  YAxis,
  Tooltip,
  Legend,
  Line,
  CartesianGrid
} from 'recharts';
import '../../styles/components/OrderChart.css';

const OrderChart = () => {
  const [orders, setOrders] = useState([]);

  useEffect(() => {
    API.get('/order')
      .then(response => setOrders(response.data))
      .catch(error => console.error('Error fetching orders', error));
  }, []);

  // Group data by stockId
  const grouped = {};
  orders.forEach(order => {
    const id = order.stock.stockId;
    if (!grouped[id]) {
      grouped[id] = { stockId: id, totalVolume: 0, totalPrice: 0, count: 0 };
    }
    grouped[id].totalVolume += order.quantity;
    grouped[id].totalPrice += order.price;
    grouped[id].count += 1;
  });

  // Format chart data
  const chartData = Object.values(grouped).map(item => ({
    stockId: item.stockId,
    avgPrice: parseFloat((item.totalPrice / item.count).toFixed(2)),
    totalVolume: item.totalVolume
  }));

  return (
    <div className="order-chart">
      <h2>Orders Overview (Stock ID vs Price & Volume)</h2>
      <ResponsiveContainer width="100%" height={400}>
        <ComposedChart data={chartData}>
          <CartesianGrid stroke="#f5f5f5" />
          <XAxis dataKey="stockId" />
          <YAxis yAxisId="left" label={{ value: 'Volume', angle: -90, position: 'insideLeft' }} />
          <YAxis yAxisId="right" orientation="right" label={{ value: 'Avg Price', angle: -90, position: 'insideRight' }} />
          <Tooltip />
          <Legend />
          <Line
            yAxisId="left"
            type="monotone"
            dataKey="totalVolume"
            stroke="#8884d8"
            name="Total Volume"
            strokeWidth={2}
          />
          <Line
            yAxisId="right"
            type="monotone"
            dataKey="avgPrice"
            stroke="#82ca9d"
            name="Avg Price"
            strokeWidth={2}
          />
        </ComposedChart>
      </ResponsiveContainer>
    </div>
  );
};

export default OrderChart;
