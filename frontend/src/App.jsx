import React from 'react';
import { BrowserRouter, Routes, Route, Navigate } from 'react-router-dom';
import { AuthProvider, useAuth } from './context/AuthContext';
import Layout from './components/Layout';
import Login from './pages/Login';
import Dashboard from './pages/Dashboard';
import Workers from './pages/workers/Workers';
import Sites from './pages/sites/Sites';
import AttendancePage from './pages/attendance/AttendancePage';
import ActiveWorkers from './pages/attendance/ActiveWorkers';
import OvertimeDashboard from './pages/overtime/OvertimeDashboard';
import SettlementPage from './pages/settlement/SettlementPage';
import NotFound from './pages/errors/NotFound';
import Unauthorized from './pages/errors/Unauthorized';
import 'bootstrap/dist/css/bootstrap.min.css';
import 'bootstrap-icons/font/bootstrap-icons.css';
import './index.css';

const PrivateRoute = ({ children }) => {
  const { user } = useAuth();
  return user ? children : <Navigate to="/login" replace />;
};

export default function App() {
  return (
    <AuthProvider>
      <BrowserRouter>
        <Routes>
          <Route path="/login" element={<Login />} />
          <Route path="/401" element={<Unauthorized />} />
          <Route path="/" element={<PrivateRoute><Layout /></PrivateRoute>}>
            <Route index element={<Navigate to="/dashboard" replace />} />
            <Route path="dashboard" element={<Dashboard />} />
            <Route path="workers" element={<Workers />} />
            <Route path="sites" element={<Sites />} />
            <Route path="attendance" element={<AttendancePage />} />
            <Route path="active-workers" element={<ActiveWorkers />} />
            <Route path="overtime" element={<OvertimeDashboard />} />
            <Route path="settlement" element={<SettlementPage />} />
          </Route>
          <Route path="*" element={<NotFound />} />
        </Routes>
      </BrowserRouter>
    </AuthProvider>
  );
}
