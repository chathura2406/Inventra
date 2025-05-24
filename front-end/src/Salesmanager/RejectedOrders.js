import React, { useState, useEffect } from 'react';
import axios from 'axios';
import './RejectedOrders.css';

const RejectedOrders = () => {
    const [rejectedOrders, setRejectedOrders] = useState([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState(null);

    const loadRejectedOrders = async () => {
        try {
            setLoading(true);
            const response = await axios.get('http://localhost:8080/api/v1/orders/rejected');
            setRejectedOrders(response.data);
            setError(null);
        } catch (err) {
            setError('Failed to load rejected orders. Please try again later.');
            console.error('Error loading rejected orders:', err);
        } finally {
            setLoading(false);
        }
    };

    const handleDeleteOrder = async (poNumber) => {
        try {
            // First move the rejected order
            await axios.put(`http://localhost:8080/api/v1/move-rejected-orders/${poNumber}`);
            
            // Then delete it
            await axios.delete(`http://localhost:8080/api/v1/delete-rejected-orders/${poNumber}`);
            
            // Refresh the list
            loadRejectedOrders();
        } catch (err) {
            setError('Failed to delete rejected order. Please try again.');
            console.error('Error deleting rejected order:', err);
        }
    };

    useEffect(() => {
        loadRejectedOrders();
    }, []);

    if (loading) {
        return <div className="loading">Loading rejected orders...</div>;
    }

    return (
        <div className="rejected-orders-container">
            <h2>Rejected Orders</h2>
            {error && <div className="error">{error}</div>}
            
            <div className="table-responsive">
                <table className="table table-striped">
                    <thead>
                        <tr>
                            <th>Order Number</th>
                            <th>Item Code</th>
                            <th>Quantity</th>
                            <th>Action</th>
                        </tr>
                    </thead>
                    <tbody>
                        {rejectedOrders.map((order) => (
                            <tr key={order.poNumber || order.soNumber}>
                                <td>{order.poNumber || order.soNumber}</td>
                                <td>{order.itemCode}</td>
                                <td>{order.quantity}</td>
                                <td>
                                    <button
                                        className="btn btn-danger btn-sm"
                                        onClick={() => handleDeleteOrder(order.poNumber || order.soNumber)}
                                    >
                                        Delete
                                    </button>
                                </td>
                            </tr>
                        ))}
                    </tbody>
                </table>
            </div>

            {rejectedOrders.length === 0 && (
                <div className="no-orders">No rejected orders found.</div>
            )}
        </div>
    );
};

export default RejectedOrders;
