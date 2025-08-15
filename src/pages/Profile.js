import React, { useState } from 'react';
import API from '../services/api';
import '../styles/components/Dashboard.css';

const Profile = () => {
  const [funds, setFunds] = useState('');
  const [notice, setNotice] = useState('');

  const addFunds = async (e) => {
    e.preventDefault();
    if (!funds) return;
    const amount = Number(funds);
    try {
      const resp = await API.post('/account/credit', { amount });
      setFunds('');
      setNotice(`$${amount.toFixed(2)} added. New balance: $${Number(resp.data.cashBalance || 0).toFixed(2)}`);
    } catch (err) {
      setNotice('Failed to add funds');
    } finally {
      setTimeout(() => setNotice(''), 4000);
    }
  };

  return (
    <div className="dashboard fade-in">
      <h1>Profile</h1>
      {notice && (
        <div className="notification" style={{ position:'fixed', bottom:24, right:24 }}>
          {notice}
        </div>
      )}
      <div className="cards-grid">
        <div className="card">
          <h3>Your Details</h3>
          <p>Name: Bruce Wayne</p>
          <p>Email: bruce.wayne@protrade.com</p>
        </div>
        
        <div className="card">
          <h3>Funds</h3>
          <form onSubmit={addFunds}>
            <div style={{ display:'flex', gap:12 }}>
              <input
                type="number"
                value={funds}
                onChange={(e) => setFunds(e.target.value)}
                placeholder="Enter amount"
                min="0"
                step="0.01"
                className="input"
                style={{ flex:1 }}
              />
              <button type="submit" className="btn btn-primary">Add Money</button>
            </div>
          </form>
        </div>
      </div>
    </div>
  );
};

export default Profile;


