import React from 'react';
import { useNavigate } from 'react-router-dom';

export default function Unauthorized() {
  const navigate = useNavigate();
  return (
    <div style={{ minHeight: '100vh', background: '#f4f6fb', display: 'flex', alignItems: 'center', justifyContent: 'center' }}>
      <div className="text-center">
        <div style={{ fontSize: '4rem' }}>🔒</div>
        <h1 className="display-1 fw-bold text-danger">401</h1>
        <h4 className="fw-bold mb-2">Unauthorized</h4>
        <p className="text-muted mb-4">You don't have permission to access this resource.</p>
        <button className="btn btn-cwms me-2" onClick={() => navigate(-1)}>
          <i className="bi bi-arrow-left me-2"></i>Go Back
        </button>
        <button className="btn btn-outline-secondary" onClick={() => navigate('/login')}>
          <i className="bi bi-box-arrow-in-right me-2"></i>Login
        </button>
      </div>
    </div>
  );
}
