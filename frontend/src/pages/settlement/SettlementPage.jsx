import React, { useEffect, useState } from 'react';
import { getWorkers, getOvertimeSummary, settleOvertime } from '../../api';
import AlertMsg from '../../components/AlertMsg';

export default function SettlementPage() {
  const [workers, setWorkers] = useState([]);
  const [selectedWorker, setSelectedWorker] = useState('');
  const [summary, setSummary] = useState(null);
  const [loadingSummary, setLoadingSummary] = useState(false);
  const [settling, setSettling] = useState(false);
  const [alert, setAlert] = useState(null);
  const [result, setResult] = useState(null);

  const now = new Date();
  // Default to previous month (cannot settle current month)
  const prevMonth = now.getMonth() === 0
    ? { year: now.getFullYear() - 1, month: 12 }
    : { year: now.getFullYear(), month: now.getMonth() };

  const [year, setYear] = useState(prevMonth.year);
  const [month, setMonth] = useState(prevMonth.month);

  const monthNames = ['Jan','Feb','Mar','Apr','May','Jun','Jul','Aug','Sep','Oct','Nov','Dec'];

  useEffect(() => {
    getWorkers().then(r => setWorkers(r.data.filter(w => w.active)));
  }, []);

  const fetchSummary = async () => {
    if (!selectedWorker) return;
    setLoadingSummary(true); setAlert(null); setSummary(null); setResult(null);
    try {
      const r = await getOvertimeSummary(selectedWorker, year, month);
      setSummary(r.data);
    } catch (e) {
      setAlert({ type: 'danger', msg: e.response?.data?.message || 'Failed to load summary.' });
    } finally { setLoadingSummary(false); }
  };

  const handleSettle = async () => {
    if (!window.confirm(`Settle overtime for ${summary?.workerName} for ${monthNames[month-1]} ${year}?\nThis action cannot be undone.`)) return;
    setSettling(true); setAlert(null);
    try {
      const r = await settleOvertime(selectedWorker, year, month);
      setResult(r.data);
      setSummary(null);
      setAlert({ type: 'success', msg: `✅ Settlement complete! Total payout: ₹${Number(r.data.totalPayout).toFixed(2)}` });
    } catch (e) {
      setAlert({ type: 'danger', msg: e.response?.data?.message || 'Settlement failed.' });
    } finally { setSettling(false); }
  };

  const isCurrentMonth = year === now.getFullYear() && month === (now.getMonth() + 1);
  const hasPending = summary?.entries?.some(e => e.settlementStatus === 'PENDING');

  return (
    <div>
      <h4 className="fw-bold mb-1">Overtime Settlement</h4>
      <p className="text-muted small mb-4">Settle previous month overtime for payroll processing</p>

      <div className="alert alert-info py-2 small mb-4">
        <i className="bi bi-info-circle me-2"></i>
        <strong>Rules:</strong> You can only settle <strong>previous months</strong>. Current month settlement is not allowed.
        Settled entries cannot be modified.
      </div>

      <AlertMsg type={alert?.type} message={alert?.msg} onClose={() => setAlert(null)} />

      <div className="card border-0 shadow-sm mb-4">
        <div className="card-body">
          <div className="row g-3 align-items-end">
            <div className="col-md-4">
              <label className="form-label small fw-semibold">Worker</label>
              <select className="form-select" value={selectedWorker}
                onChange={e => { setSelectedWorker(e.target.value); setSummary(null); setResult(null); }}>
                <option value="">-- Select Worker --</option>
                {workers.map(w => <option key={w.id} value={w.id}>{w.name} ({w.designation})</option>)}
              </select>
            </div>
            <div className="col-md-2">
              <label className="form-label small fw-semibold">Year</label>
              <select className="form-select" value={year} onChange={e => setYear(Number(e.target.value))}>
                {[now.getFullYear() - 1, now.getFullYear()].map(y => <option key={y} value={y}>{y}</option>)}
              </select>
            </div>
            <div className="col-md-3">
              <label className="form-label small fw-semibold">Month</label>
              <select className="form-select" value={month} onChange={e => setMonth(Number(e.target.value))}>
                {monthNames.map((m, i) => <option key={i+1} value={i+1}>{m}</option>)}
              </select>
            </div>
            <div className="col-md-3">
              <button className="btn btn-outline-primary w-100" onClick={fetchSummary}
                disabled={!selectedWorker || loadingSummary}>
                {loadingSummary && <span className="spinner-border spinner-border-sm me-1"></span>}
                <i className="bi bi-search me-1"></i>Load Summary
              </button>
            </div>
          </div>
        </div>
      </div>

      {isCurrentMonth && (
        <div className="alert alert-warning">
          <i className="bi bi-exclamation-triangle me-2"></i>
          <strong>Cannot settle current month.</strong> Please select a previous month.
        </div>
      )}

      {summary && (
        <div>
          <div className="row g-3 mb-4">
            {[
              { label: 'Worker', value: summary.workerName, icon: 'bi-person-fill', color: 'text-primary' },
              { label: 'Period', value: `${monthNames[summary.month-1]} ${summary.year}`, icon: 'bi-calendar3', color: 'text-info' },
              { label: 'Total OT Hours', value: `${summary.totalOvertimeHours}h`, icon: 'bi-clock', color: 'text-warning' },
              { label: 'Total Payout', value: `₹${Number(summary.totalAmount).toFixed(2)}`, icon: 'bi-cash', color: 'text-success' },
            ].map(({ label, value, icon, color }) => (
              <div key={label} className="col-md-3">
                <div className="card border-0 shadow-sm p-3 text-center">
                  <i className={`bi ${icon} ${color} fs-3 mb-1`}></i>
                  <div className="fw-bold">{value}</div>
                  <div className="text-muted small">{label}</div>
                </div>
              </div>
            ))}
          </div>

          <div className="card table-card mb-4">
            <div className="table-responsive">
              <table className="table table-hover mb-0">
                <thead>
                  <tr><th>Date</th><th>OT Hours</th><th>Rate (₹/hr)</th><th>Amount (₹)</th><th>Status</th></tr>
                </thead>
                <tbody>
                  {summary.entries?.map(e => (
                    <tr key={e.id}>
                      <td>{new Date(e.overtimeDate).toLocaleDateString('en-IN')}</td>
                      <td>{e.overtimeHours}h</td>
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
                <tfoot className="table-light fw-bold">
                  <tr>
                    <td colSpan={3}>Total Payout</td>
                    <td className="text-success">₹{Number(summary.totalAmount).toFixed(2)}</td>
                    <td></td>
                  </tr>
                </tfoot>
              </table>
            </div>
          </div>

          {!isCurrentMonth && hasPending && (
            <div className="text-end">
              <button className="btn btn-success btn-lg" onClick={handleSettle} disabled={settling}>
                {settling && <span className="spinner-border spinner-border-sm me-2"></span>}
                <i className="bi bi-check-circle me-2"></i>
                Settle ₹{Number(summary.totalAmount).toFixed(2)} for {monthNames[month-1]} {year}
              </button>
            </div>
          )}

          {!hasPending && (
            <div className="alert alert-success">
              <i className="bi bi-check-circle-fill me-2"></i>
              All overtime entries for this period are already settled.
            </div>
          )}
        </div>
      )}

      {result && (
        <div className="card border-success border-2 shadow-sm">
          <div className="card-body text-center py-4">
            <i className="bi bi-check-circle-fill text-success" style={{ fontSize: '3rem' }}></i>
            <h4 className="mt-3 fw-bold">Settlement Complete!</h4>
            <p className="text-muted">{result.message}</p>
            <div className="display-6 fw-bold text-success">₹{Number(result.totalPayout).toFixed(2)}</div>
            <div className="text-muted small">{result.entriesSettled} entries settled</div>
          </div>
        </div>
      )}
    </div>
  );
}
