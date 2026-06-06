import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';

export default function Login() {
  const { login } = useAuth();
  const navigate = useNavigate();
  const [form, setForm] = useState({ username: '', password: '' });
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError(''); setLoading(true);
    try {
      await login(form.username, form.password);
      navigate('/dashboard');
    } catch {
      setError('Invalid username or password.');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="login-wrapper">
      <div className="login-card card p-4">
        <div className="text-center mb-4">
          <i className="bi bi-buildings-fill text-warning" style={{ fontSize: '2.5rem' }}></i>
          <h4 className="fw-bold mt-2 mb-0">CWMS</h4>
          <p className="text-muted small">Construction Workforce Management</p>
        </div>
        {error && <div className="alert alert-danger py-2 small">{error}</div>}
        <form onSubmit={handleSubmit}>
          <div className="mb-3">
            <label className="form-label fw-semibold small">Username</label>
            <div className="input-group">
              <span className="input-group-text"><i className="bi bi-person"></i></span>
              <input className="form-control" placeholder="Enter username"
                value={form.username} onChange={e => setForm({...form, username: e.target.value})} required />
            </div>
          </div>
          <div className="mb-4">
            <label className="form-label fw-semibold small">Password</label>
            <div className="input-group">
              <span className="input-group-text"><i className="bi bi-lock"></i></span>
              <input type="password" className="form-control" placeholder="Enter password"
                value={form.password} onChange={e => setForm({...form, password: e.target.value})} required />
            </div>
          </div>
          <button type="submit" className="btn btn-cwms w-100" disabled={loading}>
            {loading ? <span className="spinner-border spinner-border-sm me-2"></span> : null}
            {loading ? 'Signing in...' : 'Sign In'}
          </button>
        </form>
        <div className="mt-3 p-2 bg-light rounded small text-muted">
          <strong>Demo accounts:</strong><br/>
          admin / admin123 &nbsp;|&nbsp; payroll / payroll123<br/>
          supervisor / super123 &nbsp;|&nbsp; hr / hr123
        </div>
      </div>
    </div>
  );
}
