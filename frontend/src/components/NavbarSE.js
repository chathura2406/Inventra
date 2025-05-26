import React from 'react';
import { Link as RouterLink } from 'react-router-dom';
import {
  AppBar,
  Toolbar,
  Typography,
  Button,
  Box,
} from '@mui/material';
import {
  ShoppingCart as ShoppingCartIcon,
  Store as StoreIcon,
  Home as HomeIcon
} from '@mui/icons-material';

const Navbar = () => {
  return (
    <AppBar
      position="static"
      sx={{
        mt: 4,
        mx: 2,
        borderRadius: 2,
        boxShadow: '0 4px 20px rgba(0, 0, 0, 0.1)',
        background: 'linear-gradient(130deg, rgba(10, 5, 75, 0.249) 60%, #4d1d03 100%)',
        border: '1px solid rgba(29, 7, 155, 0.623)',
        backdropFilter: 'blur(4px)',
      }}
    >
      <Toolbar sx={{ py: 1.5 }}>
        <Typography
          variant="h6"
          component="div"
          sx={{
            flexGrow: 1,
            color: '#a0a8c0',
            fontWeight: 700,
            fontSize: '1.5rem',
            letterSpacing: '1px',
            textShadow: '0 0 10px rgba(160, 168, 192, 0.5)',
            ml: 8,
            position: 'relative'
          }}
        >
          INVENTRA
        </Typography>
        <Box sx={{ display: 'flex', gap: 2 }}>
          <Button
            color="inherit"
            component={RouterLink}
            to="/"
            startIcon={<HomeIcon />}
            sx={{
              color: '#ffffff',
              '&:hover': {
                backgroundColor: 'rgba(150, 244, 19, 0.1)',
                transform: 'translateY(-2px)',
              },
            }}
          >
            Home
          </Button>
          <Button
            color="inherit"
            component={RouterLink}
            to="/se/purchase-orders"
            startIcon={<ShoppingCartIcon />}
            sx={{
              color: '#ffffff',
              '&:hover': {
                backgroundColor: 'rgba(150, 244, 19, 0.1)',
                transform: 'translateY(-2px)',
              },
            }}
          >
            Purchase Orders
          </Button>
          <Button
            color="inherit"
            component={RouterLink}
            to="/se/sell-orders"
            startIcon={<StoreIcon />}
            sx={{
              color: '#ffffff',
              '&:hover': {
                backgroundColor: 'rgba(150, 244, 19, 0.1)',
                transform: 'translateY(-2px)',
              },
            }}
          >
            Sell Orders
          </Button>
        </Box>
      </Toolbar>
    </AppBar>
  );
};

export default Navbar; 