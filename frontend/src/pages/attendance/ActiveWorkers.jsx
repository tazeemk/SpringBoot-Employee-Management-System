import React, { useEffect, useState, useCallback, useRef } from 'react';
import { getActiveWorkers } from '../../api';

export default function ActiveWorkers() {
  const [workers, setWorkers] = useState([]);
  const [loading, setLoading] = useState(true);
  const [lastRefresh, setLastRefresh] = useState(new Date());
  const [countdown, setCountdown] = useState(30);
  const timerRef = useRef(null);
  const countdownRef = useRef(null);

  const fetchActive = useCallback(() => {
    setLoading(true);
    getActiveWorkers()
      .then(r => setWorkers(r.data))
      .finally(() => {
        setLoading(false);
        setLastRefresh(new Date());
        setCountdown(30);
      });
  }, []);

  useEffect(() => {
    fetchActive();
    // Auto-refresh every 30 seconds
    timerRef.current = setInterval(fetchActive, 30000);
    countdownRef.current = setInterval(() => setCountdown(c => c > 0 ? c - 1 : 30), 1000);
    return () => {
      clearInterval(timerRef.current);
      clearInterval(countdownRef.current);
    };
  }, [fetchActive]);

  const elapsed = (clockIn) => {
    const diff = Math.floor((new Date() - new Date(clockIn)) / 60000);
    const h = Math.floor(diff / 60);
    const m = diff % 60;
    return h > 0 ? `${h}h ${m}m` : `${m}m`;
  };

  const designationColor = (d) => {
    const map = {
      Mason: 'bg-primary', Electrician: 'bg-warning text-dark',
      Plumber: 'bg-info text-dark', Helper: 'bg-secondary', Supervisor: 'bg-success'
    };
    return map[d] || 'bg-secondary';
  };

  return (
    <div>
      <div className="d-flex align-items-center justify-content-between mb-3">
        <div>
          <h4 className="fw-bold mb-0">
            <span className="me-2">Active Workers On Site</span>
            <span className="badge bg-success fs-6">{workers.length}</span>
          </h4>
          <small className="text-muted">
            Last updated: {lastRefresh.toLocaleTimeString()} &nbsp;|&nbsp;
            Auto-refresh in <strong className="text-warning">{countdown}s</strong>
          </small>
        </div>
        <button className="btn btn-cwms" onClick={fetchActive} disabled={loading}>
          {loading
            ? <span className="spinner-border spinner-border-sm me-1"></span>
            : <i className="bi bi-arrow-clockwise me-1"></i>}
          Refresh
        </button>
      </div>

      {/* Progress bar for countdown */}
      <div className="progress mb-4" style={{ height: 4 }}>
        <div className="progress-bar bg-warning"
          style={{ width: `${(countdown / 30) * 100}%`, transition: 'width 1s linear' }}></div>
      </div>

      {loading && workers.length === 0 ? (
        <div className="spinner-overlay"><div className="spinner-border text-warning"></div></div>
      ) : workers.length === 0 ? (
        <div className="text-center py-5">
          <i className="bi bi-person-x text-muted" style={{ fontSize: '3rem' }}></i>
          <p className="text-muted mt-3">No workers currently on site</p>
        </div>
      ) : (
        <div className="row g-3">
          {workers.map(w => (
            <div key={w.workerId} className="col-sm-6 col-xl-4">
              <div className="card border-0 shadow-sm h-100">
                <div className="card-body">
                  <div className="d-flex align-items-start justify-content-between">
                    <div className="d-flex gap-3 align-items-center">
                      <div className="rounded-circle bg-warning d-flex align-items-center justify-content-center fw-bold text-dark"
                           style={{ width: 44, height: 44, fontSize: '1.1rem' }}>
                        {w.workerName?.[0]?.toUpperCase()}
                      </div>
                      <div>
                        <div className="fw-bold">{w.workerName}</div>
                        <span className={`badge ${designationColor(w.designation)} small`}>
                          {w.designation}
                        </span>
                      </div>
                    </div>
                    <span className="badge bg-success">
                      <span className="me-1" style={{ fontSize: '0.6rem' }}>●</span>Live
                    </span>
                  </div>
                  <hr className="my-2" />
                  <div className="small text-muted">
                    <div className="mb-1">
                      <i className="bi bi-building me-2 text-primary"></i>
                      <strong>Site:</strong> {w.siteName}
                    </div>
                    <div className="mb-1">
                      <i className="bi bi-clock me-2 text-success"></i>
                      <strong>Clocked In:</strong>{' '}
                      {new Date(w.clockIn).toLocaleTimeString('en-IN', { timeStyle: 'short' })}
                    </div>
                    <div>
                      <i className="bi bi-hourglass-split me-2 text-warning"></i>
                      <strong>Elapsed:</strong> {elapsed(w.clockIn)}
                    </div>
                  </div>
                </div>
              </div>
            </div>
          ))}
        </div>
      )}
    </div>
  );
}
