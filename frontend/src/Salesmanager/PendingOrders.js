import React, { useState, useEffect, useCallback } from 'react';
import axios from 'axios';
import './PendingOrders.css';

const PendingOrders = () => {
    const [pendingOrders, setPendingOrders] = useState([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState(null);
    const [checkResults, setCheckResults] = useState({});
    const [showModal, setShowModal] = useState(false);
    const [currentOrderNumber, setCurrentOrderNumber] = useState(null);
    const [decisionInput, setDecisionInput] = useState('');

    const apiUrl = 'http://localhost:8080/api/v1';

    const loadPendingOrders = useCallback(async () => {
        try {
            setLoading(true);
            console.log('Fetching pending orders...');
            const response = await axios.get(`${apiUrl}/orders/pending`);
            console.log('Received response:', response.data);
            setPendingOrders(response.data);
            setError(null);
            // Check each order automatically
            response.data.forEach(order => {
                checkOrder(order.poNumber || order.soNumber);
            });
        } catch (err) {
            console.error('Error loading pending orders:', err);
            console.error('Error details:', {
                message: err.message,
                response: err.response?.data,
                status: err.response?.status
            });
            setError(`Failed to load pending orders: ${err.message}`);
        } finally {
            setLoading(false);
        }
    }, []);

    const checkOrder = async (orderNumber) => {
        try {
            const response = await axios.put(`${apiUrl}/${orderNumber}/checkOrder`);
            setCheckResults(prev => ({
                ...prev,
                [orderNumber]: response.data
            }));
        } catch (err) {
            console.error('Error checking order:', err);
            setCheckResults(prev => ({
                ...prev,
                [orderNumber]: 'Failed to check order'
            }));
        }
    };

    const handleValidateClick = (orderNumber) => {
        setCurrentOrderNumber(orderNumber);
        setShowModal(true);
    };

    const handleSubmitDecision = async () => {
        if (!decisionInput.trim()) {
            setError('Please enter a decision');
            return;
        }

        try {
            // First create the order decision
            await axios.put(`${apiUrl}/${currentOrderNumber}/orderDecision`, null, {
                params: { decision: decisionInput }
            });

            // Then validate the order
            await axios.put(`${apiUrl}/${currentOrderNumber}/validateOrder`);

            // Close modal and refresh orders
            setShowModal(false);
            setDecisionInput('');
            setCurrentOrderNumber(null);
            loadPendingOrders();
        } catch (err) {
            setError('Failed to process order. Please try again.');
            console.error('Error processing order:', err);
        }
    };

    const closeModal = () => {
        setShowModal(false);
        setDecisionInput('');
        setCurrentOrderNumber(null);
    };

    useEffect(() => {
        loadPendingOrders();
    }, [loadPendingOrders]);

    if (loading) {
        return <div className="loading">Loading pending orders...</div>;
    }

    return (
        <div className="pending-orders-container">
            <h2>Pending Orders</h2>
            {error && <div className="error">{error}</div>}

            <div className="table-responsive">
                <table className="table table-striped">
                    <thead>
                        <tr>
                            <th>Order Number</th>
                            <th>Item Code</th>
                            <th>Order Check</th>
                            <th>Action</th>
                        </tr>
                    </thead>
                    <tbody>
                        {pendingOrders.map((order) => (
                            <tr key={order.poNumber || order.soNumber}>
                                <td>{order.poNumber || order.soNumber}</td>
                                <td>
                                    {order.itemCode?.itemCode}
                                    {order.itemCode?.itemName ? ` - ${order.itemCode.itemName}` : ""}
                                </td>
                                <td>{checkResults[order.poNumber || order.soNumber] || 'Checking order...'}</td>
                                <td>
                                    <button
                                        className="btn btn-success btn-sm"
                                        onClick={() => handleValidateClick(order.poNumber || order.soNumber)}
                                    >
                                        Validate
                                    </button>
                                </td>
                            </tr>
                        ))}
                    </tbody>
                </table>
            </div>

            {pendingOrders.length === 0 && (
                <div className="no-orders">No pending orders found.</div>
            )}

            {/* Decision Modal */}
            {showModal && (
                <div className="modal-overlay">
                    <div className="modal-content">
                        <h3>Enter Decision</h3>
                        <textarea
                            value={decisionInput}
                            onChange={(e) => setDecisionInput(e.target.value)}
                            rows="4"
                            cols="50"
                            placeholder="Enter your decision here..."
                        />
                        <div className="modal-buttons">
                            <button className="btn btn-success" onClick={handleSubmitDecision}>
                                Validate
                            </button>
                            <button className="btn btn-secondary" onClick={closeModal}>
                                Back
                            </button>
                        </div>
                    </div>
                </div>
            )}
        </div>
    );
};

export default PendingOrders;
