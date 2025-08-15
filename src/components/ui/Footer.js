// src/components/Footer.js
import React from 'react';
import '../../styles/components/Footer.css';
import { FaInstagram, FaLinkedin, FaPhoneAlt, FaEnvelope, FaGithub } from 'react-icons/fa';

const Footer = () => {
  return (
    <footer className="footer">
      <div className="footer-content">
        <p className="footer-text">
          © {new Date().getFullYear()} <strong>Portfolia</strong>. All rights reserved.
        </p>
        <div className="footer-icons">
          <a href="https://github.com/gauravi2410" target="_blank" rel="noopener noreferrer" title="GitHub">
            <FaGithub />
          </a>
          <a href="https://instagram.com/yourprofile" target="_blank" rel="noopener noreferrer" title="Instagram">
            <FaInstagram />
          </a>
          <a href="https://linkedin.com/in/yourprofile" target="_blank" rel="noopener noreferrer" title="LinkedIn">
            <FaLinkedin />
          </a>
          <a href="tel:+917558498627" title="Phone">
            <FaPhoneAlt />
          </a>
          <a href="mailto:gauravip44@gmail.com" title="Email">
            <FaEnvelope />
          </a>
        </div>
      </div>
    </footer>
  );
};

export default Footer;
