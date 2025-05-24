import React, { useEffect, useState } from "react";
import { saveAs } from 'file-saver';
import { motion } from "framer-motion";
import "./Orders.css";

const Orders = () => {
    const [orders, setOrders] = useState([]);
    const [loading, setLoading] = useState(false);
    const [popupPoNumber, setPopupPoNumber] = useState(null); // Track which order is in popup
    const [popupPoNumberConfirmed, setPopupPoNumberConfirmed] = useState(null);
    const [rejectionReason, setRejectionReason] = useState('');
    const [aiReasonError, setAiReasonError] = useState(null);
    const [isGenerating, setIsGenerating] = useState(false);



    useEffect(() => {
        fetchConfirmedOrders();
    }, []);

    const fetchConfirmedOrders = async () => {
        setLoading(true);
        try {
            const response = await fetch("http://localhost:8080/api/v1/getSettledOrders");
            const data = await response.json();
            setOrders(data);
        } catch (error) {
            console.error("Failed to fetch confirmed orders:", error);
        } finally {
            setLoading(false);
        }
    };

    const handleAccept = async (poNumber, date) => {

        try {

            const response = await fetch(`http://localhost:8080/api/v1/${poNumber}/finalize`, {
                method: "PUT",
                headers: {
                    'Content-Type': 'application/json',
                },
                body: JSON.stringify({ date: date })
            });
            if (response.ok) {
                setOrders((prev) => prev.filter((order) => order.poNumber !== poNumber));
            } else {
                const msg = await response.text();
                alert(msg);
            }
        } catch (error) {
            console.error("Error settling order:", error);
        }
    };

    const handleReject = async (poNumber, reason, date) => {
        try {
            const response = await fetch(`http://localhost:8080/api/v1/${poNumber}/rejectBySk?rejectReason=${encodeURIComponent(reason)}`, {
                method: "PUT",
                headers: {
                    'Content-Type': 'application/json',
                },
                body: JSON.stringify({ date: date })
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

    const handleGenerateAIReason = async () => {
        setIsGenerating(true); // Start loading
        try {
            const response = await fetch(`http://localhost:8080/api/v1/${popupPoNumber}/generateAIReason`);
            if (!response.ok) {
                throw new Error('Failed to generate AI reason');
            }
            const reason = await response.text(); // Using .text() instead of .json()
            setRejectionReason(reason);
            setAiReasonError(null);
        } catch (error) {
            setAiReasonError({
                timestamp: new Date().toISOString(),
                status: 500,
                error: "Internal Server Error",
                path: `http://localhost:8080/api/v1/${popupPoNumber}/generateAIReason`
            });
        } finally {
            setIsGenerating(false); // Stop loading (runs even if error occurs)
        }
    };

    const togglePopup = (poNumber) => {
        setPopupPoNumber(poNumber); // Open popup for specific order
    };

    const closePopup = () => {
        setPopupPoNumber(null); // Close popup
    };


    const openConfirmPopup = (poNumber) => {
        setPopupPoNumberConfirmed(poNumber); // Open popup for specific order
    };

    const closeConfirmPopup = () => {
        setPopupPoNumberConfirmed(null); // Close popup
    };


    const downloadReports = async (poNumber) => {
        try {
            const response = await fetch(`http://localhost:8080/api/v1/${poNumber}/downloadGRN`);

            if (!response.ok) {
                throw new Error(`Failed to download GRN: ${response.statusText}`);
            }

            const blob = await response.blob();

            // This will force the browser's save dialog
            saveAs(blob, `GRN_${poNumber}.pdf`);

        } catch (error) {
            console.error('Download error:', error);
            alert(`Download failed: ${error.message}`);
        }
    };


    return (
        <div className={`pending-orders-container ${popupPoNumber ? 'popup-active' : ''}`}>
            <h2>Pending Orders</h2>

            {loading ? (
                <p className="loading-text">Loading...</p>
            ) : orders.length === 0 ? (
                <p className="empty-text">No confirmed orders to display.</p>
            ) : (
                <div className="orders-list">
                    {orders.map((order) => {
                        // Determine order type
                        const isPurchase = !!order.supName;

                        // Set order number and party details
                        const orderNumber = isPurchase ? order.poNumber : order.soNumber;
                        const partyLabel = isPurchase ? "Supplier" : "Customer";
                        const partyName = isPurchase ? order.supName : order.cusName;
                        const orderTypeTag = isPurchase ? "Purchase Order" : "Sell Order";
                        const orderTypeClass = isPurchase ? "purchase-tag" : "sell-tag";

                        return (
                            <div className="order-card" key={orderNumber}>
                                <div className="order-info">
                                    <div className="order-header">
                                        <span className={`order-type-tag ${orderTypeClass}`}>
                                            {orderTypeTag}
                                        </span>
                                        <p className="p1">
                                            <strong>
                                                {orderTypeTag} [#{orderNumber}]
                                            </strong>
                                        </p>
                                        <p className="order-date">
                                            <strong>Date: </strong>
                                            {new Date(order.date).toLocaleDateString()}
                                        </p>
                                    </div>
                                    <p>
                                        <strong>{partyLabel} : </strong> {partyName}
                                    </p>
                                    <p>
                                        <strong>Item Name : </strong> {order.itemName} x {order.quantity}
                                    </p>
                                    <p>
                                        <strong>Total : </strong> {order.totalAmount.toFixed(2)} LKR
                                    </p>
                                </div>

                                <div className="order-actions">
                                    <div className="left-actions">
                                        <button className="reject-btn" onClick={() => togglePopup(orderNumber)}>
                                            Reject Order
                                        </button>
                                    </div>
                                    <div className="right-actions">
                                        <button className="settle-btn" onClick={() => { handleAccept(orderNumber, new Date().toISOString().split('T')[0]); openConfirmPopup(orderNumber); }}>
                                            Confirm Payment
                                        </button>
                                    </div>
                                </div>
                            </div>
                        );
                    })}
                </div>
            )}

            {/* Popup reject*/}
            {popupPoNumber && (
                <div className="popup-reason" onClick={closePopup}>
                    <div className="popup" onClick={(e) => e.stopPropagation()}>
                        <h2>Reject Order #{popupPoNumber}</h2>
                        <p className="reject-instruction">Please provide a reason for rejection:</p>

                        <textarea
                            className="reason-textarea"
                            placeholder={
                                isGenerating ? "Generating AI reason..." : "Enter rejection reason..."
                            }
                            value={rejectionReason}
                            onChange={(e) => setRejectionReason(e.target.value)}
                            disabled={isGenerating} // Disable input during generation
                            style={{
                                width: '100%',
                                padding: '10px'
                            }} // Needed for absolute positioning of animation
                        />

                        {/* Show loading animation when generating AI reason */}
                        {isGenerating && (
                            <motion.div
                                style={{
                                    position: 'absolute',
                                    left: '50%',
                                    top: '50%',
                                    transform: 'translate(-50%, -50%)',
                                    display: 'flex',
                                    gap: '6px',
                                    pointerEvents: 'none', // Allows clicking through the overlay
                                }}
                                initial={{ opacity: 0 }}
                                animate={{ opacity: 1 }}
                            >
                                {[0, 1, 2].map((i) => (
                                    <motion.span
                                        key={i}
                                        style={{
                                            display: "inline-block",
                                            width: "8px",
                                            height: "8px",
                                            background: "white",
                                            borderRadius: "50%",
                                        }}
                                        animate={{
                                            y: [0, -5, 0],
                                        }}
                                        transition={{
                                            duration: 0.8,
                                            repeat: Infinity,
                                            repeatType: "loop",
                                            delay: i * 0.15,
                                        }}
                                    />
                                ))}
                            </motion.div>
                        )}

                        <div className="ai-reason-section">
                            <button
                                className="generate-ai-btn"
                                onClick={handleGenerateAIReason}
                            >
                                Generate AI Reason
                            </button>
                        </div>

                        {aiReasonError && (
                            <div className="ai-error">
                                {JSON.stringify(aiReasonError, null, 2)}
                            </div>
                        )}

                        <div className="action-buttons">
                            <button
                                className="submit-btn"
                                onClick={() => {
                                    handleReject(popupPoNumber, rejectionReason, new Date().toISOString().split('T')[0]);
                                    closePopup();
                                }}
                                disabled={!rejectionReason}
                            >
                                Submit
                            </button>
                            <button
                                className="cancel-btn"
                                onClick={() => {
                                    closePopup(); // Close the popup
                                    setRejectionReason(""); // Clear the rejection reason
                                }}
                            >
                                Cancel
                            </button>
                        </div>
                    </div>
                </div>
            )}


            {/* Confirm popup */}
            {popupPoNumberConfirmed && (
                <div className="popup-reason" onClick={closeConfirmPopup}>
                    <div className="popup" onClick={(e) => e.stopPropagation()}>
                        <h2>Order #{popupPoNumberConfirmed} Finalized</h2>
                        <p className="reject-instruction">Download the GRN here</p>


                        <div className="action-buttons">
                            <button
                                className="submit-btn"
                                onClick={() => {
                                    downloadReports(popupPoNumberConfirmed);
                                    closeConfirmPopup();
                                }}

                            >
                                Download
                            </button>
                            <button
                                className="cancel-btn"
                                onClick={closeConfirmPopup}
                            >
                                Cancel
                            </button>
                        </div>
                    </div>
                </div>
            )}



        </div>
    );
};

export default Orders;