import React from 'react';
import { Link } from 'react-router-dom';
import './SmHome.css';

const SmHome = () => {
    return (
        <div className="sm-home-container">
            <h2>Sales Manager Dashboard</h2>
            
            <div className="dashboard-grid">
                <div className="dashboard-card">
                    <h3>Pending Orders</h3>
                    <p>Review and manage orders that are pending validation</p>
                    <Link to="/sales-manager/pending-orders" className="btn btn-primary">
                        View Pending Orders
                    </Link>
                </div>

                <div className="dashboard-card">
                    <h3>Rejected Orders</h3>
                    <p>View and manage orders that have been rejected</p>
                    <Link to="/sales-manager/rejected-orders" className="btn btn-primary">
                        View Rejected Orders
                    </Link>
                </div>
            </div>
        </div>
    );
};

export default SmHome;
