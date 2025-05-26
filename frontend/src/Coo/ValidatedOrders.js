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
            const response = await axios.get(`${apiUrl}/orders/validated`);
            setValidatedOrders(response.data);
            setError(null);
        } catch (err) {
            setError(`Failed to load validated orders: ${err.message}`);
        } finally {
            setLoading(false);
        }
    }, []);

    const showDecisionInfo = async (orderNumber) => {
        try {
            const response = await axios.get(`${apiUrl}/orders/${orderNumber}/decision`);
            setMessage(`Order ${orderNumber} Decision: ${response.data}`);
        } catch (err) {
            setMessage(`No decision available for order ${orderNumber}`);
        }
    };

    const acceptOrder = async (orderNumber) => {
        try {
            const response = await axios.put(`${apiUrl}/${orderNumber}/confirm`);
            setMessage(response.data);
            loadValidatedOrders();
        } catch (err) {
            setMessage(`Error accepting order: ${err.message}`);
        }
    };

    const rejectOrder = async (orderNumber) => {
        try {
            const response = await axios.put(`${apiUrl}/${orderNumber}/reject`);
            setMessage(response.data);
            loadValidatedOrders();
        } catch (err) {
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
                            // Debug log to check the structure
                            console.log("Order object:", order);

                            const orderNumber = order.poNumber;
                            const itemCode = order.itemCode?.itemCode || "-";
                            const itemName = order.itemCode?.itemName || "-";
                            const quantity = order.quantity || "-";

                            return (
                                <tr key={orderNumber}>
                                    <td>{orderNumber}</td>
                                    <td>
                                        {itemCode !== "-" ? `${itemCode} - ` : ""}
                                        {itemName}
                                    </td>
                                    <td>{quantity}</td>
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
