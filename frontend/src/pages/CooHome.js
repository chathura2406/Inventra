import React from 'react';
import { Link } from 'react-router-dom';
import './CooHome.css';

const COOHome = () => {
    return (
        <div className="coo-home-container">
            <h2>Chief Operations Officer Dashboard</h2>
            
            <div className="dashboard-grid">
                <div className="dashboard-card">
                    <h3>Validated Orders</h3>
                    <p>Review and manage orders that have been validated by the Sales Manager</p>
                    <Link to="/coo/validated-orders" className="btn btn-primary">
                        View Validated Orders
                    </Link>
                </div>

                <div className="dashboard-card">
                    <h3>Order Statistics</h3>
                    <p>View order processing statistics and performance metrics</p>
                    <Link to="/coo/statistics" className="btn btn-primary">
                        View Statistics
                    </Link>
                </div>

                <div className="dashboard-card">
                    <h3>User Management</h3>
                    <p>Manage system users, including deletion of user accounts</p>
                    <Link to="/coo/user-management" className="btn btn-primary">
                        Manage Users
                    </Link>
                </div>
            </div>
        </div>
    );
};

export default COOHome; 