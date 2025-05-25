import React from 'react';
import { Outlet } from 'react-router-dom';
import NavbarCOO from './NavbarCOO';

const COOLayout = () => {
  return (
    <div className="app-content">
      <NavbarCOO />
      <Outlet />
    </div>
  );
};

export default COOLayout; 