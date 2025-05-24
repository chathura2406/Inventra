import { createTheme } from '@mui/material/styles';

const theme = createTheme({
  palette: {
    mode: 'dark',
    primary: {
      main: '#0c47dc', // Updated to match the modern blue
      light: '#0e52f5',
      dark: '#07279b',
      contrastText: '#FFFFFF',
    },
    secondary: {
      main: '#F05D0E', // Updated to match the modern orange
      light: '#ff6b1a',
      dark: '#c44a0b',
      contrastText: '#FFFFFF',
    },
    background: {
      default: '#0f172a', // Updated to match the modern dark background
      paper: 'rgba(10, 5, 75, 0.249)', // Updated to match the modern gradient
    },
    text: {
      primary: '#FFFFFF',
      secondary: '#a0a8c0', // Updated to match the modern secondary text
    },
    divider: 'rgba(255, 255, 255, 0.1)',
    success: {
      main: '#a0a8c0', // Changed from #96f413 to gray
    },
  },
  components: {
    MuiContainer: {
      styleOverrides: {
        root: {
          maxWidth: '1000px',
          margin: '2rem auto',
          padding: '2rem',
          fontFamily: "'Segoe UI', 'Roboto', -apple-system, sans-serif",
          background: '#0f172a',
          borderRadius: '16px',
          backdropFilter: 'blur(4px)',
          boxShadow: '0 8px 32px rgba(0, 0, 0, 0.3)',
        },
      },
    },
    MuiButton: {
      styleOverrides: {
        root: {
          borderRadius: 8,
          textTransform: 'none',
          fontWeight: 600,
          padding: '0.7rem 1.5rem',
          transition: 'all 0.25s ease',
          color: 'white',
          fontSize: '0.95rem',
          letterSpacing: '0.3px',
          minWidth: '150px',
          '&:hover': {
            transform: 'translateY(-2px)',
          },
        },
        containedPrimary: {
          background: 'linear-gradient(135deg, #0c47dc 0%, #07279b 100%)',
          boxShadow: '0 2px 10px rgba(12, 71, 220, 0.3)',
          '&:hover': {
            background: 'linear-gradient(135deg, #0e52f5 0%, #0933b8 100%)',
            boxShadow: '0 4px 15px rgba(12, 71, 220, 0.4)',
          },
        },
        containedSecondary: {
          background: 'linear-gradient(135deg, #F05D0E 0%, #c44a0b 100%)',
          boxShadow: '0 2px 10px rgba(240, 93, 14, 0.3)',
          '&:hover': {
            background: 'linear-gradient(135deg, #ff6b1a 0%, #d9530f 100%)',
            boxShadow: '0 4px 15px rgba(240, 93, 14, 0.4)',
          },
        },
      },
    },
    MuiPaper: {
      styleOverrides: {
        root: {
          borderRadius: 16,
          background: 'linear-gradient(130deg, rgba(10, 5, 75, 0.249) 60%, #4d1d03 100%)',
          boxShadow: '0 8px 32px rgba(0, 0, 0, 0.3)',
          backdropFilter: 'blur(4px)',
          border: '1px solid rgba(29, 7, 155, 0.623)',
          transition: 'all 0.3s ease',
          '&:hover': {
            transform: 'translateY(-5px)',
            boxShadow: '0 8px 30px rgba(188, 69, 4, 0.655)',
          },
        },
      },
    },
    MuiTableCell: {
      styleOverrides: {
        head: {
          backgroundColor: 'rgba(10, 5, 75, 0.249)',
          color: '#a0a8c0', // Changed from #96f413 to gray
          fontWeight: 700,
          fontSize: '1rem',
          letterSpacing: '0.3px',
          borderBottom: '1px solid rgba(255, 255, 255, 0.1)',
          padding: '16px',
        },
        body: {
          color: '#e0e0e0',
          fontSize: '0.95rem',
          fontWeight: 400,
          borderBottom: '1px solid rgba(255, 255, 255, 0.1)',
          padding: '16px',
        },
      },
    },
    MuiTableRow: {
      styleOverrides: {
        root: {
          transition: 'all 0.3s ease',
          '&:nth-of-type(odd)': {
            backgroundColor: 'rgba(10, 5, 75, 0.1)',
          },
          '&:hover': {
            backgroundColor: 'rgba(10, 5, 75, 0.2)',
            transform: 'translateY(-2px)',
            boxShadow: '0 4px 15px rgba(0, 0, 0, 0.2)',
          },
        },
      },
    },
    MuiTableContainer: {
      styleOverrides: {
        root: {
          borderRadius: 16,
          background: 'linear-gradient(130deg, rgba(10, 5, 75, 0.249) 60%, #4d1d03 100%)',
          boxShadow: '0 8px 32px rgba(0, 0, 0, 0.3)',
          backdropFilter: 'blur(4px)',
          border: '1px solid rgba(29, 7, 155, 0.623)',
          padding: '1.8rem',
          marginTop: '2rem',
        },
      },
    },
    MuiTextField: {
      styleOverrides: {
        root: {
          '& .MuiOutlinedInput-root': {
            borderRadius: 8,
            background: 'rgba(255, 255, 255, 0.08)',
            color: 'white',
            transition: 'all 0.2s ease',
            '&:hover fieldset': {
              borderColor: '#a0a8c0', // Changed from #96f413 to gray
            },
            '&.Mui-focused fieldset': {
              borderColor: '#a0a8c0', // Changed from #96f413 to gray
              borderWidth: 2,
              boxShadow: '0 0 0 2px rgba(160, 168, 192, 0.2)', // Updated shadow color
            },
          },
          '& .MuiInputLabel-root': {
            color: '#a0a8c0',
            '&.Mui-focused': {
              color: '#a0a8c0', // Changed from #96f413 to gray
            },
          },
        },
      },
    },
    MuiDialog: {
      styleOverrides: {
        paper: {
          borderRadius: 16,
          background: 'linear-gradient(130deg, rgba(10, 5, 75, 0.249) 60%, #4d1d03 100%)',
          boxShadow: '0 8px 32px rgba(0, 0, 0, 0.3)',
          backdropFilter: 'blur(4px)',
          border: '1px solid rgba(29, 7, 155, 0.623)',
        },
      },
    },
    MuiCssBaseline: {
      styleOverrides: {
        body: {
          scrollbarColor: '#0c47dc #0f172a',
          '&::-webkit-scrollbar, & *::-webkit-scrollbar': {
            backgroundColor: '#0f172a',
            width: '8px',
            height: '8px',
          },
          '&::-webkit-scrollbar-thumb, & *::-webkit-scrollbar-thumb': {
            borderRadius: 8,
            backgroundColor: '#0c47dc',
            minHeight: 24,
          },
        },
      },
    },
  },
  typography: {
    h6: {
      fontWeight: 700,
      color: '#a0a8c0', // Changed from #96f413 to gray
      letterSpacing: '0.5px',
    },
    h2: {
      textAlign: 'center',
      marginBottom: '2.5rem',
      color: '#ffffff',
      fontSize: '2rem',
      fontWeight: 600,
      letterSpacing: '0.5px',
      position: 'relative',
      '&::after': {
        content: '""',
        display: 'block',
        width: '80px',
        height: '3px',
        background: 'linear-gradient(90deg, #1e09db, transparent)',
        margin: '0.8rem auto 0',
      },
    },
    button: {
      fontWeight: 600,
      letterSpacing: '0.3px',
    },
    body1: {
      color: '#e0e0e0',
      letterSpacing: '0.3px',
      lineHeight: 1.6,
    },
    body2: {
      color: '#a0a8c0',
      letterSpacing: '0.3px',
    },
  },
  shape: {
    borderRadius: 8,
  },
});

export default theme;