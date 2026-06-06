import React, { useEffect, useState, useCallback } from 'react';
import { getWorkers, createWorker, updateWorker, deleteWorker } from '../../api';
import AlertMsg from '../../components/AlertMsg';

const DESIGNATIONS = ['Mason', 'Electrician', 'Plumber', 'Helper', 'Supervisor'];

const emptyForm = { name: '', phone: '', designation: 'Mason', dailyWageRate: '', active: true };

export default function Workers() {
  const [workers, setWorkers] = useState([]);
  const [loading, setLoading] = useState(true);
  const [search, setSearch] = useState('');
  const [alert, setAlert] = useState(null);
  const [modalMode, setModalMode] = useState(null); // 'add' | 'edit'
  const [form, setForm] = useState(emptyForm);
  const [editId, setEditId] = useState(null);
  const [saving, setSaving] = useState(false);

  const fetchWorkers = useCallback(() => {
    setLoading(true);
    getWorkers().then(r => setWorkers(r.data)).finally(() => setLoading(false));
  }, []);

  useEffect(() => { fetchWorkers(); }, [fetchWorkers]);

  const filtered = workers.filter(w =>
    w.name.toLowerCase().includes(search.toLowerCase()) ||
    w.phone.includes(search) ||
    w.designation.toLowerCase().includes(search.toLowerCase())
  );

  const openAdd = () => { setForm(emptyForm); setModalMode('add'); setAlert(null); };
  const openEdit = (w) => {
    setForm({ name: w.name, phone: w.phone, designation: w.designation,
               dailyWageRate: w.dailyWageRate, active: w.active });
    setEditId(w.id); setModalMode('edit'); setAlert(null);
  };

  const handleSave = async () => {
    setSaving(true);
    try {
      if (modalMode === 'add') await createWorker(form);
      else await updateWorker(editId, form);
      setModalMode(null);
      fetchWorkers();
      setAlert({ type: 'success', msg: `Worker ${modalMode === 'add' ? 'added' : 'updated'} successfully.` });
    } catch (e) {
      setAlert({ type: 'danger', msg: e.response?.data?.message || 'Failed to save worker.' });
    } finally { setSaving(false); }
  };

  const handleDelete = async (id, name) => {
    if (!window.confirm(`Deactivate worker "${name}"?`)) return;
    try {
      await deleteWorker(id);
      fetchWorkers();
      setAlert({ type: 'success', msg: `Worker deactivated.` });
    } catch (e) {
      setAlert({ type: 'danger', msg: 'Failed to deactivate worker.' });
    }
  };

  return (
    <div>
      <div className="d-flex align-items-center justify-content-between mb-3">
        <div>
          <h4 className="fw-bold mb-0">Workers</h4>
          <small className="text-muted">Manage construction workforce</small>
        </div>
        <button className="btn btn-cwms" onClick={openAdd}>
          <i className="bi bi-plus-circle me-1"></i>Add Worker
        </button>
      </div>

      <AlertMsg type={alert?.type} message={alert?.msg} onClose={() => setAlert(null)} />

      <div className="card table-card">
        <div className="card-header bg-white py-3 border-0">
          <input className="form-control w-50" placeholder="🔍 Search by name, phone or designation..."
            value={search} onChange={e => setSearch(e.target.value)} />
        </div>
        <div className="table-responsive">
          {loading
            ? <div className="spinner-overlay"><div className="spinner-border text-warning"></div></div>
            : (
            <table className="table table-hover mb-0">
              <thead>
                <tr>
                  <th>#</th><th>Name</th><th>Phone</th><th>Designation</th>
                  <th>Daily Rate (₹)</th><th>Status</th><th>Actions</th>
                </tr>
              </thead>
              <tbody>
                {filtered.length === 0
                  ? <tr><td colSpan={7} className="text-center py-4 text-muted">No workers found</td></tr>
                  : filtered.map((w, i) => (
                    <tr key={w.id}>
                      <td className="text-muted small">{i + 1}</td>
                      <td className="fw-semibold">{w.name}</td>
                      <td>{w.phone}</td>
                      <td><span className="badge bg-secondary">{w.designation}</span></td>
                      <td>₹{Number(w.dailyWageRate).toFixed(2)}</td>
                      <td>
                        <span className={`badge ${w.active ? 'badge-active' : 'badge-inactive'}`}>
                          {w.active ? 'Active' : 'Inactive'}
                        </span>
                      </td>
                      <td>
                        <button className="btn btn-sm btn-outline-primary me-1" onClick={() => openEdit(w)}>
                          <i className="bi bi-pencil"></i>
                        </button>
                        <button className="btn btn-sm btn-outline-danger" onClick={() => handleDelete(w.id, w.name)}>
                          <i className="bi bi-person-x"></i>
                        </button>
                      </td>
                    </tr>
                  ))}
              </tbody>
            </table>
          )}
        </div>
      </div>

      {/* Modal */}
      {modalMode && (
        <div className="modal show d-block" style={{ background: 'rgba(0,0,0,0.5)' }}>
          <div className="modal-dialog">
            <div className="modal-content">
              <div className="modal-header border-0 pb-0">
                <h5 className="modal-title fw-bold">
                  {modalMode === 'add' ? 'Add New Worker' : 'Edit Worker'}
                </h5>
                <button className="btn-close" onClick={() => setModalMode(null)}></button>
              </div>
              <div className="modal-body">
                <div className="mb-3">
                  <label className="form-label small fw-semibold">Full Name *</label>
                  <input className="form-control" value={form.name}
                    onChange={e => setForm({...form, name: e.target.value})} />
                </div>
                <div className="mb-3">
                  <label className="form-label small fw-semibold">Phone *</label>
                  <input className="form-control" value={form.phone} maxLength={10}
                    onChange={e => setForm({...form, phone: e.target.value})} />
                </div>
                <div className="mb-3">
                  <label className="form-label small fw-semibold">Designation *</label>
                  <select className="form-select" value={form.designation}
                    onChange={e => setForm({...form, designation: e.target.value})}>
                    {DESIGNATIONS.map(d => <option key={d}>{d}</option>)}
                  </select>
                </div>
                <div className="mb-3">
                  <label className="form-label small fw-semibold">Daily Wage Rate (₹) *</label>
                  <input type="number" className="form-control" value={form.dailyWageRate} step="0.01"
                    onChange={e => setForm({...form, dailyWageRate: e.target.value})} />
                </div>
                <div className="form-check form-switch">
                  <input className="form-check-input" type="checkbox" checked={form.active}
                    onChange={e => setForm({...form, active: e.target.checked})} />
                  <label className="form-check-label small">Active</label>
                </div>
              </div>
              <div className="modal-footer border-0">
                <button className="btn btn-light" onClick={() => setModalMode(null)}>Cancel</button>
                <button className="btn btn-cwms" onClick={handleSave} disabled={saving}>
                  {saving ? <span className="spinner-border spinner-border-sm me-1"></span> : null}
                  {modalMode === 'add' ? 'Add Worker' : 'Save Changes'}
                </button>
              </div>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}
