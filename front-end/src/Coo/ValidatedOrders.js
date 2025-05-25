import React, { useState, useEffect, useCallback } from 'react';
import axios from 'axios';
import './Validatedorders.css';

const ValidatedOrders = () => {
    const [validatedOrders, setValidatedOrders] = useState([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState(null);
    const [message, setMessage] = useState('');

    const apiUrl = 'http://localhost:8080/api/v1';

    const loadValidatedOrders = useCallback(async () => {
        try {
            setLoading(true);
            console.log('Fetching validated orders...');
            const response = await axios.get(`${apiUrl}/orders/validated`);
            console.log('Received response:', response.data);
            setValidatedOrders(response.data);
            setError(null);
        } catch (err) {
            console.error('Error loading validated orders:', err);
            console.error('Error details:', {
                message: err.message,
                response: err.response?.data,
                status: err.response?.status
            });
            setError(`Failed to load validated orders: ${err.message}`);
        } finally {
            setLoading(false);
        }
    }, []);

    const showDecisionInfo = async (orderNumber) => {
        try {
            console.log('Fetching decision for order:', orderNumber);
            const response = await axios.get(`${apiUrl}/orders/${orderNumber}/decision`);
            console.log('Decision response:', response.data);
            setMessage(`Order ${orderNumber} Decision: ${response.data}`);
        } catch (err) {
            console.error('Error fetching decision:', err);
            setMessage(`No decision available for order ${orderNumber}`);
        }
    };

    const acceptOrder = async (orderNumber) => {
        try {
            console.log('Accepting order:', orderNumber);
            const response = await axios.put(`${apiUrl}/${orderNumber}/confirm`);
            console.log('Accept response:', response.data);
            setMessage(response.data);
            loadValidatedOrders();
        } catch (err) {
            console.error('Error accepting order:', err);
            setMessage(`Error accepting order: ${err.message}`);
        }
    };

    const rejectOrder = async (orderNumber) => {
        try {
            console.log('Rejecting order:', orderNumber);
            const response = await axios.put(`${apiUrl}/${orderNumber}/reject`);
            console.log('Reject response:', response.data);
            setMessage(response.data);
            loadValidatedOrders();
        } catch (err) {
            console.error('Error rejecting order:', err);
            setMessage(`Error rejecting order: ${err.message}`);
        }
    };

    useEffect(() => {
        loadValidatedOrders();
    }, [loadValidatedOrders]);

    if (loading) {
        return <div className="loading">Loading validated orders...</div>;
    }

    return (
        <div className="validated-orders-container">
            <h2>Validated Orders</h2>
            {error && <div className="error">{error}</div>}

            <table className="orders-table">
                <thead>
                    <tr>
                        <th>Order Number</th>
                        <th>Item Code</th>
                        <th>Quantity</th>
                        <th>More Info</th>
                        <th>Actions</th>
                    </tr>
                </thead>
                <tbody>
                    {validatedOrders.length === 0 ? (
                        <tr>
                            <td colSpan="5" style={{ textAlign: 'center' }}>
                                No validated orders found
                            </td>
                        </tr>
                    ) : (
                        validatedOrders.map(order => {
                            const orderNumber = order.poNumber || order.soNumber;
                            return (
                                <tr key={orderNumber}>
                                    <td>{orderNumber}</td>
                                    <td>{order.itemCode}</td>
                                    <td>{order.quantity}</td>
                                    <td>
                                        <button 
                                            onClick={() => showDecisionInfo(orderNumber)}
                                            className="info-button"
                                        >
                                            More Info
                                        </button>
                                    </td>
                                    <td>
                                        <button onClick={() => acceptOrder(orderNumber)}>
                                            Accept
                                        </button>
                                        <button onClick={() => rejectOrder(orderNumber)}>
                                            Reject
                                        </button>
                                    </td>
                                </tr>
                            );
                        })
                    )}
                </tbody>
            </table>

            {message && (
                <div className="message-box">
                    {message}
                </div>
            )}
        </div>
    );
};

export default ValidatedOrders;
