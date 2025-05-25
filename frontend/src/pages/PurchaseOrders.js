import React, { useState, useEffect } from 'react';
import {
  Container,
  Paper,
  Typography,
  Button,
  TextField,
  Select,
  MenuItem,
  FormControl,
  InputLabel,
  Grid,
  Table,
  TableBody,
  TableCell,
  TableContainer,
  TableHead,
  TableRow,
  IconButton,
  Dialog,
  DialogTitle,
  DialogContent,
  DialogActions,
  Box,
  Alert,
  Pagination,
  CircularProgress,
  InputAdornment,
  Chip
} from '@mui/material';
import {
  Add as AddIcon,
  Edit as EditIcon,
  Delete as DeleteIcon,
  Visibility as ViewIcon,
  Download as DownloadIcon,
  FilterList as FilterListIcon,
  Search as SearchIcon,
  CalendarToday as CalendarTodayIcon,
  ListAlt as ListAltIcon,
  Person as PersonIcon,
  Warning as WarningIcon,
  Pending as PendingIcon,
  CheckCircle as CheckCircleIcon,
  Cancel as CancelIcon,
  Close as CloseIcon,
  Email as EmailIcon
} from '@mui/icons-material';
import axios from 'axios';

const API_URL = 'http://localhost:8080/api/v1';

const PurchaseOrders = () => {
  const [orders, setOrders] = useState([]);
  const [filteredOrders, setFilteredOrders] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [openModal, setOpenModal] = useState(false);
  const [openDeleteModal, setOpenDeleteModal] = useState(false);
  const [selectedOrder, setSelectedOrder] = useState(null);
  const [currentPage, setCurrentPage] = useState(1);
  const [ordersPerPage] = useState(10);
  const [filters, setFilters] = useState({
    search: '',
    status: '',
    dateFrom: '',
    dateTo: ''
  });

  // Form state
  const [formData, setFormData] = useState({
    supplier: {
      supName: '',
      supVAT: '',
      supAddress: '',
      supEmail: '',
      supAccountNumber: '',
      supAccountBranch: ''
    },
    itemCode: '',
    quantity: '',
    rate: '',
    totalAmount: '',
    date: new Date().toISOString().split('T')[0],
    status: 'PENDING'
  });

  const [viewDialogOpen, setViewDialogOpen] = useState(false);
  const [selectedOrderForView, setSelectedOrderForView] = useState(null);
  const [itemOptions, setItemOptions] = useState([]);
  const [pendingOrders, setPendingOrders] = useState([]);
  const [checkResults, setCheckResults] = useState({});

  useEffect(() => {
    fetchOrders();
  }, []);

  useEffect(() => {
    // Fetch item options for dropdown
    const fetchItemOptions = async () => {
      try {
        const response = await axios.get(`${API_URL}/sell-items/options`);
        setItemOptions(response.data || []);
      } catch (err) {
        console.error('Failed to fetch item options:', err);
        setItemOptions([]);
      }
    };
    fetchItemOptions();
  }, []);

  useEffect(() => {
    // Fetch pending orders for validation
    const fetchPendingOrders = async () => {
      try {
        const response = await axios.get(`${API_URL}/SalesExecutive/orders/pending`, {
          headers: {
            'Content-Type': 'application/json',
            'Accept': 'application/json'
          }
        });
        setPendingOrders(response.data || []);
      } catch (err) {
        console.error('Failed to fetch pending orders:', err);
        setPendingOrders([]);
      }
    };
    fetchPendingOrders();
  }, []);

  const fetchOrders = async () => {
    try {
      setLoading(true);
      setError(null);

      const response = await axios.get(`${API_URL}/SalesExecutive/orders`, {
        headers: {
          'Content-Type': 'application/json',
          'Accept': 'application/json'
        },
        timeout: 5000
      });

      if (response.data) {
        setOrders(response.data);
        setFilteredOrders(response.data);
      } else {
        throw new Error('No data received from server');
      }
    } catch (err) {
      console.error('Error fetching orders:', err);
      let errorMessage = 'Failed to fetch orders';
      let errorDetails = '';

      if (err.code === 'ECONNABORTED') {
        errorMessage = 'Request timed out';
        errorDetails = 'The server took too long to respond. Please try again.';
      } else if (err.code === 'ERR_NETWORK') {
        errorMessage = 'No response from server';
        errorDetails = 'Please check your internet connection and ensure the server is running.';
      } else if (err.response) {
        errorMessage = `Error ${err.response.status}: ${err.response.data?.message || 'Server error'}`;
        errorDetails = 'The server responded with an error. Please try again later.';
      } else if (err.request) {
        errorMessage = 'No response from server';
        errorDetails = 'Please check your internet connection and ensure the server is running.';
      } else {
        errorMessage = err.message || 'An unexpected error occurred';
        errorDetails = 'Please try again or contact support if the problem persists.';
      }

      setError({ message: errorMessage, details: errorDetails });
      setOrders([]);
      setFilteredOrders([]);
    } finally {
      setLoading(false);
    }
  };

  const handleFilterChange = (e) => {
    const { name, value } = e.target;
    setFilters(prev => ({ ...prev, [name]: value }));
  };

  const applyFilters = () => {
    let filtered = [...orders];

    if (filters.search) {
      const searchTerm = filters.search.toLowerCase();
      filtered = filtered.filter(order =>
        order.supplier?.supName?.toLowerCase().includes(searchTerm) ||
        order.itemName?.toLowerCase().includes(searchTerm)
      );
    }

    if (filters.status) {
      filtered = filtered.filter(order =>
        order.status?.toLowerCase() === filters.status.toLowerCase()
      );
    }

    if (filters.dateFrom) {
      filtered = filtered.filter(order =>
        new Date(order.orderDate) >= new Date(filters.dateFrom)
      );
    }

    if (filters.dateTo) {
      filtered = filtered.filter(order =>
        new Date(order.orderDate) <= new Date(filters.dateTo)
      );
    }

    setFilteredOrders(filtered);
    setCurrentPage(1);
  };

  const resetFilters = () => {
    setFilters({
      search: '',
      status: '',
      dateFrom: '',
      dateTo: ''
    });
    setFilteredOrders(orders);
  };

  const handleFormChange = (e) => {
    const { name, value } = e.target;
    if (name.startsWith('supplier.')) {
      const supplierField = name.split('.')[1];
      setFormData(prev => ({
        ...prev,
        supplier: {
          ...prev.supplier,
          [supplierField]: value
        }
      }));
    } else if (name === 'itemCode') {
      setFormData(prev => ({
        ...prev,
        [name]: parseInt(value) // Convert to integer for backend
      }));
    } else if (name === 'quantity' || name === 'rate' || name === 'totalAmount') {
      setFormData(prev => ({
        ...prev,
        [name]: parseInt(value) // Convert to integer for backend
      }));
    } else {
      setFormData(prev => ({ ...prev, [name]: value }));
    }
  };

  const calculateTotal = () => {
    const quantity = parseInt(formData.quantity) || 0;
    const rate = parseInt(formData.rate) || 0;
    setFormData(prev => ({
      ...prev,
      totalAmount: (quantity * rate).toString()
    }));
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    try {
      // Validate required fields
      if (!formData.supplier.supName || !formData.supplier.supVAT || !formData.itemCode || !formData.quantity || !formData.rate) {
        setError({
          message: 'Validation Error',
          details: 'Please fill in all required fields',
          severity: 'error'
        });
        return;
      }

      // Validate numeric fields
      if (isNaN(parseInt(formData.supplier.supVAT)) ||
        isNaN(parseInt(formData.quantity)) ||
        isNaN(parseInt(formData.rate))) {
        setError({
          message: 'Validation Error',
          details: 'Please enter valid numbers for VAT, quantity, and rate',
          severity: 'error'
        });
        return;
      }

      const orderData = {
        poNumber: selectedOrder?.poNumber, // Include poNumber for updates
        supplier: {
          supName: formData.supplier.supName,
          supVAT: parseInt(formData.supplier.supVAT),
          supAddress: formData.supplier.supAddress || '',
          supEmail: formData.supplier.supEmail || '',
          supAccountNumber: formData.supplier.supAccountNumber || '',
          supAccountBranch: formData.supplier.supAccountBranch || ''
        },
        itemCode: {
          itemCode: parseInt(formData.itemCode)
        },
        quantity: parseInt(formData.quantity),
        rate: parseInt(formData.rate),
        totalAmount: parseInt(formData.totalAmount),
        date: formData.date,
        status: selectedOrder?.status || 'PENDING' // Preserve existing status for updates
      };

      console.log('Submitting order data:', orderData); // Debug log

      let response;
      if (selectedOrder) {
        // Update existing order
        response = await axios.put(`${API_URL}/UpdatePurchaseOrder/${selectedOrder.poNumber}`, orderData, {
          headers: {
            'Content-Type': 'application/json',
            'Accept': 'application/json'
          }
        });
      } else {
        // Create new order
        response = await axios.post(`${API_URL}/SalesExecutive/SubmitPurchaseOrder`, orderData, {
          headers: {
            'Content-Type': 'application/json',
            'Accept': 'application/json'
          }
        });
      }

      if (response.data) {
        setOpenModal(false);
        setSelectedOrder(null); // Clear selected order after successful update
        fetchOrders();
        setFormData({
          supplier: {
            supName: '',
            supVAT: '',
            supAddress: '',
            supEmail: '',
            supAccountNumber: '',
            supAccountBranch: ''
          },
          itemCode: '',
          quantity: '',
          rate: '',
          totalAmount: '',
          date: new Date().toISOString().split('T')[0],
          status: 'PENDING'
        });
        // Show success message
        setError({
          message: 'Success',
          details: selectedOrder ? 'Order updated successfully' : 'Order created successfully',
          severity: 'success'
        });
      }
    } catch (err) {
      console.error('Error saving order:', err);
      let errorMessage = 'Failed to save order';
      let errorDetails = '';

      if (err.response) {
        errorMessage = `Error ${err.response.status}`;
        errorDetails = err.response.data?.message || err.response.data?.details || 'Server error occurred';
        console.error('Server response:', err.response.data); // Debug log
      } else if (err.request) {
        errorDetails = 'No response from server. Please check your connection.';
      } else {
        errorDetails = err.message;
      }

      setError({
        message: errorMessage,
        details: errorDetails,
        severity: 'error'
      });
    }
  };

  const handleDelete = async () => {
    try {
      await axios.delete(`${API_URL}/SalesExecutive/delete/${selectedOrder.poNumber}`);
      setOpenDeleteModal(false);
      fetchOrders();
    } catch (err) {
      setError('Failed to delete order');
      console.error('Error deleting order:', err);
    }
  };

  const handleDownload = (poNumber) => {
    window.location.href = `${API_URL}/SalesExecutive/download/${poNumber}`;
  };

  const handleEdit = (order) => {
    setSelectedOrder(order);
    setFormData({
      supplier: {
        supName: order.supplier?.supName || '',
        supVAT: order.supplier?.supVAT || '',
        supAddress: order.supplier?.supAddress || '',
        supEmail: order.supplier?.supEmail || '',
        supAccountNumber: order.supplier?.supAccountNumber || '',
        supAccountBranch: order.supplier?.supAccountBranch || ''
      },
      itemCode: order.itemCode?.itemCode || '',
      quantity: order.quantity || '',
      rate: order.rate || '',
      totalAmount: order.totalAmount || '',
      date: order.date || new Date().toISOString().split('T')[0],
      status: order.status || 'PENDING'
    });
    setOpenModal(true);
  };

  const handleView = async (order) => {
    try {
      // Fetch the complete order details
      const response = await axios.get(`${API_URL}/SalesExecutive/orders/${order.poNumber}`, {
        headers: {
          'Content-Type': 'application/json',
          'Accept': 'application/json'
        }
      });

      if (response.data) {
        setSelectedOrderForView(response.data);
        setViewDialogOpen(true);
      }
    } catch (err) {
      console.error('Error fetching order details:', err);
      setError({
        message: 'Failed to load order details',
        details: err.response?.data?.message || 'Please try again later',
        severity: 'error'
      });
    }
  };

  const handleCloseViewDialog = () => {
    setViewDialogOpen(false);
    setSelectedOrderForView(null);
  };

  const handleSendEmail = async (poNumber) => {
    try {
      const response = await axios.post(`${API_URL}/api/purchase-orders/${poNumber}/send-email`);

      if (response.data.success) {
        setError(null);
        // Show success message
        setError({
          message: 'Email sent successfully',
          details: `Invoice has been sent to the supplier for PO #${poNumber}`,
          severity: 'success'
        });
      }
    } catch (err) {
      console.error('Error sending email:', err);
      setError({
        message: 'Failed to send email',
        details: err.response?.data?.message || 'Please try again later',
        severity: 'error'
      });
    }
  };

  const handleValidateClick = async (orderId) => {
    try {
      // Call the validation API
      const response = await axios.post(`${API_URL}/SalesExecutive/orders/validate`, {
        orderId
      }, {
        headers: {
          'Content-Type': 'application/json',
          'Accept': 'application/json'
        }
      });

      if (response.data) {
        // Update the check result for the order
        setCheckResults(prev => ({
          ...prev,
          [orderId]: response.data.message || 'Validated successfully'
        }));
      }
    } catch (err) {
      console.error('Error validating order:', err);
      setCheckResults(prev => ({
        ...prev,
        [orderId]: 'Validation failed'
      }));
    }
  };

  // Pagination
  const indexOfLastOrder = currentPage * ordersPerPage;
  const indexOfFirstOrder = indexOfLastOrder - ordersPerPage;
  const currentOrders = filteredOrders.slice(indexOfFirstOrder, indexOfLastOrder);
  const totalPages = Math.ceil(filteredOrders.length / ordersPerPage);

  if (loading) {
    return (
      <Box display="flex" justifyContent="center" alignItems="center" minHeight="100vh">
        <CircularProgress />
      </Box>
    );
  }

  return (
    <Container maxWidth="lg" sx={{ mt: 4, mb: 4 }}>
      {error && (
        <Alert
          severity={error.severity || "error"}
          sx={{ mb: 2 }}
          action={
            <Box sx={{ display: 'flex', gap: 1 }}>
              <Button
                color="inherit"
                size="small"
                onClick={fetchOrders}
              >
                Retry
              </Button>
              <IconButton
                size="small"
                color="inherit"
                onClick={() => setError(null)}
              >
                <CloseIcon />
              </IconButton>
            </Box>
          }
        >
          <Typography variant="subtitle1" sx={{ fontWeight: 'bold', mb: 0.5 }}>
            {error.message}
          </Typography>
          <Typography variant="body2" sx={{ opacity: 0.8 }}>
            {error.details}
          </Typography>
        </Alert>
      )}

      <Paper sx={{ p: 3, mb: 3 }}>
        <Typography variant="h6" gutterBottom>
          <FilterListIcon /> Filter Purchase Orders
        </Typography>

        <Grid container spacing={2}>
          <Grid item xs={12} sm={3}>
            <TextField
              fullWidth
              label="Search"
              name="search"
              value={filters.search}
              onChange={handleFilterChange}
              placeholder="Search by supplier or item..."
            />
          </Grid>
          <Grid item xs={12} sm={3}>
            <FormControl fullWidth>
              <InputLabel>Status</InputLabel>
              <Select
                name="status"
                value={filters.status}
                onChange={handleFilterChange}
                label="Status"
              >
                <MenuItem value="">All</MenuItem>
                <MenuItem value="pending">Pending</MenuItem>
                <MenuItem value="completed">Completed</MenuItem>
                <MenuItem value="cancelled">Cancelled</MenuItem>
              </Select>
            </FormControl>
          </Grid>
          <Grid item xs={12} sm={2}>
            <TextField
              fullWidth
              type="date"
              name="dateFrom"
              value={filters.dateFrom}
              onChange={handleFilterChange}
              label="From"
              InputLabelProps={{ shrink: true }}
            />
          </Grid>
          <Grid item xs={12} sm={2}>
            <TextField
              fullWidth
              type="date"
              name="dateTo"
              value={filters.dateTo}
              onChange={handleFilterChange}
              label="To"
              InputLabelProps={{ shrink: true }}
            />
          </Grid>
          <Grid item xs={12} sm={2}>
            <Button
              fullWidth
              variant="contained"
              onClick={applyFilters}
              sx={{ height: '100%' }}
            >
              Apply Filters
            </Button>
          </Grid>
        </Grid>
      </Paper>

      <Paper sx={{ p: 3 }}>
        <Box
          display="flex"
          justifyContent="space-between"
          alignItems="center"
          mb={3}
        >
          <Typography variant="h6">
            <ListAltIcon /> Purchase Orders
          </Typography>
          <Button
            variant="contained"
            color="secondary"
            startIcon={<AddIcon />}
            onClick={() => {
              setSelectedOrder(null);
              setFormData({
                supplier: {
                  supName: '',
                  supVAT: '',
                  supAddress: '',
                  supEmail: '',
                  supAccountNumber: '',
                  supAccountBranch: ''
                },
                itemCode: '',
                quantity: '',
                rate: '',
                totalAmount: '',
                date: new Date().toISOString().split('T')[0],
                status: 'PENDING'
              });
              setOpenModal(true);
            }}
          >
            New Purchase Order
          </Button>
        </Box>

        <TableContainer>
          <Table>
            <TableHead>
              <TableRow>
                <TableCell sx={{
                  fontWeight: 600,
                  color: '#a0a8c0',
                  fontSize: '1.1rem',
                  borderBottom: '2px solid rgba(160, 168, 192, 0.2)',
                }}>Order ID</TableCell>
                <TableCell sx={{
                  fontWeight: 600,
                  color: '#a0a8c0',
                  fontSize: '1.1rem',
                  borderBottom: '2px solid rgba(160, 168, 192, 0.2)',
                }}>Supplier</TableCell>
                <TableCell sx={{
                  fontWeight: 600,
                  color: '#a0a8c0',
                  fontSize: '1.1rem',
                  borderBottom: '2px solid rgba(160, 168, 192, 0.2)',
                }}>Item</TableCell>
                <TableCell sx={{
                  fontWeight: 600,
                  color: '#a0a8c0',
                  fontSize: '1.1rem',
                  borderBottom: '2px solid rgba(160, 168, 192, 0.2)',
                }}>Quantity</TableCell>
                <TableCell sx={{
                  fontWeight: 600,
                  color: '#a0a8c0',
                  fontSize: '1.1rem',
                  borderBottom: '2px solid rgba(160, 168, 192, 0.2)',
                }}>Amount</TableCell>
                <TableCell sx={{
                  fontWeight: 600,
                  color: '#a0a8c0',
                  fontSize: '1.1rem',
                  borderBottom: '2px solid rgba(160, 168, 192, 0.2)',
                }}>Date</TableCell>
                <TableCell sx={{
                  fontWeight: 600,
                  color: '#a0a8c0',
                  fontSize: '1.1rem',
                  borderBottom: '2px solid rgba(160, 168, 192, 0.2)',
                }}>Status</TableCell>
                <TableCell sx={{
                  fontWeight: 600,
                  color: '#a0a8c0',
                  fontSize: '1.1rem',
                  borderBottom: '2px solid rgba(160, 168, 192, 0.2)',
                }}>Actions</TableCell>
              </TableRow>
            </TableHead>
            <TableBody>
              {currentOrders.map((order) => (
                <TableRow
                  key={order.poNumber}
                  sx={{
                    transition: 'all 0.3s ease',
                    '&:hover': {
                      backgroundColor: 'rgba(150, 244, 19, 0.05)',
                      transform: 'scale(1.01)',
                      boxShadow: '0 4px 20px rgba(150, 244, 19, 0.1)',
                    },
                    position: 'relative',
                    '&::after': {
                      content: '""',
                      position: 'absolute',
                      left: 0,
                      top: 0,
                      height: '100%',
                      width: '4px',
                      background: 'linear-gradient(to bottom, #001effe6, #03084add)',
                      opacity: 0,
                      transition: 'opacity 0.3s ease',
                    },
                    '&:hover::after': {
                      opacity: 1,
                    },
                  }}
                >
                  <TableCell sx={{ color: 'text.primary' }}>{order.poNumber}</TableCell>
                  <TableCell sx={{ color: 'text.primary' }}>{order.supplier?.supName}</TableCell>
                  <TableCell sx={{ color: 'text.primary' }}>{order.itemName}</TableCell>
                  <TableCell sx={{ color: 'text.primary' }}>{order.quantity}</TableCell>
                  <TableCell sx={{ color: 'text.primary' }}>LKR {order.totalAmount}</TableCell>
                  <TableCell sx={{ color: 'text.primary' }}>
                    {order.date ? new Date(order.date).toLocaleDateString('en-US', {
                      year: 'numeric',
                      month: 'short',
                      day: 'numeric'
                    }) : new Date().toLocaleDateString('en-US', {
                      year: 'numeric',
                      month: 'short',
                      day: 'numeric'
                    })}
                  </TableCell>
                  <TableCell>
                    <Chip
                      label={order.status}
                      color={
                        order.status === 'COMPLETED' ? 'success' :
                          order.status === 'PENDING' ? 'warning' :
                            order.status === 'CANCELLED' ? 'error' : 'default'
                      }
                      sx={{
                        fontWeight: 600,
                        boxShadow: '0 2px 8px rgba(0, 0, 0, 0.2)',
                        '&:hover': {
                          transform: 'translateY(-2px)',
                          boxShadow: '0 4px 12px rgba(0, 0, 0, 0.3)',
                        },
                      }}
                    />
                  </TableCell>
                  <TableCell>
                    <Box sx={{ display: 'flex', gap: 1 }}>
                      <IconButton
                        onClick={() => handleView(order)}
                        sx={{
                          color: 'primary.main',
                          transition: 'all 0.3s ease',
                          '&:hover': {
                            transform: 'scale(1.1)',
                            color: 'primary.light',
                          },
                        }}
                      >
                        <ViewIcon />
                      </IconButton>
                      <IconButton
                        onClick={() => handleEdit(order)}
                        sx={{
                          color: 'success.main',
                          transition: 'all 0.3s ease',
                          '&:hover': {
                            transform: 'scale(1.1)',
                            color: 'success.light',
                          },
                        }}
                      >
                        <EditIcon />
                      </IconButton>
                      <IconButton
                        onClick={() => {
                          setSelectedOrder(order);
                          setOpenDeleteModal(true);
                        }}
                        sx={{
                          color: 'error.main',
                          transition: 'all 0.3s ease',
                          '&:hover': {
                            transform: 'scale(1.1)',
                            color: 'error.light',
                          },
                        }}
                      >
                        <DeleteIcon />
                      </IconButton>
                      <IconButton
                        onClick={() => handleDownload(order.poNumber)}
                        sx={{
                          color: 'secondary.main',
                          transition: 'all 0.3s ease',
                          '&:hover': {
                            transform: 'scale(1.1)',
                            color: 'secondary.light',
                          },
                        }}
                      >
                        <DownloadIcon />
                      </IconButton>
                      <IconButton
                        onClick={() => handleSendEmail(order.poNumber)}
                        sx={{
                          color: 'info.main',
                          transition: 'all 0.3s ease',
                          '&:hover': {
                            transform: 'scale(1.1)',
                            color: 'info.light',
                          },
                        }}
                      >
                        <EmailIcon />
                      </IconButton>
                    </Box>
                  </TableCell>
                </TableRow>
              ))}
            </TableBody>
          </Table>
        </TableContainer>

        {totalPages > 1 && (
          <Box display="flex" justifyContent="center" mt={2}>
            <Pagination
              count={totalPages}
              page={currentPage}
              onChange={(e, value) => setCurrentPage(value)}
              color="primary"
            />
          </Box>
        )}
      </Paper>

      {/* Order Modal */}
      <Dialog
        open={openModal}
        onClose={() => setOpenModal(false)}
        maxWidth="md"
        fullWidth
      >
        <form onSubmit={handleSubmit}>
          <DialogTitle>
            <Typography variant="h6">
              {selectedOrder ? 'Edit' : 'Create New'} Purchase Order
            </Typography>
            <IconButton
              onClick={() => setOpenModal(false)}
              sx={{ position: 'absolute', right: 8, top: 8 }}
            >
              <CloseIcon />
            </IconButton>
          </DialogTitle>

          <DialogContent>
            <input type="hidden" name="orderId" value={selectedOrder?.poNumber || ''} />

            {/* Supplier Information Section */}
            <Box sx={{ mb: 4 }}>
              <Typography variant="h6" sx={{ mb: 2 }}>
                <PersonIcon /> Supplier Details
              </Typography>
              <Grid container spacing={3}>
                <Grid item xs={12} sm={6}>
                  <TextField
                    fullWidth
                    label="Supplier Name*"
                    name="supplier.supName"
                    value={formData.supplier.supName}
                    onChange={handleFormChange}
                    required
                    sx={{ mb: 2 }}
                  />
                </Grid>
                <Grid item xs={12} sm={6}>
                  <TextField
                    fullWidth
                    label="Supplier VAT Number*"
                    name="supplier.supVAT"
                    value={formData.supplier.supVAT}
                    onChange={handleFormChange}
                    required
                    type="number"
                    sx={{ mb: 2 }}
                  />
                </Grid>
                <Grid item xs={12}>
                  <TextField
                    fullWidth
                    label="Supplier Address*"
                    name="supplier.supAddress"
                    value={formData.supplier.supAddress}
                    onChange={handleFormChange}
                    required
                    sx={{ mb: 2 }}
                  />
                </Grid>
                <Grid item xs={12} sm={6}>
                  <TextField
                    fullWidth
                    label="Supplier Email"
                    name="supplier.supEmail"
                    value={formData.supplier.supEmail}
                    onChange={handleFormChange}
                    type="email"
                    sx={{ mb: 2 }}
                  />
                </Grid>
                <Grid item xs={12} sm={6}>
                  <TextField
                    fullWidth
                    label="Account Number"
                    name="supplier.supAccountNumber"
                    value={formData.supplier.supAccountNumber}
                    onChange={handleFormChange}
                    sx={{ mb: 2 }}
                  />
                </Grid>
                <Grid item xs={12}>
                  <TextField
                    fullWidth
                    label="Account Branch"
                    name="supplier.supAccountBranch"
                    value={formData.supplier.supAccountBranch}
                    onChange={handleFormChange}
                    sx={{ mb: 2 }}
                  />
                </Grid>
              </Grid>
            </Box>

            {/* Order Information Section */}
            <Box>
              <Typography variant="h6" sx={{ mb: 2 }}>
                <ListAltIcon /> Order Details
              </Typography>
              <Grid container spacing={3}>
                <Grid item xs={12} sm={6}>
                  <FormControl fullWidth required sx={{ mb: 2 }}>
                    <InputLabel>Item Code*</InputLabel>
                    <Select
                      name="itemCode"
                      value={formData.itemCode}
                      onChange={handleFormChange}
                      label="Item Code*"
                    >
                      <MenuItem value="">-- Select an item code --</MenuItem>
                      {itemOptions.map((option) => (
                        <MenuItem key={option} value={option.split(' - ')[0]}>
                          {option}
                        </MenuItem>
                      ))}
                    </Select>
                  </FormControl>
                </Grid>
                <Grid item xs={12} sm={6}>
                  <TextField
                    fullWidth
                    label="Quantity*"
                    name="quantity"
                    type="number"
                    value={formData.quantity}
                    onChange={handleFormChange}
                    onBlur={calculateTotal}
                    required
                    inputProps={{ min: 1 }}
                    sx={{ mb: 2 }}
                  />
                </Grid>
                <Grid item xs={12} sm={6}>
                  <TextField
                    fullWidth
                    label="Rate (LKR)*"
                    name="rate"
                    type="number"
                    value={formData.rate}
                    onChange={handleFormChange}
                    onBlur={calculateTotal}
                    required
                    inputProps={{
                      min: 0.01,
                      step: 0.01
                    }}
                    sx={{ mb: 2 }}
                  />
                </Grid>
                <Grid item xs={12} sm={6}>
                  <TextField
                    fullWidth
                    label="Amount (LKR)*"
                    name="totalAmount"
                    value={formData.totalAmount}
                    InputProps={{ readOnly: true }}
                    required
                    sx={{ mb: 2 }}
                  />
                </Grid>
              </Grid>
            </Box>
          </DialogContent>

          <DialogActions>
            <Button onClick={() => setOpenModal(false)}>
              Cancel
            </Button>
            <Button type="submit" variant="contained" color="primary">
              Save Order
            </Button>
          </DialogActions>
        </form>
      </Dialog>

      {/* Delete Confirmation Modal */}
      <Dialog open={openDeleteModal} onClose={() => setOpenDeleteModal(false)}>
        <DialogTitle>Confirm Deletion</DialogTitle>
        <DialogContent>
          Are you sure you want to delete this order? This action cannot be undone.
        </DialogContent>
        <DialogActions>
          <Button onClick={() => setOpenDeleteModal(false)}>Cancel</Button>
          <Button onClick={handleDelete} color="error" variant="contained">
            Delete
          </Button>
        </DialogActions>
      </Dialog>

      <Dialog
        open={viewDialogOpen}
        onClose={handleCloseViewDialog}
        maxWidth="md"
        fullWidth
      >
        <DialogTitle sx={{
          display: 'flex',
          justifyContent: 'space-between',
          alignItems: 'center',
          borderBottom: '1px solid rgba(255, 255, 255, 0.1)',
          pb: 2
        }}>
          <Typography variant="h6" component="div">
            Order Details
          </Typography>
          <IconButton onClick={handleCloseViewDialog} size="small">
            <CloseIcon />
          </IconButton>
        </DialogTitle>
        <DialogContent sx={{ mt: 2 }}>
          {selectedOrderForView && (
            <Grid container spacing={3}>
              <Grid item xs={12}>
                <Paper sx={{ p: 2, mb: 2 }}>
                  <Typography variant="subtitle1" color="primary" gutterBottom>
                    Supplier Information
                  </Typography>
                  <Grid container spacing={2}>
                    <Grid item xs={12} sm={6}>
                      <Typography variant="body2" color="text.secondary">Name</Typography>
                      <Typography variant="body1">{selectedOrderForView.supplier?.supName || 'N/A'}</Typography>
                    </Grid>
                    <Grid item xs={12} sm={6}>
                      <Typography variant="body2" color="text.secondary">VAT Number</Typography>
                      <Typography variant="body1">{selectedOrderForView.supplier?.supVAT || 'N/A'}</Typography>
                    </Grid>
                    <Grid item xs={12}>
                      <Typography variant="body2" color="text.secondary">Address</Typography>
                      <Typography variant="body1">{selectedOrderForView.supplier?.supAddress || 'N/A'}</Typography>
                    </Grid>
                    <Grid item xs={12} sm={6}>
                      <Typography variant="body2" color="text.secondary">Email</Typography>
                      <Typography variant="body1">{selectedOrderForView.supplier?.supEmail || 'N/A'}</Typography>
                    </Grid>
                    <Grid item xs={12} sm={6}>
                      <Typography variant="body2" color="text.secondary">Account Number</Typography>
                      <Typography variant="body1">{selectedOrderForView.supplier?.supAccountNumber || 'N/A'}</Typography>
                    </Grid>
                    <Grid item xs={12}>
                      <Typography variant="body2" color="text.secondary">Account Branch</Typography>
                      <Typography variant="body1">{selectedOrderForView.supplier?.supAccountBranch || 'N/A'}</Typography>
                    </Grid>
                  </Grid>
                </Paper>
              </Grid>

              <Grid item xs={12}>
                <Paper sx={{ p: 2, mb: 2 }}>
                  <Typography variant="subtitle1" color="primary" gutterBottom>
                    Order Information
                  </Typography>
                  <Grid container spacing={2}>
                    <Grid item xs={12} sm={6}>
                      <Typography variant="body2" color="text.secondary">Order Number</Typography>
                      <Typography variant="body1">{selectedOrderForView.poNumber || 'N/A'}</Typography>
                    </Grid>
                    <Grid item xs={12} sm={6}>
                      <Typography variant="body2" color="text.secondary">Order Date</Typography>
                      <Typography variant="body1">
                        {selectedOrderForView.date ? new Date(selectedOrderForView.date).toLocaleDateString('en-US', {
                          year: 'numeric',
                          month: 'short',
                          day: 'numeric'
                        }) : 'N/A'}
                      </Typography>
                    </Grid>
                    <Grid item xs={12} sm={6}>
                      <Typography variant="body2" color="text.secondary">Status</Typography>
                      <Chip
                        label={selectedOrderForView.status || 'N/A'}
                        color={
                          selectedOrderForView.status === 'COMPLETED' ? 'success' :
                            selectedOrderForView.status === 'PENDING' ? 'warning' :
                              selectedOrderForView.status === 'CANCELLED' ? 'error' : 'default'
                        }
                        size="small"
                      />
                    </Grid>
                    <Grid item xs={12} sm={6}>
                      <Typography variant="body2" color="text.secondary">Total Amount</Typography>
                      <Typography variant="body1">
                        LKR {selectedOrderForView.totalAmount?.toLocaleString() || 'N/A'}
                      </Typography>
                    </Grid>
                  </Grid>
                </Paper>
              </Grid>

              <Grid item xs={12}>
                <Paper sx={{ p: 2 }}>
                  <Typography variant="subtitle1" color="primary" gutterBottom>
                    Item Details
                  </Typography>
                  <Grid container spacing={2}>
                    <Grid item xs={12} sm={6}>
                      <Typography variant="body2" color="text.secondary">Item Code</Typography>
                      <Typography variant="body1">{selectedOrderForView.itemCode?.itemCode || 'N/A'}</Typography>
                    </Grid>
                    <Grid item xs={12} sm={6}>
                      <Typography variant="body2" color="text.secondary">Item Name</Typography>
                      <Typography variant="body1">{selectedOrderForView.itemCode?.itemName || 'N/A'}</Typography>
                    </Grid>
                    <Grid item xs={12} sm={6}>
                      <Typography variant="body2" color="text.secondary">Quantity</Typography>
                      <Typography variant="body1">{selectedOrderForView.quantity?.toLocaleString() || 'N/A'}</Typography>
                    </Grid>
                    <Grid item xs={12} sm={6}>
                      <Typography variant="body2" color="text.secondary">Rate</Typography>
                      <Typography variant="body1">
                        LKR {selectedOrderForView.rate?.toLocaleString() || 'N/A'}
                      </Typography>
                    </Grid>
                  </Grid>
                </Paper>
              </Grid>
            </Grid>
          )}
        </DialogContent>
        <DialogActions sx={{ p: 2, borderTop: '1px solid rgba(255, 255, 255, 0.1)' }}>
          <Button onClick={handleCloseViewDialog} color="inherit">
            Close
          </Button>
          <Button
            variant="contained"
            color="primary"
            startIcon={<DownloadIcon />}
            onClick={() => handleDownload(selectedOrderForView?.poNumber)}
          >
            Download
          </Button>
        </DialogActions>
      </Dialog>

      {/* Pending Orders Table */}
      <Paper sx={{ p: 3, mt: 4 }}>
        <Typography variant="h6" gutterBottom>
          <PendingIcon /> Pending Orders Validation
        </Typography>

        <TableContainer>
          <Table>
            <TableHead>
              <TableRow>
                <TableCell sx={{
                  fontWeight: 600,
                  color: '#a0a8c0',
                  fontSize: '1.1rem',
                  borderBottom: '2px solid rgba(160, 168, 192, 0.2)',
                }}>Order ID</TableCell>
                <TableCell sx={{
                  fontWeight: 600,
                  color: '#a0a8c0',
                  fontSize: '1.1rem',
                  borderBottom: '2px solid rgba(160, 168, 192, 0.2)',
                }}>Item</TableCell>
                <TableCell sx={{
                  fontWeight: 600,
                  color: '#a0a8c0',
                  fontSize: '1.1rem',
                  borderBottom: '2px solid rgba(160, 168, 192, 0.2)',
                }}>Validation Result</TableCell>
                <TableCell sx={{
                  fontWeight: 600,
                  color: '#a0a8c0',
                  fontSize: '1.1rem',
                  borderBottom: '2px solid rgba(160, 168, 192, 0.2)',
                }}>Actions</TableCell>
              </TableRow>
            </TableHead>
            <TableBody>
              {pendingOrders.map((order) => (
                <TableRow
                  key={order.poNumber || order.soNumber}
                  sx={{
                    transition: 'all 0.3s ease',
                    '&:hover': {
                      backgroundColor: 'rgba(255, 193, 7, 0.1)',
                      transform: 'scale(1.01)',
                      boxShadow: '0 4px 20px rgba(255, 193, 7, 0.2)',
                    },
                  }}
                >
                  <TableCell sx={{ color: 'text.primary' }}>{order.poNumber || order.soNumber}</TableCell>
                  <TableCell sx={{ color: 'text.primary' }}>
                    {order.itemCode?.itemCode}
                    {order.itemCode?.itemName ? ` - ${order.itemCode.itemName}` : ""}
                  </TableCell>
                  <TableCell sx={{ color: 'text.primary' }}>
                    {checkResults[order.poNumber || order.soNumber] || 'Checking order...'}
                  </TableCell>
                  <TableCell>
                    <Button
                      variant="contained"
                      color="success"
                      size="small"
                      onClick={() => handleValidateClick(order.poNumber || order.soNumber)}
                      sx={{ minWidth: 100 }}
                    >
                      Validate
                    </Button>
                  </TableCell>
                </TableRow>
              ))}
            </TableBody>
          </Table>
        </TableContainer>
      </Paper>
    </Container>
  );
};

export default PurchaseOrders;