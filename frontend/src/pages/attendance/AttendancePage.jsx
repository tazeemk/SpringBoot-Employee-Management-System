import React, { useEffect, useState, useCallback } from 'react';
import { getWorkers, getActiveSites, clockIn, clockOut, getAttendanceLogs } from '../../api';
import AlertMsg from '../../components/AlertMsg';

export default function AttendancePage() {
  const [workers, setWorkers] = useState([]);
  const [sites, setSites] = useState([]);
  const [logs, setLogs] = useState([]);
  const [pagination, setPagination] = useState({ page: 0, totalPages: 0, totalElements: 0 });
  const [loading, setLoading] = useState(false);
  const [alert, setAlert] = useState(null);
  const [clockInForm, setClockInForm] = useState({ workerId: '', siteId: '' });
  const [clockOutForm, setClockOutForm] = useState({ workerId: '' });
  const [processing, setProcessing] = useState(false);
  const [activeTab, setActiveTab] = useState('clockin');
  const [currentPage, setCurrentPage] = useState(0);

  const fetchData = useCallback(() => {
    Promise.all([
      getWorkers(),
      getActiveSites(),
      getAttendanceLogs({ page: currentPage, size: 15 })
    ]).then(([w, s, l]) => {
      setWorkers(w.data.filter(x => x.active));
      setSites(s.data);
      setLogs(l.data.content);
      setPagination({ page: l.data.page, totalPages: l.data.totalPages, totalElements: l.data.totalElements });
    });
  }, [currentPage]);

  useEffect(() => { fetchData(); }, [fetchData]);

  const handleClockIn = async (e) => {
    e.preventDefault();
    setProcessing(true); setAlert(null);
    try {
      const res = await clockIn({ workerId: Number(clockInForm.workerId), siteId: Number(clockInForm.siteId) });
      setAlert({ type: 'success', msg: `✅ ${res.data.workerName} clocked in at ${res.data.siteName}` });
      setClockInForm({ workerId: '', siteId: '' });
      fetchData();
    } catch (e) {
      setAlert({ type: 'danger', msg: e.response?.data?.message || 'Clock-in failed.' });
    } finally { setProcessing(false); }
  };

  const handleClockOut = async (e) => {
    e.preventDefault();
    setProcessing(true); setAlert(null);
    try {
      const res = await clockOut({ workerId: Number(clockOutForm.workerId) });
      const hours = res.data.totalHours ? `(${res.data.totalHours}h)` : '';
      const ot = res.data.overtimeHours > 0 ? ` | OT: ${res.data.overtimeHours}h` : '';
      setAlert({ type: 'success', msg: `✅ ${res.data.workerName} clocked out ${hours}${ot}` });
      setClockOutForm({ workerId: '' });
      fetchData();
    } catch (e) {
      setAlert({ type: 'danger', msg: e.response?.data?.message || 'Clock-out failed.' });
    } finally { setProcessing(false); }
  };

  const fmt = (dt) => dt ? new Date(dt).toLocaleString('en-IN', { dateStyle: 'short', timeStyle: 'short' }) : '—';

  return (
    <div>
      <h4 className="fw-bold mb-1">Attendance</h4>
      <p className="text-muted small mb-4">Clock in/out workers and view attendance history</p>

      <AlertMsg type={alert?.type} message={alert?.msg} onClose={() => setAlert(null)} />

      <div className="row g-3 mb-4">
        {/* Clock In / Clock Out Panel */}
        <div className="col-lg-4">
          <div className="card border-0 shadow-sm h-100">
            <div className="card-header bg-white border-0 pt-3">
              <ul className="nav nav-pills">
                <li className="nav-item">
                  <button className={`nav-link ${activeTab === 'clockin' ? 'active btn-cwms' : ''}`}
                    onClick={() => setActiveTab('clockin')}>
                    <i className="bi bi-box-arrow-in-right me-1"></i>Clock In
                  </button>
                </li>
                <li className="nav-item ms-1">
                  <button className={`nav-link ${activeTab === 'clockout' ? 'active' : ''}`}
                    style={activeTab === 'clockout' ? { background: '#198754', color: '#fff' } : {}}
                    onClick={() => setActiveTab('clockout')}>
                    <i className="bi bi-box-arrow-right me-1"></i>Clock Out
                  </button>
                </li>
              </ul>
            </div>
            <div className="card-body">
              {activeTab === 'clockin' ? (
                <form onSubmit={handleClockIn}>
                  <div className="mb-3">
                    <label className="form-label small fw-semibold">Select Worker *</label>
                    <select className="form-select" required value={clockInForm.workerId}
                      onChange={e => setClockInForm({...clockInForm, workerId: e.target.value})}>
                      <option value="">-- Choose Worker --</option>
                      {workers.map(w => (
                        <option key={w.id} value={w.id}>{w.name} ({w.designation})</option>
                      ))}
                    </select>
                  </div>
                  <div className="mb-3">
                    <label className="form-label small fw-semibold">Select Site *</label>
                    <select className="form-select" required value={clockInForm.siteId}
                      onChange={e => setClockInForm({...clockInForm, siteId: e.target.value})}>
                      <option value="">-- Choose Site --</option>
                      {sites.map(s => (
                        <option key={s.id} value={s.id}>{s.siteName}</option>
                      ))}
                    </select>
                  </div>
                  <button type="submit" className="btn btn-cwms w-100" disabled={processing}>
                    {processing && <span className="spinner-border spinner-border-sm me-1"></span>}
                    <i className="bi bi-box-arrow-in-right me-1"></i>Clock In
                  </button>
                </form>
              ) : (
                <form onSubmit={handleClockOut}>
                  <div className="mb-3">
                    <label className="form-label small fw-semibold">Select Worker to Clock Out *</label>
                    <select className="form-select" required value={clockOutForm.workerId}
                      onChange={e => setClockOutForm({ workerId: e.target.value })}>
                      <option value="">-- Choose Worker --</option>
                      {workers.map(w => (
                        <option key={w.id} value={w.id}>{w.name} ({w.designation})</option>
                      ))}
                    </select>
                  </div>
                  <div className="alert alert-warning py-2 small">
                    <i className="bi bi-info-circle me-1"></i>
                    Overtime will be calculated automatically on clock-out.
                  </div>
                  <button type="submit" className="btn btn-success w-100" disabled={processing}>
                    {processing && <span className="spinner-border spinner-border-sm me-1"></span>}
                    <i className="bi bi-box-arrow-right me-1"></i>Clock Out
                  </button>
                </form>
              )}
            </div>
          </div>
        </div>

        {/* Attendance Log */}
        <div className="col-lg-8">
          <div className="card table-card">
            <div className="card-header bg-white border-0 d-flex justify-content-between align-items-center py-3">
              <h6 className="fw-bold mb-0">
                <i className="bi bi-clock-history me-2 text-warning"></i>
                Attendance History ({pagination.totalElements})
              </h6>
              <button className="btn btn-sm btn-outline-secondary" onClick={fetchData}>
                <i className="bi bi-arrow-clockwise"></i>
              </button>
            </div>
            <div className="table-responsive">
              {loading
                ? <div className="spinner-overlay"><div className="spinner-border text-warning"></div></div>
                : (
                <table className="table table-hover table-sm mb-0">
                  <thead>
                    <tr>
                      <th>Worker</th><th>Site</th><th>Clock In</th>
                      <th>Clock Out</th><th>Hours</th><th>OT</th><th>Flag</th>
                    </tr>
                  </thead>
                  <tbody>
                    {logs.length === 0
                      ? <tr><td colSpan={7} className="text-center py-3 text-muted">No records found</td></tr>
                      : logs.map(log => (
                        <tr key={log.id}>
                          <td>
                            <div className="fw-semibold small">{log.workerName}</div>
                            <div className="text-muted" style={{ fontSize: '0.72rem' }}>{log.workerDesignation}</div>
                          </td>
                          <td className="small">{log.siteName}</td>
                          <td className="small">{fmt(log.clockIn)}</td>
                          <td className="small">{fmt(log.clockOut)}</td>
                          <td className="small">{log.totalHours ?? '—'}</td>
                          <td className="small">
                            {log.overtimeHours > 0
                              ? <span className="text-warning fw-bold">{log.overtimeHours}h</span>
                              : <span className="text-muted">—</span>}
                          </td>
                          <td>
                            {log.flagged
                              ? <span className="badge badge-flagged">⚠ Flagged</span>
                              : <span className="text-muted small">—</span>}
                          </td>
                        </tr>
                      ))}
                  </tbody>
                </table>
              )}
            </div>
            {/* Pagination */}
            {pagination.totalPages > 1 && (
              <div className="card-footer bg-white border-0 d-flex justify-content-between align-items-center">
                <small className="text-muted">
                  Page {pagination.page + 1} of {pagination.totalPages}
                </small>
                <div className="btn-group btn-group-sm">
                  <button className="btn btn-outline-secondary"
                    disabled={pagination.page === 0}
                    onClick={() => setCurrentPage(p => p - 1)}>‹ Prev</button>
                  <button className="btn btn-outline-secondary"
                    disabled={pagination.page + 1 >= pagination.totalPages}
                    onClick={() => setCurrentPage(p => p + 1)}>Next ›</button>
                </div>
              </div>
            )}
          </div>
        </div>
      </div>
    </div>
  );
}
