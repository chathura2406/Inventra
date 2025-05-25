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
  Close as CloseIcon
} from '@mui/icons-material';
import axios from 'axios';

const API_URL = 'http://localhost:8080/api/v1';

const API_ENDPOINTS = {
  GET_ALL_ORDERS: '/sell-orders',
  GET_SINGLE_ORDER: '/sell-orders/{soNumber}',
  CREATE_ORDER: '/SubmitSellOrder',
  UPDATE_ORDER: '/sell-orders/{soNumber}',
  DELETE_ORDER: '/delete-sell/{soNumber}',
  DOWNLOAD_ORDER: '/download-sell/{soNumber}'
};

const SellOrders = () => {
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
    customer: {
      customerName: '',
      customerVat: '',
      customerAddress: '',
      customerEmail: '',
      customerAccountNumber: '',
      customerAccountBranch: ''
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

  useEffect(() => {
    fetchOrders();
  }, []);

  useEffect(() => {
    // Fetch item options for dropdown
    const fetchItemOptions = async () => {
      try {
        const response = await axios.get('http://localhost:8080/api/v1/sell-items/options');
        setItemOptions(response.data || []);
      } catch (err) {
        console.error('Failed to fetch item options:', err);
        setItemOptions([]);
      }
    };
    fetchItemOptions();
  }, []);

  const fetchOrders = async () => {
    try {
      setLoading(true);
      const response = await axios.get(`${API_URL}${API_ENDPOINTS.GET_ALL_ORDERS}`);

      if (response.data) {
        const formattedOrders = response.data.map(order => ({
          ...order,
          soNumber: parseInt(order.soNumber),
          quantity: parseInt(order.quantity),
          rate: parseFloat(order.rate),
          totalAmount: parseFloat(order.totalAmount)
        }));

        setOrders(formattedOrders);
        setFilteredOrders(formattedOrders);
        setError(null);
      }
    } catch (err) {
      console.error('Error fetching orders:', err);
      setError({
        message: 'Failed to load orders',
        details: err.response?.data?.message || 'Please try again later'
      });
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

    // Search filter
    if (filters.search) {
      const searchTerm = filters.search.toLowerCase().trim();
      filtered = filtered.filter(order =>
        (order.customer?.customerName?.toLowerCase().includes(searchTerm)) ||
        (order.itemName?.toLowerCase().includes(searchTerm)) ||
        (order.itemCode?.toString().includes(searchTerm)) ||
        (order.soNumber?.toString().includes(searchTerm))
      );
    }

    // Status filter
    if (filters.status) {
      filtered = filtered.filter(order =>
        order.status?.toLowerCase() === filters.status.toLowerCase()
      );
    }

    // Date range filter
    if (filters.dateFrom) {
      const fromDate = new Date(filters.dateFrom);
      fromDate.setHours(0, 0, 0, 0);
      filtered = filtered.filter(order => {
        const orderDate = new Date(order.orderDate);
        orderDate.setHours(0, 0, 0, 0);
        return orderDate >= fromDate;
      });
    }

    if (filters.dateTo) {
      const toDate = new Date(filters.dateTo);
      toDate.setHours(23, 59, 59, 999);
      filtered = filtered.filter(order => {
        const orderDate = new Date(order.orderDate);
        orderDate.setHours(0, 0, 0, 0);
        return orderDate <= toDate;
      });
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
    setCurrentPage(1);
  };

  const handleFormChange = (e) => {
    const { name, value } = e.target;
    if (name.startsWith('customer.')) {
      const customerField = name.split('.')[1];
      setFormData(prev => ({
        ...prev,
        customer: {
          ...prev.customer,
          [customerField]: value
        }
      }));
    } else {
      setFormData(prev => ({ ...prev, [name]: value }));
    }
  };

  const calculateTotal = () => {
    const quantity = parseFloat(formData.quantity) || 0;
    const rate = parseFloat(formData.rate) || 0;
    setFormData(prev => ({
      ...prev,
      totalAmount: (quantity * rate).toFixed(2)
    }));
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    try {
      // Validate required fields
      if (!formData.customer.customerName || !formData.customer.customerVat || !formData.itemCode || !formData.quantity || !formData.rate) {
        setError({
          message: 'Validation Error',
          details: 'Please fill in all required fields',
          severity: 'error'
        });
        return;
      }

      // Validate numeric fields
      if (isNaN(parseInt(formData.customer.customerVat)) ||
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
        customer: {
          cusName: formData.customer.customerName,
          cusVat: parseInt(formData.customer.customerVat),
          cusAddress: formData.customer.customerAddress || '',
          cusEmail: formData.customer.customerEmail || '',
          cusAccountNumber: formData.customer.customerAccountNumber || '',
          cusAccountBranch: formData.customer.customerAccountBranch || ''
        },
        itemCode: {
          itemCode: parseInt(formData.itemCode)
        },
        quantity: parseInt(formData.quantity),
        rate: parseInt(formData.rate),
        totalAmount: parseInt(formData.totalAmount),
        date: formData.date,
        status: selectedOrder?.status || 'PENDING'
      };

      console.log('Submitting order data:', orderData); // Debug log

      let response;
      if (selectedOrder) {
        // Update existing order
        response = await axios.put(`${API_URL}/sell-orders/${selectedOrder.soNumber}`, orderData, {
          headers: {
            'Content-Type': 'application/json',
            'Accept': 'application/json'
          }
        });
      } else {
        // Create new order
        response = await axios.post(`${API_URL}/SubmitSellOrder`, orderData, {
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
          customer: {
            customerName: '',
            customerVat: '',
            customerAddress: '',
            customerEmail: '',
            customerAccountNumber: '',
            customerAccountBranch: ''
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
      const response = await axios.delete(
        `${API_URL}${API_ENDPOINTS.DELETE_ORDER.replace('{soNumber}', selectedOrder.soNumber)}`
      );

      if (response.data) {
        setOpenDeleteModal(false);
        fetchOrders();
        setError(null);
      }
    } catch (err) {
      console.error('Error deleting order:', err);
      setError({
        message: 'Failed to delete order',
        details: err.response?.data?.message || 'Please try again later'
      });
    }
  };

  const handleDownload = async (soNumber) => {
    try {
      const response = await axios.get(
        `${API_URL}${API_ENDPOINTS.DOWNLOAD_ORDER.replace('{soNumber}', soNumber)}`,
        { responseType: 'blob' }
      );

      // Create a blob from the PDF Stream
      const file = new Blob([response.data], { type: 'application/pdf' });

      // Create a URL for the blob
      const fileURL = window.URL.createObjectURL(file);

      // Create a temporary link element
      const link = document.createElement('a');
      link.href = fileURL;
      link.download = `sell_order_${soNumber}.pdf`;

      // Append to html link element page
      document.body.appendChild(link);

      // Start download
      link.click();

      // Clean up and remove the link
      link.parentNode.removeChild(link);
      window.URL.revokeObjectURL(fileURL);

      setError(null);
    } catch (err) {
      console.error('Error downloading order:', err);
      setError({
        message: 'Failed to download order',
        details: err.response?.data?.message || 'Please try again later'
      });
    }
  };

  const handleEdit = (order) => {
    setSelectedOrder(order);
    setFormData({
      customer: {
        customerName: order.customer?.cusName || '',
        customerVat: order.customer?.cusVat || '',
        customerAddress: order.customer?.cusAddress || '',
        customerEmail: order.customer?.cusEmail || '',
        customerAccountNumber: order.customer?.cusAccountNumber || '',
        customerAccountBranch: order.customer?.cusAccountBranch || ''
      },
      itemCode: order.itemCode?.itemCode || '',
      quantity: order.quantity || '',
      rate: order.rate || '',
      totalAmount: order.totalAmount || '',
      date: order.date ? new Date(order.date).toISOString().split('T')[0] : new Date().toISOString().split('T')[0],
      status: order.status || 'PENDING'
    });
    setOpenModal(true);
  };

  const handleViewOrder = async (soNumber) => {
    try {
      const response = await axios.get(
        `${API_URL}${API_ENDPOINTS.GET_SINGLE_ORDER.replace('{soNumber}', soNumber)}`
      );

      if (response.data) {
        setSelectedOrderForView(response.data);
        setViewDialogOpen(true);
        setError(null);
      }
    } catch (err) {
      console.error('Error fetching order details:', err);
      setError({
        message: 'Failed to load order details',
        details: err.response?.data?.message || 'Please try again later'
      });
    }
  };

  const handleCloseViewDialog = () => {
    setViewDialogOpen(false);
    setSelectedOrderForView(null);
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
          severity={error.severity}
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
          <FilterListIcon /> Filter Sell Orders
        </Typography>

        <Grid container spacing={2}>
          <Grid item xs={12} sm={3}>
            <TextField
              fullWidth
              label="Search"
              name="search"
              value={filters.search}
              onChange={handleFilterChange}
              placeholder="Search by customer or item..."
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
            <ListAltIcon /> Sell Orders
          </Typography>
          <Button
            variant="contained"
            color="secondary"
            startIcon={<AddIcon />}
            onClick={() => {
              setSelectedOrder(null);
              setFormData({
                customer: {
                  customerName: '',
                  customerVat: '',
                  customerAddress: '',
                  customerEmail: '',
                  customerAccountNumber: '',
                  customerAccountBranch: ''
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
            New Sell Order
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
                }}>Customer</TableCell>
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
                  key={order.soNumber}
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
                  <TableCell sx={{ color: 'text.primary' }}>{order.soNumber}</TableCell>
                  <TableCell sx={{ color: 'text.primary' }}>{order.customer?.cusName || 'N/A'}</TableCell>
                  <TableCell sx={{ color: 'text.primary' }}>{order.itemDisplay || 'N/A'}</TableCell>
                  <TableCell sx={{ color: 'text.primary' }}>{order.quantity?.toLocaleString() || 'N/A'}</TableCell>
                  <TableCell sx={{ color: 'text.primary' }}>LKR {order.totalAmount?.toLocaleString() || 'N/A'}</TableCell>
                  <TableCell sx={{ color: 'text.primary' }}>
                    {order.orderDate ? new Date(order.orderDate).toLocaleDateString('en-US', {
                      year: 'numeric',
                      month: 'short',
                      day: 'numeric'
                    }) : 'N/A'}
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
                        onClick={() => handleViewOrder(order.soNumber)}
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
                        onClick={() => handleDownload(order.soNumber)}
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
              {selectedOrder ? 'Edit' : 'Create New'} Sell Order
            </Typography>
            <IconButton
              onClick={() => setOpenModal(false)}
              sx={{ position: 'absolute', right: 8, top: 8 }}
            >
              <CloseIcon />
            </IconButton>
          </DialogTitle>

          <DialogContent>
            <input type="hidden" name="orderId" value={selectedOrder?.soNumber || ''} />

            {/* Customer Information Section */}
            <Box sx={{ mb: 4 }}>
              <Typography variant="h6" sx={{ mb: 2 }}>
                <PersonIcon /> Customer Details
              </Typography>
              <Grid container spacing={3}>
                <Grid item xs={12} sm={6}>
                  <TextField
                    fullWidth
                    label="Customer Name*"
                    name="customer.customerName"
                    value={formData.customer.customerName}
                    onChange={handleFormChange}
                    required
                    sx={{ mb: 2 }}
                  />
                </Grid>
                <Grid item xs={12} sm={6}>
                  <TextField
                    fullWidth
                    label="Customer VAT Number*"
                    name="customer.customerVat"
                    value={formData.customer.customerVat}
                    onChange={handleFormChange}
                    required
                    type="number"
                    sx={{ mb: 2 }}
                  />
                </Grid>
                <Grid item xs={12}>
                  <TextField
                    fullWidth
                    label="Customer Address*"
                    name="customer.customerAddress"
                    value={formData.customer.customerAddress}
                    onChange={handleFormChange}
                    required
                    sx={{ mb: 2 }}
                  />
                </Grid>
                <Grid item xs={12} sm={6}>
                  <TextField
                    fullWidth
                    label="Customer Email"
                    name="customer.customerEmail"
                    value={formData.customer.customerEmail}
                    onChange={handleFormChange}
                    type="email"
                    sx={{ mb: 2 }}
                  />
                </Grid>
                <Grid item xs={12} sm={6}>
                  <TextField
                    fullWidth
                    label="Account Number"
                    name="customer.customerAccountNumber"
                    value={formData.customer.customerAccountNumber}
                    onChange={handleFormChange}
                    sx={{ mb: 2 }}
                  />
                </Grid>
                <Grid item xs={12}>
                  <TextField
                    fullWidth
                    label="Account Branch"
                    name="customer.customerAccountBranch"
                    value={formData.customer.customerAccountBranch}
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
                    Customer Information
                  </Typography>
                  <Grid container spacing={2}>
                    <Grid item xs={12} sm={6}>
                      <Typography variant="body2" color="text.secondary">Name</Typography>
                      <Typography variant="body1">{selectedOrderForView.customer?.cusName || 'N/A'}</Typography>
                    </Grid>
                    <Grid item xs={12} sm={6}>
                      <Typography variant="body2" color="text.secondary">VAT Number</Typography>
                      <Typography variant="body1">{selectedOrderForView.customer?.cusVat || 'N/A'}</Typography>
                    </Grid>
                    <Grid item xs={12}>
                      <Typography variant="body2" color="text.secondary">Address</Typography>
                      <Typography variant="body1">{selectedOrderForView.customer?.cusAddress || 'N/A'}</Typography>
                    </Grid>
                    <Grid item xs={12} sm={6}>
                      <Typography variant="body2" color="text.secondary">Email</Typography>
                      <Typography variant="body1">{selectedOrderForView.customer?.cusEmail || 'N/A'}</Typography>
                    </Grid>
                    <Grid item xs={12} sm={6}>
                      <Typography variant="body2" color="text.secondary">Account Number</Typography>
                      <Typography variant="body1">{selectedOrderForView.customer?.cusAccountNumber || 'N/A'}</Typography>
                    </Grid>
                    <Grid item xs={12}>
                      <Typography variant="body2" color="text.secondary">Account Branch</Typography>
                      <Typography variant="body1">{selectedOrderForView.customer?.cusAccountBranch || 'N/A'}</Typography>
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
                      <Typography variant="body1">{selectedOrderForView.soNumber || 'N/A'}</Typography>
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
            onClick={() => handleDownload(selectedOrderForView?.soNumber)}
          >
            Download
          </Button>
        </DialogActions>
      </Dialog>
    </Container>
  );
};

export default SellOrders;