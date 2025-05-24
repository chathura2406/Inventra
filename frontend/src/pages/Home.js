import React from 'react';
import { Container, Typography, Box, Paper, Grid } from '@mui/material';
import { ShoppingCart, Assignment } from '@mui/icons-material';
import { useNavigate } from 'react-router-dom';
import { styled } from '@mui/material/styles';

const ActionCard = styled(Paper)(({ theme }) => ({
  padding: theme.spacing(4),
  textAlign: 'center',
  cursor: 'pointer',
  transition: 'all 0.3s ease',
  height: '100%',
  display: 'flex',
  flexDirection: 'column',
  alignItems: 'center',
  position: 'relative',
  overflow: 'hidden',
  '&::before': {
    content: '""',
    position: 'absolute',
    top: 0,
    left: 0,
    width: '4px',
    height: '100%',
    background: 'linear-gradient(to bottom, #0c47dc, #07279b)',
  },
  '&:hover': {
    transform: 'translateY(-5px)',
    boxShadow: '0 8px 30px rgba(12, 71, 220, 0.3)',
  },
}));

const ActionIcon = styled(Box)(({ theme, color }) => ({
  width: 80,
  height: 80,
  borderRadius: '50%',
  display: 'flex',
  alignItems: 'center',
  justifyContent: 'center',
  marginBottom: theme.spacing(3),
  background: `linear-gradient(135deg, ${color} 0%, ${theme.palette.primary.dark} 100%)`,
  boxShadow: '0 2px 10px rgba(12, 71, 220, 0.3)',
  '& svg': {
    fontSize: 40,
    color: theme.palette.common.white,
  },
}));

const Home = () => {
  const navigate = useNavigate();

  return (
    <Box
      sx={{
        minHeight: '100vh',
        display: 'flex',
        flexDirection: 'column',
        justifyContent: 'center',
        background: 'linear-gradient(130deg, rgba(10, 5, 75, 0.249) 60%, #4d1d03 100%)',
        pt: { xs: 8, sm: 9 },
        mt: -10
      }}
    >
      <Container maxWidth="lg" sx={{ mt: -18 }}>
        <Box 
          sx={{ 
            textAlign: 'center', 
            mb: 6,
            animation: 'slideUp 0.5s ease-out',
            '@keyframes slideUp': {
              from: { transform: 'translateY(20px)', opacity: 0 },
              to: { transform: 'translateY(0)', opacity: 1 },
            },
          }}
        >
          <Typography 
            variant="h3" 
            component="h1" 
            sx={{ 
              mb: 2,
              color: 'primary.main',
              fontWeight: 600,
              letterSpacing: '0.5px',
              textShadow: '0 2px 4px rgba(0, 0, 0, 0.1)',
              position: 'relative',
              '&::after': {
                content: '""',
                display: 'block',
                width: '80px',
                height: '3px',
                background: 'linear-gradient(90deg, #0c47dc, transparent)',
                margin: '0.8rem auto 0',
              },
            }}
          >
            Welcome to Sales Executive Portal
          </Typography>
          <Typography 
            variant="h6" 
            sx={{ 
              color: 'text.secondary',
              mb: 4,
              maxWidth: '800px',
              mx: 'auto',
            }}
          >
            Manage your purchasing orders and sales activities in one place
          </Typography>
        </Box>

        <Grid container spacing={4} justifyContent="center">
          <Grid item xs={12} sm={6} md={4}>
            <ActionCard 
              onClick={() => navigate('/purchase-orders')}
              sx={{ 
                animation: 'fadeIn 0.5s ease-in',
                animationDelay: '0.2s',
                '@keyframes fadeIn': {
                  from: { opacity: 0 },
                  to: { opacity: 1 },
                },
              }}
            >
              <ActionIcon color={theme => theme.palette.primary.main}>
                <ShoppingCart />
              </ActionIcon>
              <Typography variant="h5" component="h2" gutterBottom sx={{ color: 'primary.main' }}>
                Purchasing Orders
              </Typography>
              <Typography variant="body1" color="text.secondary">
                Create, view and manage all purchasing orders from suppliers
              </Typography>
            </ActionCard>
          </Grid>

          <Grid item xs={12} sm={6} md={4}>
            <ActionCard 
              onClick={() => navigate('/sell-orders')}
              sx={{ 
                animation: 'fadeIn 0.5s ease-in',
                animationDelay: '0.4s',
                '@keyframes fadeIn': {
                  from: { opacity: 0 },
                  to: { opacity: 1 },
                },
              }}
            >
              <ActionIcon color={theme => theme.palette.secondary.main}>
                <Assignment />
              </ActionIcon>
              <Typography variant="h5" component="h2" gutterBottom sx={{ color: 'secondary.main' }}>
                Sales Orders
              </Typography>
              <Typography variant="body1" color="text.secondary">
                View and manage customer orders and sales activities
              </Typography>
            </ActionCard>
          </Grid>
        </Grid>
      </Container>
    </Box>
  );
};

export default Home; 