import React from 'react';
import { BrowserRouter as Router, Routes, Route, Navigate } from 'react-router-dom';
import './App.css';

// Layout components
import COOLayout from './layout/COOLayout';
import SalesManagerLayout from './layout/SalesManagerLayout';

// COO components
import COOHome from './pages/CooHome';
import ValidatedOrders from './Coo/ValidatedOrders';
import UserManagement from './Coo/UserManagement';

// Sales Manager components
import SalesManagerHome from './pages/SmHome';
import PendingOrders from './Salesmanager/PendingOrders';
import RejectedOrders from './Salesmanager/RejectedOrders';

function App() {
  return (
    <Router>
      <Routes>
        <Route path="/" element={<Navigate to="/coo" replace />} />
        
        {/* COO Routes */}
        <Route path="/coo" element={<COOLayout />}>
          <Route index element={<COOHome />} />
          <Route path="validated-orders" element={<ValidatedOrders />} />
          <Route path="user-management" element={<UserManagement />} />
        </Route>

        {/* Sales Manager Routes */}
        <Route path="/sales-manager" element={<SalesManagerLayout />}>
          <Route index element={<SalesManagerHome />} />
          <Route path="pending-orders" element={<PendingOrders />} />
          <Route path="rejected-orders" element={<RejectedOrders />} />
        </Route>
      </Routes>
    </Router>
  );
}

export default App;
