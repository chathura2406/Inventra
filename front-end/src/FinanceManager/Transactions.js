import React, { useState, useEffect } from 'react';
import axios from 'axios';
import './Transactions.css';
import { Line } from 'react-chartjs-2';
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

export default function Transactions() {

    const [transactions, setTransactions] = useState([]);
    const [monthlyData, setMonthlyData] = useState([]);
    // State for filters
    const [searchTerm, setSearchTerm] = useState('');




    useEffect(() => {
        const loadTransactions = async () => {
            const response = await axios.get("http://localhost:8080/api/v1/getSettledOrdersHistory");
            setTransactions(response.data);
            processChartData(response.data);
        };

        loadTransactions();
    }, []);



    // Filter and sort products
    const filteredProducts = transactions.filter(tx => {
        const txIdMatch = tx.txId?.toString().includes(searchTerm);
        const poSoMatch =
            (tx.type === "P" && tx.poNumber?.toString().includes(searchTerm)) ||
            (tx.type === "S" && tx.soNumber?.toString().includes(searchTerm));
        const supMatch = tx.supName?.toLowerCase().includes(searchTerm.toLowerCase());
        const cusMatch = tx.cusName?.toLowerCase().includes(searchTerm.toLowerCase());
        const itemMatch = tx.itemName?.toLowerCase().includes(searchTerm.toLowerCase());

        return txIdMatch || poSoMatch || supMatch || cusMatch || itemMatch;
    })



    //Line chart data and options
    const processChartData = (data) => {
        const dailyTotals = {};

        data.forEach(tx => {
            const date = new Date(tx.date).toISOString().split('T')[0]; // e.g., '2025-04-22'
            if (!dailyTotals[date]) {
                dailyTotals[date] = 0;
            }
            dailyTotals[date] += tx.totalAmount;
        });

        // Sort the dates chronologically
        const sortedDates = Object.keys(dailyTotals).sort();

        const chartLabels = sortedDates;
        const chartValues = sortedDates.map(date => dailyTotals[date]);



        setMonthlyData({
            labels: chartLabels,
            datasets: [
                {
                    label: 'Transaction Amount (Daily)',
                    data: chartValues,
                    borderColor: 'rgb(13, 31, 225)',
                    tension: 0.3,
                    fill: true,
                    backgroundColor: 'rgba(13, 31, 225, 0.3)',
                    pointBackgroundColor: 'white',
                    pointBorderColor: 'rgb(3, 21, 21)'
                }
            ]
        });
    };


    const options = {
        responsive: true,
        plugins: {
            legend: {
                position: 'top',
            }
        },
        scales: {
            x: {
                type: 'category',
                title: {
                    display: true,
                    text: 'Date'
                }
            },
            y: {
                beginAtZero: true,
                title: {
                    display: true,
                    text: 'Amount (LKR)'
                }
            }
        }

    };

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
                        <span>TX ID</span>
                        <span>PO/SO ID</span>
                        <span>Date</span>
                        <span>Supplier/Customer</span>
                        <span>Item</span>
                        <span>Amount</span>
                    </div>

                    {/* Transactions */}
                    {filteredProducts.map((tx) => (
                        <div key={tx.txId} className="transaction-row">
                            <span className="tx-id">{tx.txId}</span>
                            <span className="tx-po">{tx.type === "P" ? tx.poNumber : tx.soNumber}</span>
                            <span className="tx-date">{tx.date}</span>
                            <span className="tx-supplier-customer">
                                {tx.type === "P" ? (
                                    <span className="sup-label">{tx.supName}</span>
                                ) : (
                                    <span className="cus-label">{tx.cusName}</span>
                                )}
                            </span>
                            <span className="tx-item">{tx.itemName} × {tx.quantity}</span>
                            <span className={`tx-amount ${tx.type === "P" ? "amount-red" : "amount-green"}`}>
                                {tx.type === "P" ? "-" : "+"}{tx.totalAmount.toFixed(2)} LKR
                            </span>
                        </div>
                    ))}
                </div>

                <div className="chart-container">
                    <h2>Monthly Transaction History</h2>
                    {monthlyData.labels && <Line data={monthlyData} options={options} />}
                </div>
            </div>
        </div>
    );
}

