// src/components/PlaceOrderForm.js
import React, { useEffect, useState } from 'react';
import API from '../services/api';
import { useLocation } from 'react-router-dom';
import {
  Card, CardContent, CardHeader,
  TextField, MenuItem,
  Grid, Button, Stack, Typography, Alert
} from '@mui/material';
import '../styles/components/PlaceOrderForm.css';

const PlaceOrderForm = () => {
  const [formData, setFormData] = useState({
    tickerSymbol: '',
    price: 0,
    quantity: '',
    orderType: 'BUY'
  });
  const [ownedVolume, setOwnedVolume] = useState(0);
  const location = useLocation();
  useEffect(() => {
    const params = new URLSearchParams(location.search);
    const symbol = params.get('symbol');
    const type = params.get('type');
    if (symbol) {
      setFormData((prev) => ({ ...prev, tickerSymbol: symbol.toLowerCase() }));
    }
    if (type && (type.toUpperCase() === 'BUY' || type.toUpperCase() === 'SELL')) {
      setFormData((prev) => ({ ...prev, orderType: type.toUpperCase() }));
    }
  }, [location.search]);
  const [fetchingPrice, setFetchingPrice] = useState(false);
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');

  const handleChange = (e) => {
    const { name, value } = e.target;
    if (name === 'orderType' && value === 'SELL' && (!ownedVolume || ownedVolume <= 0)) {
      // Prevent selecting SELL when user doesn't own the stock
      return;
    }
    if (name === 'quantity') {
      // Allow only digits
      const sanitized = value.replace(/[^0-9]/g, '');
      setFormData({ ...formData, quantity: sanitized });
      return;
    }
    setFormData({
      ...formData,
      [name]: value
    });
  };

  // Fetch live price and ownership when tickerSymbol changes
  useEffect(() => {
    const fetchPrice = async () => {
      const symbol = formData.tickerSymbol?.trim();
      if (!symbol) return;
      setFetchingPrice(true);
      setError('');
      try {
        const resp = await API.get(`/stock/live/${symbol.toLowerCase()}`);
        if (resp.data && resp.data.price != null) {
          setFormData((prev) => ({ ...prev, price: resp.data.price }));
        } else {
          setError('Could not fetch live price');
        }
      } catch (e) {
        setError('Failed to fetch live price');
      } finally {
        setFetchingPrice(false);
      }
    };
    const fetchOwnership = async () => {
      const symbol = formData.tickerSymbol?.trim();
      if (!symbol) return;
      try {
        const resp = await API.get(`/stock/symbol/${symbol.toLowerCase()}`);
        const vol = resp?.data?.volume ?? 0;
        setOwnedVolume(typeof vol === 'number' ? vol : 0);
      } catch (e) {
        setOwnedVolume(0);
      }
    };
    fetchPrice();
    fetchOwnership();
  }, [formData.tickerSymbol]);

  const handleSubmit = async (e) => {
    e.preventDefault();

    const orderPayload = {
      tickerSymbol: formData.tickerSymbol.toLowerCase(),
      orderType: formData.orderType,
      quantity: parseInt(formData.quantity, 10),
      price: parseFloat(formData.price)
    };

    try {
      const response = await API.post('/order', orderPayload);

      if (response.status === 200 || response.status === 201) {
        if (response.data?.status === 'FAILED') {
          setError('Order failed. Please check funds/holdings and try again.');
          setSuccess('');
        } else {
          setSuccess('Order placed successfully!');
          setError('');
          setFormData({
            tickerSymbol: '',
            price: 0,
            quantity: '',
            orderType: 'BUY'
          });
        }
      } else {
        throw new Error('Order not fulfilled');
      }
    } catch (err) {
      console.error('Error placing order:', err);
      setError('Failed to place order');
      setSuccess('');
    }
  };

  const canSell = ownedVolume > 0;
  const displaySymbol = (formData.tickerSymbol || '').toUpperCase();
  const numericQuantity = Number(formData.quantity);
  const isIntegerPositive = Number.isInteger(numericQuantity) && numericQuantity > 0 && /^\d+$/.test(formData.quantity);
  const isSellWithinHoldings = formData.orderType !== 'SELL' || (canSell && numericQuantity <= ownedVolume);
  const isConfirmDisabled = !displaySymbol || fetchingPrice || !formData.price || formData.price <= 0 || !isIntegerPositive || !isSellWithinHoldings;

  return (
    <Card sx={{ maxWidth: 800, mx: 'auto' }}>
      <CardHeader
        title="Place Order"
        subheader="Live price prefilled from market data"
        action={<Button variant="text" onClick={() => window.history.back()} startIcon={<span style={{ fontSize: 18 }}>←</span>}>Back</Button>}
      />
      <CardContent>
        <Stack spacing={2} component="form" onSubmit={handleSubmit}>
          {error && <Alert severity="error" onClose={() => setError('')}>{error}</Alert>}
          {success && <Alert severity="success" onClose={() => setSuccess('')}>{success}</Alert>}
          <Grid container spacing={2}>
            <Grid item xs={12} md={6}>
              <TextField
                label="Ticker Symbol"
                name="tickerSymbol"
                value={displaySymbol}
                inputProps={{ readOnly: true }}
                required
                fullWidth
                disabled
              />
            </Grid>
            <Grid item xs={12} md={6}>
              <TextField
                label="Market Price"
                name="price"
                type="number"
                value={formData.price}
                InputProps={{ readOnly: true }}
                helperText={fetchingPrice ? 'Fetching live price…' : 'Auto-updated'}
                fullWidth
              />
            </Grid>
            <Grid item xs={12} md={6}>
              <TextField
                label="Quantity"
                name="quantity"
                type="number"
                inputProps={{ min: 1, step: 1 }}
                value={formData.quantity}
                onChange={handleChange}
                required
                fullWidth
                error={Boolean(formData.quantity) && (!isIntegerPositive || !isSellWithinHoldings)}
                helperText={
                  formData.orderType === 'SELL' && !canSell ? 'You do not own this stock' :
                  (Boolean(formData.quantity) && !isIntegerPositive) ? 'Enter a whole number greater than 0' :
                  (formData.orderType === 'SELL' && !isSellWithinHoldings) ? `You can sell at most ${ownedVolume} shares` : ' '
                }
              />
            </Grid>
            <Grid item xs={12} md={6}>
              <TextField
                select
                label="Order Type"
                name="orderType"
                value={formData.orderType}
                onChange={handleChange}
                required
                fullWidth
              >
                <MenuItem value="BUY">BUY</MenuItem>
                <MenuItem value="SELL" disabled={!canSell}>SELL</MenuItem>
              </TextField>
            </Grid>
          </Grid>

          <Stack direction="row" alignItems="center" spacing={2}>
            <Typography variant="subtitle2">Total Order Value:</Typography>
            <Typography variant="h6" sx={{ fontWeight: 700 }}>
              {(formData.quantity && formData.price) ? (parseFloat(formData.quantity) * parseFloat(formData.price)).toFixed(2) : '0.00'}
            </Typography>
          </Stack>

          <Stack direction="row" spacing={2}>
            <Button type="submit" variant="contained" disabled={isConfirmDisabled}>Confirm Order</Button>
          </Stack>
        </Stack>
      </CardContent>
    </Card>
  );
};

export default PlaceOrderForm;
