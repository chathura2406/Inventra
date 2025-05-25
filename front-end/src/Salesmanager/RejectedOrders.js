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
            console.log('Fetching rejected orders...');
            const response = await axios.get('http://localhost:8080/api/v1/orders/rejected');
            console.log('Received response:', response.data);
            setRejectedOrders(response.data);
            setError(null);
        } catch (err) {
            console.error('Error loading rejected orders:', err);
            setError('Failed to load rejected orders. Please try again later.');
        } finally {
            setLoading(false);
        }
    };

    const handleDeleteOrder = async (orderNumber, type) => {
        if (window.confirm('Are you sure you want to delete this rejected order?')) {
            try {
                // First move the rejected order
                await axios.put(`http://localhost:8080/api/v1/move-rejected-orders/${orderNumber}`);
                
                // Then delete it
                await axios.delete(`http://localhost:8080/api/v1/delete-rejected-orders/${orderNumber}`);
                
                // Refresh the list
                loadRejectedOrders();
            } catch (err) {
                console.error('Error deleting rejected order:', err);
                setError('Failed to delete rejected order. Please try again.');
            }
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
                            <th>Order Type</th>
                            <th>Rejected By</th>
                            <th>Reason</th>
                            <th>Action</th>
                        </tr>
                    </thead>
                    <tbody>
                        {rejectedOrders.length === 0 ? (
                            <tr>
                                <td colSpan="5" style={{ textAlign: 'center' }}>
                                    No rejected orders found
                                </td>
                            </tr>
                        ) : (
                            rejectedOrders.map((order) => {
                                // Get the correct order number based on type
                                let orderNumber;
                                if (order.type === 'PURCHASE') {
                                    orderNumber = order.poNumber;
                                } else if (order.type === 'SELL') {
                                    orderNumber = order.soNumber;
                                }
                                
                                return (
                                    <tr key={order.rejectId}>
                                        <td>{orderNumber}</td>
                                        <td>{order.type}</td>
                                        <td>{order.rejectedBy}</td>
                                        <td>{order.reason || 'No reason provided'}</td>
                                        <td>
                                            <button
                                                className="btn btn-danger btn-sm"
                                                onClick={() => handleDeleteOrder(orderNumber, order.type)}
                                            >
                                                Delete
                                            </button>
                                        </td>
                                    </tr>
                                );
                            })
                        )}
                    </tbody>
                </table>
            </div>
        </div>
    );
};

export default RejectedOrders;
