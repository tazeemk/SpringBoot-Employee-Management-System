import React from 'react';

export default function AlertMsg({ type = 'danger', message, onClose }) {
  if (!message) return null;
  return (
    <div className={`alert alert-${type} alert-dismissible fade show`} role="alert">
      <i className={`bi bi-${type === 'danger' ? 'exclamation-triangle' : type === 'success' ? 'check-circle' : 'info-circle'}-fill me-2`}></i>
      {message}
      {onClose && <button type="button" className="btn-close" onClick={onClose}></button>}
    </div>
  );
}
