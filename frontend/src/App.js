import React from 'react';
import { BrowserRouter as Router, Routes, Route, Navigate, Outlet } from 'react-router-dom';
import { ThemeProvider, createTheme } from '@mui/material/styles';
import CssBaseline from '@mui/material/CssBaseline';

// Your original components
import NavbarSE from './components/NavbarSE';
import Home from './pages/Home';
import PurchaseOrders from './pages/PurchaseOrders';
import SellOrders from './pages/SellOrders';

// Friend's components
import './App.css';
import "bootstrap/dist/css/bootstrap.min.css";
import Navbar from './layout/Navbar';
import NavbarSK from './layout/NavbarSK';
import SearchWithFilters from './pages/Homes';
import AddUser from './users/AddUser';
import Transactions from './FinanceManager/Transactions';
import PendingOrders from './FinanceManager/PendingOrders';
import Orders from './StoreKeeper/Orders';
import Inventory from './StoreKeeper/Inventory';

// COO components
import COOLayout from './layout/COOLayout';
import COOHome from './pages/CooHome';
import ValidatedOrders from './Coo/ValidatedOrders';
import UserManagement from './Coo/UserManagement';

// Sales Manager components
import SalesManagerLayout from './layout/SalesManagerLayout';
import SalesManagerHome from './pages/SmHome';
import SalesManagerPendingOrders from './Salesmanager/PendingOrders';
import RejectedOrders from './Salesmanager/RejectedOrders';

// Layouts for friend's routes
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

// MUI Theme (your original)
const theme = createTheme({
  palette: {
    mode: 'dark',
    primary: {
      main: '#0c47dc',
      light: '#0e52f5',
      dark: '#07279b',
    },
    secondary: {
      main: '#F05D0E',
      light: '#ff6b1a',
      dark: '#c44a0b',
    },
    success: {
      main: '#96f413',
    },
    error: {
      main: '#F05D0E',
    },
    background: {
      default: '#000000', // <-- set to black
      paper: '#000000',   // <-- set to black
    },
    text: {
      primary: '#ffffff',
      secondary: '#a0a8c0',
    },
  },
  typography: {
    fontFamily: '"Segoe UI", "Roboto", -apple-system, sans-serif',
    h1: { fontWeight: 600, letterSpacing: '0.5px' },
    h2: { fontWeight: 600, letterSpacing: '0.5px' },
    h3: { fontWeight: 600, letterSpacing: '0.5px' },
    h4: { fontWeight: 600, letterSpacing: '0.5px' },
    h5: { fontWeight: 600, letterSpacing: '0.5px' },
    h6: { fontWeight: 600, letterSpacing: '0.5px' },
  },
  components: {
    MuiButton: {
      styleOverrides: {
        root: {
          textTransform: 'none',
          borderRadius: 8,
          fontWeight: 600,
          letterSpacing: '0.3px',
          padding: '0.7rem 1.5rem',
          minWidth: '150px',
          transition: 'all 0.25s ease',
          '&:hover': { transform: 'translateY(-2px)' },
        },
        contained: {
          boxShadow: '0 2px 10px rgba(12, 71, 220, 0.3)',
          '&:hover': { boxShadow: '0 4px 15px rgba(12, 71, 220, 0.4)' },
        },
        containedSecondary: {
          boxShadow: '0 2px 10px rgba(240, 93, 14, 0.3)',
          '&:hover': { boxShadow: '0 4px 15px rgba(240, 93, 14, 0.4)' },
        },
      },
    },
    MuiPaper: {
      styleOverrides: {
        root: {
          borderRadius: 16,
          backgroundImage: 'linear-gradient(130deg, rgba(10, 5, 75, 0.249) 60%, #4d1d03 100%)',
          border: '1px solid rgba(29, 7, 155, 0.623)',
          backdropFilter: 'blur(4px)',
          boxShadow: '0 8px 32px rgba(0, 0, 0, 0.3)',
        },
      },
    },
    MuiCard: {
      styleOverrides: {
        root: {
          borderRadius: 16,
          backgroundImage: 'linear-gradient(130deg, rgba(10, 5, 75, 0.249) 60%, #4d1d03 100%)',
          border: '1px solid rgba(29, 7, 155, 0.623)',
          backdropFilter: 'blur(4px)',
          boxShadow: '0 8px 32px rgba(0, 0, 0, 0.3)',
          transition: 'all 0.3s ease',
          '&:hover': {
            transform: 'translateY(-5px)',
            boxShadow: '0 8px 30px rgba(188, 69, 4, 0.655)',
          },
        },
      },
    },
    MuiTextField: {
      styleOverrides: {
        root: {
          '& .MuiOutlinedInput-root': {
            backgroundColor: 'rgba(255, 255, 255, 0.08)',
            borderRadius: 8,
            '& fieldset': { borderColor: 'rgba(204, 204, 204, 0.3)' },
            '&:hover fieldset': { borderColor: '#96f413' },
            '&.Mui-focused fieldset': {
              borderColor: '#96f413',
              boxShadow: '0 0 0 2px rgba(150, 244, 19, 0.2)',
            },
          },
          '& .MuiInputLabel-root': { color: '#a0a8c0' },
          '& .MuiInputBase-input': { color: '#ffffff' },
        },
      },
    },
    MuiTableCell: {
      styleOverrides: {
        root: {
          borderBottom: '1px solid rgba(255, 255, 255, 0.1)',
          color: '#e0e0e0',
        },
        head: {
          fontWeight: 600,
          color: '#ffffff',
        },
      },
    },
    MuiTableRow: {
      styleOverrides: {
        root: {
          '&:hover': { backgroundColor: 'rgba(255, 255, 255, 0.05)' },
        },
      },
    },
    MuiDialog: {
      styleOverrides: {
        paper: {
          backgroundImage: 'linear-gradient(130deg, rgba(10, 5, 75, 0.249) 60%, #4d1d03 100%)',
          border: '1px solid rgba(29, 7, 155, 0.623)',
        },
      },
    },
  },
  shape: { borderRadius: 16 },
});

function App() {
  return (
    <ThemeProvider theme={theme}>
      <CssBaseline />
      <Router>
        <Routes>
          {/* Redirect root to /coo (friend's default) */}
          <Route path="/" element={<Navigate to="/coo" replace />} />

          {/* Your original SE (Sales Executive) routes with NavbarSE and MUI layout */}
          <Route
            path="/se/*"
            element={
              <div style={{
                display: 'flex',
                flexDirection: 'column',
                minHeight: '100vh',
                backgroundColor: '#000', // <-- set to black
              }}>
                <NavbarSE />
                <main style={{ flex: 1 }}>
                  <Routes>
                    <Route path="home" element={<Home />} />
                    <Route path="purchase-orders" element={<PurchaseOrders />} />
                    <Route path="sell-orders" element={<SellOrders />} />
                  </Routes>
                </main>
              </div>
            }
          />

          {/* Finance Manager Routes */}
          <Route element={<FinanceLayout />}>
            <Route path="/finance" element={<SearchWithFilters />} />
            <Route path="/finance/addUser" element={<AddUser />} />
            <Route path="/finance/history" element={<Transactions />} />
            <Route path="/finance/pendingOrders" element={<PendingOrders />} />
          </Route>

          {/* Store Keeper Routes */}
          <Route element={<SKLayout />}>
            <Route path="/SK" element={<SearchWithFilters />} />
            <Route path="/SK/orders" element={<Orders />} />
            <Route path="/SK/inventory" element={<Inventory />} />
          </Route>

          {/* COO Routes */}
          <Route path="/coo" element={<COOLayout />}>
            <Route index element={<COOHome />} />
            <Route path="validated-orders" element={<ValidatedOrders />} />
            <Route path="user-management" element={<UserManagement />} />
          </Route>

          {/* Sales Manager Routes */}
          <Route path="/sales-manager" element={<SalesManagerLayout />}>
            <Route index element={<SalesManagerHome />} />
            <Route path="pending-orders" element={<SalesManagerPendingOrders />} />
            <Route path="rejected-orders" element={<RejectedOrders />} />
          </Route>
        </Routes>
      </Router>
    </ThemeProvider>
  );
}

export default App;
