import React from 'react';
import { Outlet, NavLink, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';

const navItems = [
  { to: '/dashboard',     icon: 'bi-speedometer2',      label: 'Dashboard' },
  { to: '/workers',       icon: 'bi-people-fill',        label: 'Workers' },
  { to: '/sites',         icon: 'bi-building',           label: 'Sites' },
  { to: '/attendance',    icon: 'bi-clock-history',      label: 'Attendance' },
  { to: '/active-workers',icon: 'bi-person-check-fill',  label: 'Active On Site' },
  { to: '/overtime',      icon: 'bi-graph-up-arrow',     label: 'Overtime' },
  { to: '/settlement',    icon: 'bi-cash-coin',          label: 'Settlement' },
];

export default function Layout() {
  const { user, logout } = useAuth();
  const navigate = useNavigate();

  const handleLogout = () => { logout(); navigate('/login'); };

  return (
    <div>
      {/* Sidebar */}
      <nav className="sidebar">
        <div className="sidebar-logo">
          <div className="d-flex align-items-center gap-2">
            <i className="bi bi-buildings-fill text-warning fs-4"></i>
            <div>
              <h5>CWMS</h5>
              <small>Construction Workforce</small>
            </div>
          </div>
        </div>
        <div className="py-2 flex-grow-1">
          {navItems.map(({ to, icon, label }) => (
            <NavLink key={to} to={to} className={({ isActive }) => `nav-link ${isActive ? 'active' : ''}`}>
              <i className={`bi ${icon}`}></i>
              {label}
            </NavLink>
          ))}
        </div>
        <div style={{ padding: '1rem', borderTop: '1px solid rgba(255,255,255,0.08)' }}>
          <div className="d-flex align-items-center gap-2 mb-2">
            <div className="rounded-circle bg-warning d-flex align-items-center justify-content-center"
                 style={{ width: 32, height: 32, fontSize: '0.8rem', fontWeight: 700 }}>
              {user?.username?.[0]?.toUpperCase()}
            </div>
            <div>
              <div style={{ color: '#fff', fontSize: '0.82rem', fontWeight: 600 }}>{user?.username}</div>
              <div style={{ color: 'rgba(255,255,255,0.5)', fontSize: '0.7rem' }}>Logged in</div>
            </div>
          </div>
          <button className="btn btn-sm btn-outline-secondary w-100" onClick={handleLogout}>
            <i className="bi bi-box-arrow-left me-1"></i>Logout
          </button>
        </div>
      </nav>

      {/* Main */}
      <div className="main-content">
        <div className="topbar">
          <h6 className="mb-0 fw-bold text-muted">Construction Workforce Management System</h6>
          <span className="badge bg-warning text-dark">
            <i className="bi bi-shield-check me-1"></i>{user?.username}
          </span>
        </div>
        <div className="page-body">
          <Outlet />
        </div>
      </div>
    </div>
  );
}
