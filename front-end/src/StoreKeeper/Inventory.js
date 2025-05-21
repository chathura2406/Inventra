import React, { useState, useEffect } from 'react';
import axios from 'axios';
import './Inventory.css';
import {
    Chart as ChartJS,
    LineElement,
    CategoryScale,
    LinearScale,
    PointElement,
    Tooltip,
    Legend
} from 'chart.js';

ChartJS.register(
    LineElement,
    CategoryScale,
    LinearScale,
    PointElement,
    Tooltip,
    Legend
);

export default function Inventory() {

    const [transactions, setTransactions] = useState([]);
    // State for filters
    const [searchTerm, setSearchTerm] = useState('');




    useEffect(() => {
        const loadTransactions = async () => {
            const response = await axios.get("http://localhost:8080/api/v1/getSettledOrdersHistory");
            setTransactions(response.data);

        };

        loadTransactions();
    }, []);



    // Filter and sort products
    const filteredProducts = transactions
        .filter(tx => {
            const matchesSearch = tx.txId.toString().includes(searchTerm) ||
                tx.poNumber.toString().includes(searchTerm) ||
                tx.supName.toLowerCase().includes(searchTerm.toLowerCase()) ||
                tx.itemName.toLowerCase().includes(searchTerm.toLowerCase());


            return matchesSearch;
        })


    return (

        <div className="search-with-filters">

            {/* Search Bar */}
            <div className="search-bar">
                <input
                    type="text"
                    placeholder="Search transactions by tx Id/Po No/Supplier Name/Item Name..."
                    value={searchTerm}
                    onChange={(e) => setSearchTerm(e.target.value)}
                    className="search-input"
                />
            </div>
            <div className="transactions-container">
                <div className="transactions-header">
                    <h2>Transaction History</h2>
                    <div className="transactions-count">{filteredProducts.length} records</div>
                </div>

                <div className="transactions-list">
                    {/* Column Headers */}
                    <div className="transaction-row header">
                        <span>Date</span>
                        <span>Order ID</span>
                        <span>Supplier</span>
                        <span>Item</span>
                        <span>Quantity</span>
                    </div>

                    {/* Transactions */}
                    {filteredProducts.map((tx) => (
                        <div key={tx.txId} className="transaction-row">
                            <span className="tx-date">{tx.date}</span>
                            <span className="tx-po">{tx.poNumber}</span>
                            <span className="tx-supplier">{tx.supName}</span>
                            <span className="tx-item">{tx.itemName} × {tx.quantity}</span>
                            <span className="tx-quantity">+{tx.quantity}</span>
                        </div>
                    ))}
                </div>
            </div>
        </div>
    );
}

