
import './App.css';
import "../node_modules/bootstrap/dist/css/bootstrap.min.css";
import Navbar from './layout/Navbar';
import NavbarSK from './layout/NavbarSK';
import SearchWithFilters from './pages/Homes';
import AddUser from './users/AddUser';
import Transactions from './FinanceManager/Transactions';
import PendingOrders from './FinanceManager/PendingOrders';
import Orders from './StoreKeeper/Orders';
import Inventory from './StoreKeeper/Inventory';

import { BrowserRouter as Router, Routes, Route } from 'react-router-dom';
import { Outlet } from 'react-router-dom';


export const FinanceLayout = () => (
  <div className="app-content">
    <Navbar />
    <Outlet />
  </div>
);

export const SKLayout = () => (
  <div className="app-content">
    <NavbarSK />
    <Outlet />
  </div>
);

// App.js
function App() {
  return (
    <Router>
      <Routes>
        <Route element={<FinanceLayout />}>
          <Route path="/" element={<SearchWithFilters />} />
          <Route path="/addUser" element={<AddUser />} />
          <Route path="/history" element={<Transactions />} />
          <Route path="/pendingOrders" element={<PendingOrders />} />
        </Route>

        <Route element={<SKLayout />}>
          <Route path="/SK" element={<SearchWithFilters />} />
          <Route path="/SK/orders" element={<Orders />} />
          <Route path="/SK/inventory" element={<Inventory />} />
          {/* Add more SK routes here */}
        </Route>
      </Routes>
    </Router>
  );
};

export default App;
