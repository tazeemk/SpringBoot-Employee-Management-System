import React, { useEffect, useState, useCallback } from 'react';
import { getSites, createSite, updateSite, deleteSite } from '../../api';
import AlertMsg from '../../components/AlertMsg';

const emptyForm = { siteName: '', location: '', active: true };

export default function Sites() {
  const [sites, setSites] = useState([]);
  const [loading, setLoading] = useState(true);
  const [search, setSearch] = useState('');
  const [alert, setAlert] = useState(null);
  const [modalMode, setModalMode] = useState(null);
  const [form, setForm] = useState(emptyForm);
  const [editId, setEditId] = useState(null);
  const [saving, setSaving] = useState(false);

  const fetchSites = useCallback(() => {
    setLoading(true);
    getSites().then(r => setSites(r.data)).finally(() => setLoading(false));
  }, []);

  useEffect(() => { fetchSites(); }, [fetchSites]);

  const filtered = sites.filter(s =>
    s.siteName.toLowerCase().includes(search.toLowerCase()) ||
    s.location.toLowerCase().includes(search.toLowerCase())
  );

  const openAdd = () => { setForm(emptyForm); setModalMode('add'); setAlert(null); };
  const openEdit = (s) => {
    setForm({ siteName: s.siteName, location: s.location, active: s.active });
    setEditId(s.id); setModalMode('edit'); setAlert(null);
  };

  const handleSave = async () => {
    setSaving(true);
    try {
      if (modalMode === 'add') await createSite(form);
      else await updateSite(editId, form);
      setModalMode(null);
      fetchSites();
      setAlert({ type: 'success', msg: `Site ${modalMode === 'add' ? 'created' : 'updated'} successfully.` });
    } catch (e) {
      setAlert({ type: 'danger', msg: e.response?.data?.message || 'Failed to save site.' });
    } finally { setSaving(false); }
  };

  const handleDelete = async (id, name) => {
    if (!window.confirm(`Deactivate site "${name}"?`)) return;
    try {
      await deleteSite(id);
      fetchSites();
      setAlert({ type: 'success', msg: 'Site deactivated.' });
    } catch (e) {
      setAlert({ type: 'danger', msg: 'Failed to deactivate site.' });
    }
  };

  return (
    <div>
      <div className="d-flex align-items-center justify-content-between mb-3">
        <div>
          <h4 className="fw-bold mb-0">Sites</h4>
          <small className="text-muted">Manage construction sites</small>
        </div>
        <button className="btn btn-cwms" onClick={openAdd}>
          <i className="bi bi-plus-circle me-1"></i>Add Site
        </button>
      </div>

      <AlertMsg type={alert?.type} message={alert?.msg} onClose={() => setAlert(null)} />

      <div className="row g-3 mb-3">
        <div className="col-md-4">
          <div className="card border-0 shadow-sm p-3 text-center">
            <div className="fs-3 fw-bold text-primary">{sites.length}</div>
            <div className="text-muted small">Total Sites</div>
          </div>
        </div>
        <div className="col-md-4">
          <div className="card border-0 shadow-sm p-3 text-center">
            <div className="fs-3 fw-bold text-success">{sites.filter(s => s.active).length}</div>
            <div className="text-muted small">Active Sites</div>
          </div>
        </div>
        <div className="col-md-4">
          <div className="card border-0 shadow-sm p-3 text-center">
            <div className="fs-3 fw-bold text-danger">{sites.filter(s => !s.active).length}</div>
            <div className="text-muted small">Inactive Sites</div>
          </div>
        </div>
      </div>

      <div className="card table-card">
        <div className="card-header bg-white py-3 border-0">
          <input className="form-control w-50" placeholder="🔍 Search by name or location..."
            value={search} onChange={e => setSearch(e.target.value)} />
        </div>
        <div className="table-responsive">
          {loading
            ? <div className="spinner-overlay"><div className="spinner-border text-warning"></div></div>
            : (
            <table className="table table-hover mb-0">
              <thead>
                <tr><th>#</th><th>Site Name</th><th>Location</th><th>Status</th><th>Actions</th></tr>
              </thead>
              <tbody>
                {filtered.length === 0
                  ? <tr><td colSpan={5} className="text-center py-4 text-muted">No sites found</td></tr>
                  : filtered.map((s, i) => (
                    <tr key={s.id}>
                      <td className="text-muted small">{i + 1}</td>
                      <td className="fw-semibold">
                        <i className="bi bi-building me-2 text-muted"></i>{s.siteName}
                      </td>
                      <td><i className="bi bi-geo-alt me-1 text-muted"></i>{s.location}</td>
                      <td>
                        <span className={`badge ${s.active ? 'badge-active' : 'badge-inactive'}`}>
                          {s.active ? 'Active' : 'Inactive'}
                        </span>
                      </td>
                      <td>
                        <button className="btn btn-sm btn-outline-primary me-1" onClick={() => openEdit(s)}>
                          <i className="bi bi-pencil"></i>
                        </button>
                        <button className="btn btn-sm btn-outline-danger" onClick={() => handleDelete(s.id, s.siteName)}>
                          <i className="bi bi-x-circle"></i>
                        </button>
                      </td>
                    </tr>
                  ))}
              </tbody>
            </table>
          )}
        </div>
      </div>

      {modalMode && (
        <div className="modal show d-block" style={{ background: 'rgba(0,0,0,0.5)' }}>
          <div className="modal-dialog">
            <div className="modal-content">
              <div className="modal-header border-0">
                <h5 className="modal-title fw-bold">
                  {modalMode === 'add' ? 'Add New Site' : 'Edit Site'}
                </h5>
                <button className="btn-close" onClick={() => setModalMode(null)}></button>
              </div>
              <div className="modal-body">
                <div className="mb-3">
                  <label className="form-label small fw-semibold">Site Name *</label>
                  <input className="form-control" value={form.siteName}
                    onChange={e => setForm({...form, siteName: e.target.value})} />
                </div>
                <div className="mb-3">
                  <label className="form-label small fw-semibold">Location *</label>
                  <input className="form-control" value={form.location}
                    onChange={e => setForm({...form, location: e.target.value})} />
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
                  {saving && <span className="spinner-border spinner-border-sm me-1"></span>}
                  {modalMode === 'add' ? 'Create Site' : 'Save Changes'}
                </button>
              </div>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}
