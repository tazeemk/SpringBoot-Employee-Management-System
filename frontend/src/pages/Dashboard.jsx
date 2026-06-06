import React, { useEffect, useState } from 'react';
import { getDashboard } from '../api';
import { useNavigate } from 'react-router-dom';

const StatCard = ({ title, value, icon, color, bg, to }) => {
  const navigate = useNavigate();
  return (
    <div className="col-sm-6 col-xl-3">
      <div className="stat-card card p-3" style={{ cursor: to ? 'pointer' : 'default' }}
           onClick={() => to && navigate(to)}>
        <div className="d-flex align-items-center gap-3">
          <div className="stat-icon" style={{ background: bg, color }}>
            <i className={`bi ${icon}`}></i>
          </div>
          <div>
            <div className="text-muted small">{title}</div>
            <div className="fs-4 fw-bold">{value ?? '—'}</div>
          </div>
        </div>
      </div>
    </div>
  );
};

export default function Dashboard() {
  const [data, setData] = useState(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    getDashboard().then(r => setData(r.data)).finally(() => setLoading(false));
  }, []);

  if (loading) return (
    <div className="spinner-overlay"><div className="spinner-border text-warning"></div></div>
  );

  return (
    <div>
      <h4 className="fw-bold mb-1">Dashboard</h4>
      <p className="text-muted small mb-4">Overview of your construction workforce</p>

      <div className="row g-3 mb-4">
        <StatCard title="Total Workers" value={data?.totalWorkers}
          icon="bi-people-fill" color="#4f46e5" bg="#ede9fe" to="/workers" />
        <StatCard title="Active Workers" value={data?.activeWorkers}
          icon="bi-person-check-fill" color="#059669" bg="#d1fae5" to="/workers" />
        <StatCard title="Today's Attendance" value={data?.todayAttendance}
          icon="bi-calendar-check" color="#d97706" bg="#fef3c7" to="/attendance" />
        <StatCard title="Currently On Site" value={data?.activeWorkersOnSite}
          icon="bi-geo-alt-fill" color="#e8651a" bg="#ffedd5" to="/active-workers" />
      </div>

      <div className="row g-3">
        <div className="col-md-6">
          <div className="card table-card p-3">
            <h6 className="fw-bold mb-3"><i className="bi bi-graph-up me-2 text-warning"></i>Monthly Overtime Payout</h6>
            <div className="display-6 fw-bold text-success">
              ₹{data?.monthlyOvertimePayout?.toFixed(2) || '0.00'}
            </div>
            <small className="text-muted">Current month estimated payout</small>
          </div>
        </div>
        <div className="col-md-6">
          <div className="card table-card p-3">
            <h6 className="fw-bold mb-3"><i className="bi bi-info-circle me-2 text-warning"></i>Quick Links</h6>
            <div className="d-flex flex-wrap gap-2">
              {[
                { to: '/attendance', label: 'Clock In/Out', icon: 'bi-clock' },
                { to: '/active-workers', label: 'Active Workers', icon: 'bi-person-check' },
                { to: '/overtime', label: 'Overtime', icon: 'bi-graph-up' },
                { to: '/settlement', label: 'Settlement', icon: 'bi-cash' },
              ].map(({ to, label, icon }) => (
                <a key={to} href={to} className="btn btn-sm btn-outline-secondary">
                  <i className={`bi ${icon} me-1`}></i>{label}
                </a>
              ))}
            </div>
          </div>
        </div>
      </div>
    </div>
  );
}
