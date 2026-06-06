import React from 'react';
import { useNavigate } from 'react-router-dom';

export default function NotFound() {
  const navigate = useNavigate();
  return (
    <div style={{ minHeight: '100vh', background: '#f4f6fb', display: 'flex', alignItems: 'center', justifyContent: 'center' }}>
      <div className="text-center">
        <div style={{ fontSize: '5rem' }}>🏗️</div>
        <h1 className="display-1 fw-bold text-muted">404</h1>
        <h4 className="fw-bold mb-2">Page Not Found</h4>
        <p className="text-muted mb-4">This page is still under construction.</p>
        <button className="btn btn-cwms" onClick={() => navigate('/dashboard')}>
          <i className="bi bi-arrow-left me-2"></i>Back to Dashboard
        </button>
      </div>
    </div>
  );
}
