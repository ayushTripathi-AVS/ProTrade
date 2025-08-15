// src/components/Intro.js
import React from 'react';
import '../../styles/components/Intro.css';

const Intro = () => {
  return (
    <div className="intro-container">
      <h1 className="intro-title">Portfolia - Stock Portfolio Tracker</h1>
      <h3 className="intro-tagline">
        <i>“Your Financial Story, Visualized.”</i>
      </h3>
      <p className="intro-description">
       <h5><b>Portfolia</b> is a modern stock portfolio tracker designed to give investors
        complete clarity and control over their investments. Whether you're a beginner
        or a seasoned trader, Portfolia helps you track real-time stock performance,
        monitor portfolio gains and losses, and visualize your financial journey —
        all in one elegant, intuitive dashboard. With features like live stock data,
        trade history, and insightful analytics, Portfolia turns your portfolio into a
        story you can read, understand, and grow from.</h5> 
      </p>
    </div>
  );
};

export default Intro;
