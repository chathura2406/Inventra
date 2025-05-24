import React from 'react';
import { Outlet } from 'react-router-dom';
import NavbarSM from './NavbarSM';

const SalesManagerLayout = () => {
  return (
    <div className="app-content">
      <NavbarSM />
      <Outlet />
    </div>
  );
};

export default SalesManagerLayout; 