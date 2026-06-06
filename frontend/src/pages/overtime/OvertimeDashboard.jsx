import React, { useEffect, useState } from 'react';
import { getWorkers, getOvertimeSummary } from '../../api';
import AlertMsg from '../../components/AlertMsg';

export default function OvertimeDashboard() {
  const [workers, setWorkers] = useState([]);
  const [selectedWorker, setSelectedWorker] = useState('');
  const [summary, setSummary] = useState(null);
  const [loading, setLoading] = useState(false);
  const [alert, setAlert] = useState(null);

  const now = new Date();
  const [year, setYear] = useState(now.getFullYear());
  const [month, setMonth] = useState(now.getMonth() + 1);

  useEffect(() => {
    getWorkers().then(r => setWorkers(r.data.filter(w => w.active)));
  }, []);

  const fetchSummary = async () => {
    if (!selectedWorker) return;
    setLoading(true); setAlert(null);
    try {
      const r = await getOvertimeSummary(selectedWorker, year, month);
      setSummary(r.data);
    } catch (e) {
      setAlert({ type: 'danger', msg: e.response?.data?.message || 'Failed to load overtime summary.' });
    } finally { setLoading(false); }
  };

  const monthNames = ['Jan','Feb','Mar','Apr','May','Jun','Jul','Aug','Sep','Oct','Nov','Dec'];

  return (
    <div>
      <h4 className="fw-bold mb-1">Overtime Dashboard</h4>
      <p className="text-muted small mb-4">View monthly overtime hours and payout per worker</p>

      <AlertMsg type={alert?.type} message={alert?.msg} onClose={() => setAlert(null)} />

      <div className="card border-0 shadow-sm mb-4">
        <div className="card-body">
          <div className="row g-3 align-items-end">
            <div className="col-md-4">
              <label className="form-label small fw-semibold">Worker</label>
              <select className="form-select" value={selectedWorker}
                onChange={e => { setSelectedWorker(e.target.value); setSummary(null); }}>
                <option value="">-- Select Worker --</option>
                {workers.map(w => (
                  <option key={w.id} value={w.id}>{w.name} ({w.designation})</option>
                ))}
              </select>
            </div>
            <div className="col-md-2">
              <label className="form-label small fw-semibold">Year</label>
              <select className="form-select" value={year} onChange={e => setYear(Number(e.target.value))}>
                {[now.getFullYear() - 1, now.getFullYear()].map(y =>
                  <option key={y} value={y}>{y}</option>)}
              </select>
            </div>
            <div className="col-md-3">
              <label className="form-label small fw-semibold">Month</label>
              <select className="form-select" value={month} onChange={e => setMonth(Number(e.target.value))}>
                {monthNames.map((m, i) => <option key={i+1} value={i+1}>{m}</option>)}
              </select>
            </div>
            <div className="col-md-3">
              <button className="btn btn-cwms w-100" onClick={fetchSummary}
                disabled={!selectedWorker || loading}>
                {loading && <span className="spinner-border spinner-border-sm me-1"></span>}
                <i className="bi bi-search me-1"></i>View Summary
              </button>
            </div>
          </div>
        </div>
      </div>

      {summary && (
        <div>
          <div className="row g-3 mb-4">
            <div className="col-md-3">
              <div className="card border-0 shadow-sm p-3 text-center">
                <div className="fs-3 fw-bold text-warning">{summary.totalOvertimeHours}h</div>
                <div className="text-muted small">Total OT Hours</div>
              </div>
            </div>
            <div className="col-md-3">
              <div className="card border-0 shadow-sm p-3 text-center">
                <div className="fs-3 fw-bold text-success">₹{Number(summary.totalAmount).toFixed(2)}</div>
                <div className="text-muted small">Total OT Payout</div>
              </div>
            </div>
            <div className="col-md-3">
              <div className="card border-0 shadow-sm p-3 text-center">
                <div className="fs-3 fw-bold text-primary">{summary.entries?.length ?? 0}</div>
                <div className="text-muted small">OT Entries</div>
              </div>
            </div>
            <div className="col-md-3">
              <div className="card border-0 shadow-sm p-3 text-center">
                <span className={`badge fs-6 ${summary.overallStatus === 'SETTLED' ? 'badge-settled' : 'badge-pending'}`}>
                  {summary.overallStatus}
                </span>
                <div className="text-muted small mt-1">Settlement Status</div>
              </div>
            </div>
          </div>

          <div className="card table-card">
            <div className="card-header bg-white border-0 py-3">
              <h6 className="fw-bold mb-0">
                OT Entries for {summary.workerName} — {monthNames[summary.month - 1]} {summary.year}
              </h6>
            </div>
            <div className="table-responsive">
              <table className="table table-hover mb-0">
                <thead>
                  <tr>
                    <th>Date</th><th>OT Hours</th><th>OT Rate (₹/hr)</th>
                    <th>Amount (₹)</th><th>Status</th>
                  </tr>
                </thead>
                <tbody>
                  {summary.entries?.length === 0
                    ? <tr><td colSpan={5} className="text-center py-3 text-muted">No overtime entries</td></tr>
                    : summary.entries?.map(e => (
                      <tr key={e.id}>
                        <td>{new Date(e.overtimeDate).toLocaleDateString('en-IN')}</td>
                        <td><strong>{e.overtimeHours}h</strong></td>
                        <td>₹{Number(e.overtimeRate).toFixed(2)}</td>
                        <td className="text-success fw-bold">₹{Number(e.amount).toFixed(2)}</td>
                        <td>
                          <span className={`badge ${e.settlementStatus === 'SETTLED' ? 'badge-settled' : 'badge-pending'}`}>
                            {e.settlementStatus}
                          </span>
                        </td>
                      </tr>
                    ))}
                </tbody>
                {summary.entries?.length > 0 && (
                  <tfoot>
                    <tr className="table-light fw-bold">
                      <td>Total</td>
                      <td>{summary.totalOvertimeHours}h</td>
                      <td>—</td>
                      <td className="text-success">₹{Number(summary.totalAmount).toFixed(2)}</td>
                      <td></td>
                    </tr>
                  </tfoot>
                )}
              </table>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}
