import React, { useEffect, useState } from "react";
import "./PendingOrders.css";

const PendingOrders = () => {
    const [orders, setOrders] = useState([]);
    const [loading, setLoading] = useState(false);
    const [txInputs, setTxInputs] = useState({}); // Stores txId input per order

    useEffect(() => {
        fetchConfirmedOrders();
    }, []);

    const fetchConfirmedOrders = async () => {
        setLoading(true);
        try {
            const response = await fetch("http://localhost:8080/api/v1/getConfirmedOrders"); // Adjust endpoint
            const data = await response.json();
            setOrders(data);
        } catch (error) {
            console.error("Failed to fetch confirmed orders:", error);
        } finally {
            setLoading(false);
        }
    };

    const handleAccept = async (poNumber, date) => {
        const txId = txInputs[poNumber];
        if (!txId || isNaN(txId)) {
            alert("Please enter a valid Tx ID.");
            return;
        }

        try {
            const response = await fetch(`http://localhost:8080/api/v1/${poNumber}/settle/${txId}?date=${date}`, {
                method: "PUT",
            });
            if (response.ok) {
                alert(`Order ${poNumber} has been settled.`);
                setOrders((prev) => prev.filter((order) => order.poNumber !== poNumber));
            } else {
                const msg = await response.text();
                alert(msg);
            }
        } catch (error) {
            console.error("Error settling order:", error);
        }
    };

    const handleReject = async (poNumber, date) => {
        try {
            const response = await fetch(`http://localhost:8080/api/v1/${poNumber}/rejectByFm?date=${date}`, {
                method: "PUT",
            });
            if (response.ok) {
                alert(`Order ${poNumber} has been rejected.`);
                setOrders((prev) => prev.filter((order) => order.poNumber !== poNumber));
            } else {
                const msg = await response.text();
                alert(msg);
            }
        } catch (error) {
            console.error("Error rejecting order:", error);
        }
    };

    const handleTxChange = (poNumber, value) => {
        setTxInputs((prev) => ({ ...prev, [poNumber]: value }));
    };

    return (
        <div className="pending-orders-container">
            <h2>Pending Orders</h2>
            {loading ? (
                <p>Loading...</p>
            ) : orders.length === 0 ? (
                <p className="empty-text">No confirmed orders to display.</p>
            ) : (
                <div className="orders-list">
                    {orders.map((order) => (
                        <div
                            className={`order-card ${order.type === "P" ? "purchase-order" : "sell-order"}`}
                            key={order.type === "P" ? `P-${order.poNumber}` : `S-${order.soNumber}`}
                        >
                            <div className="order-info">
                                <div className="order-header">
                                    <span className={`order-type-tag ${order.type === "P" ? "purchase-tag" : "sell-tag"}`}>
                                        {order.type === "P" ? "Purchase Order" : "Sell Order"}
                                    </span>
                                    <p className="p1">
                                        <strong>
                                            {order.type === "P"
                                                ? `Purchase Order [#${order.poNumber}]`
                                                : `Sell Order [#${order.soNumber}]`}
                                        </strong>
                                    </p>
                                    <p className="order-date">
                                        <strong>Date: </strong>
                                        {new Date(order.date).toLocaleDateString()}
                                    </p>
                                </div>
                                {order.type === "P" ? (
                                    <>
                                        <p><strong>Supplier : </strong> {order.supName}</p>
                                    </>
                                ) : (
                                    <>
                                        <p><strong>Customer : </strong> {order.cusName}</p>
                                    </>
                                )}
                                <p>
                                    <strong>Item Name : </strong> {order.itemName || "-"} x {order.quantity}
                                    <br /><br />
                                </p>
                                <p>
                                    <strong>Total : </strong> {order.totalAmount.toFixed(2)} LKR
                                </p>
                            </div>
                            <div className="order-actions">
                                <div className="left-actions">
                                    <button
                                        className="reject-btn"
                                        onClick={() => handleReject(order.type === "P" ? order.poNumber : order.soNumber, new Date().toISOString().split('T')[0])}
                                    >
                                        Decline Order
                                    </button>
                                </div>
                                <div className="right-actions">
                                    <input
                                        type="number"
                                        placeholder="Enter Tx ID"
                                        value={txInputs[order.type === "P" ? order.poNumber : order.soNumber] || ""}
                                        onChange={(e) => handleTxChange(order.type === "P" ? order.poNumber : order.soNumber, e.target.value)}
                                        className="tx-input"
                                    />
                                    <button
                                        className="settle-btn"
                                        onClick={() => handleAccept(order.type === "P" ? order.poNumber : order.soNumber, new Date().toISOString().split('T')[0])}
                                        disabled={!txInputs[order.type === "P" ? order.poNumber : order.soNumber]}
                                    >
                                        Confirm Payment
                                    </button>
                                </div>
                            </div>
                        </div>
                    ))}
                </div>
            )}
        </div>
    );
};

export default PendingOrders;
