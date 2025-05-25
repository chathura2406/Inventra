import React, { useState, useEffect } from 'react';
import './Inventory.css';
import axios from 'axios';

const Inventory = () => {
    const [activeTab, setActiveTab] = useState('stocks');
    const [historyData, setHistoryData] = useState([]);
    const [stockData, setStockData] = useState([]);
    const [loading, setLoading] = useState(true);
    const [showUpdateModal, setShowUpdateModal] = useState(false);
    const [showAddModal, setShowAddModal] = useState(false);
    const [selectedItem, setSelectedItem] = useState(null);
    const [formData, setFormData] = useState({
        itemCode: '',
        itemName: '',
        maxStock: 0,
        inStock: 0
    });
    const [searchTerm, setSearchTerm] = useState('');

    useEffect(() => {
        const loadData = async () => {
            setLoading(true);
            try {
                if (activeTab === 'history') {
                    const response = await axios.get("http://localhost:8080/api/v1/getSettledOrdersHistory");
                    setHistoryData(response.data);
                } else {
                    const response = await axios.get("http://localhost:8080/api/v1/getStocks");
                    setStockData(response.data);
                }
            } catch (error) {
                console.error("Error loading data:", error);
            } finally {
                setLoading(false);
            }
        };

        loadData();
    }, [activeTab]);

    const handleInputChange = (e) => {
        const { name, value } = e.target;
        setFormData({
            ...formData,
            [name]: name === 'maxStock' || name === 'inStock' ? parseInt(value) : value
        });
    };

    const handleUpdateItem = (item) => {
        setSelectedItem(item);
        setFormData({
            itemCode: item.itemCode,
            itemName: item.itemName,
            maxStock: item.maxStock,
            inStock: item.inStock
        });
        setShowUpdateModal(true);
    };

    const handleAddItem = () => {
        setFormData({
            itemCode: '',
            itemName: '',
            maxStock: 0,
            inStock: 0
        });
        setShowAddModal(true);
    };

    const handleDeleteItem = async (itemCode) => {
        try {
            await axios.delete(`http://localhost:8080/api/v1/deleteItem/${itemCode}`);
            setStockData(prevData => prevData.filter(item => item.itemCode !== itemCode));
            alert("Item deleted successfully.");
        } catch (error) {
            console.error("Error deleting item:", error);
            alert("Error deleting item. Please try again.");
        }
    };

    const saveUpdatedItem = async () => {
        const updatedItem = {
            ...formData,
            image: selectedItem.image || 'https://images.unsplash.com/photo-1593642634402-b0eb5e2eebc9?ixlib=rb-1.2.1&auto=format&fit=crop&w=300&q=80'
        };

        try {
            const response = await axios.put(`http://localhost:8080/api/v1/updateItem/${selectedItem.itemCode}`, updatedItem);

            // Update the local state with the updated item
            const updatedStocks = stockData.map(item =>
                item.id === selectedItem.id ? response.data : item
            );

            setStockData(updatedStocks);
            setShowUpdateModal(false);
        } catch (error) {
            console.error('Error updating item:', error);
            alert('Error updating item. Please try again.');
        }
    };


    const saveNewItem = async () => {
        const newItem = {
            ...formData,
            image: 'https://images.unsplash.com/photo-1593642634402-b0eb5e2eebc9?ixlib=rb-1.2.1&auto=format&fit=crop&w=300&q=80'
        };

        try {
            const response = await axios.post('http://localhost:8080/api/v1/addItem', newItem);

            // If backend returns saved item
            setStockData(prev => [...prev, response.data]);

            setShowAddModal(false);
        } catch (error) {
            console.error('Error adding item:', error);
            alert('Error adding item. Please try again.');
        }
    };



    const filteredProducts = historyData.filter(tx => {
        const matchesSearch =
            tx.txId?.toString().includes(searchTerm) ||
            tx.poNumber?.toString().includes(searchTerm) ||
            tx.soNumber?.toString().includes(searchTerm) ||
            tx.supName?.toLowerCase().includes(searchTerm.toLowerCase()) ||
            tx.cusName?.toLowerCase().includes(searchTerm.toLowerCase()) ||
            tx.itemName?.toLowerCase().includes(searchTerm.toLowerCase());
        return matchesSearch;
    });

    console.log('showAddModal:', showAddModal, 'showUpdateModal:', showUpdateModal);

    return (
        <div className="inventory-container">

            <div className="tab-container">
                <button
                    className={`tab-button ${activeTab === 'stocks' ? 'active' : ''}`}
                    onClick={() => setActiveTab('stocks')}
                >
                    Stocks
                </button>
                <button
                    className={`tab-button ${activeTab === 'history' ? 'active' : ''}`}
                    onClick={() => setActiveTab('history')}
                >
                    History
                </button>
            </div>

            <div className="content-container">
                {loading ? (
                    <div className="loading">Loading...</div>
                ) : activeTab === 'history' ? (
                    <div className="search-with-filters">
                        <div className="search-bar">
                            <input
                                type="text"
                                placeholder="Search transactions..."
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
                                <div className="transaction-row header">
                                    <span>Date</span>
                                    <span>Order ID</span>
                                    <span>Party</span>
                                    <span>Item</span>
                                    <span>Quantity</span>
                                </div>
                                {filteredProducts.map((tx) => {
                                    // Determine order type
                                    const isPurchase = !!tx.supName;
                                    const orderId = isPurchase ? tx.poNumber : tx.soNumber;
                                    const partyName = isPurchase ? tx.supName : tx.cusName;
                                    const quantityClass = isPurchase ? "qty-green" : "qty-red";
                                    const quantitySign = isPurchase ? "+" : "-";
                                    return (
                                        <div key={tx.txId} className="transaction-row">
                                            <span className="tx-date">{tx.date}</span>
                                            <span className="tx-po">{orderId}</span>
                                            <span className="tx-party">{partyName}</span>
                                            <span className="tx-item">{tx.itemName}</span>
                                            <span className={`tx-quantity ${quantityClass}`}>
                                                {quantitySign}{tx.quantity}
                                            </span>
                                        </div>
                                    );
                                })}
                            </div>
                        </div>
                    </div>
                ) : (
                    <div className="stocks-container">
                        <div className="stocks-header">
                            <h2>Current Stock</h2>
                            <button className="add-button" onClick={handleAddItem}>+ Add Stock</button>
                        </div>
                        <div className="stock-cards">
                            {stockData.map((item) => (
                                <div className="stock-card" key={item.id}>
                                    <div className="card-image">
                                        <img src={item.image} alt={item.itemName} />
                                    </div>
                                    <div className="card-content">
                                        <h3>{item.itemName}</h3>
                                        <p className="item-code">{item.itemCode}</p>
                                        <div className="stock-info">
                                            <div className="stock-level">
                                                <span className="label">In Stock:</span>
                                                <span className="value">{item.inStock}</span>
                                            </div>
                                            <div className="stock-level">
                                                <span className="label">Max Stock:</span>
                                                <span className="value">{item.maxStock}</span>
                                            </div>
                                        </div>
                                        <div className="card-actions">
                                            <button
                                                className="update-button"
                                                onClick={() => handleUpdateItem(item)}
                                            >
                                                Update
                                            </button>
                                            <button
                                                className="delete-button"
                                                onClick={() => handleDeleteItem(item.itemCode)}
                                            >
                                                Delete
                                            </button>
                                        </div>
                                    </div>
                                </div>
                            ))}
                        </div>
                    </div>
                )}
            </div>

            {/* Update Modal */}
            {showUpdateModal && (
                <div className="modal-overlay" onClick={() => setShowUpdateModal(false)}>
                    <div className="modal" onClick={(e) => e.stopPropagation()}>
                        <h2>Update Stock</h2>
                        <form>
                            <div className="form-group">
                                <label>Item Code:</label>
                                <input
                                    type="text"
                                    name="itemCode"
                                    value={formData.itemCode}
                                    onChange={handleInputChange}
                                />
                            </div>
                            <div className="form-group">
                                <label>Item Name:</label>
                                <input
                                    type="text"
                                    name="itemName"
                                    value={formData.itemName}
                                    onChange={handleInputChange}
                                />
                            </div>
                            <div className="form-group">
                                <label>Max Stock:</label>
                                <input
                                    type="number"
                                    name="maxStock"
                                    value={formData.maxStock}
                                    onChange={handleInputChange}
                                />
                            </div>
                            <div className="form-group">
                                <label>In Stock:</label>
                                <input
                                    type="number"
                                    name="inStock"
                                    value={formData.inStock}
                                    onChange={handleInputChange}
                                />
                            </div>
                            <div className="modal-actions">
                                <button type="button" onClick={() => setShowUpdateModal(false)}>
                                    Cancel
                                </button>
                                <button type="button" className="save-button" onClick={saveUpdatedItem}>
                                    Save Changes
                                </button>
                            </div>
                        </form>
                    </div>
                </div>
            )}

            {/* Add Modal */}
            {showAddModal && (
                <div className="modal-overlay">
                    <div className="modal">
                        <button className="modal-close" onClick={() => setShowAddModal(false)}>×</button>
                        <h2>Add New Stock</h2>
                        <form>
                            <div className="form-group">
                                <label>Item Code:</label>
                                <input
                                    type="text"
                                    name="itemCode"
                                    value={formData.itemCode}
                                    onChange={handleInputChange}
                                />
                            </div>
                            <div className="form-group">
                                <label>Item Name:</label>
                                <input
                                    type="text"
                                    name="itemName"
                                    value={formData.itemName}
                                    onChange={handleInputChange}
                                />
                            </div>
                            <div className="form-group">
                                <label>Max Stock:</label>
                                <input
                                    type="number"
                                    name="maxStock"
                                    value={formData.maxStock}
                                    onChange={handleInputChange}
                                />
                            </div>
                            <div className="form-group">
                                <label>In Stock:</label>
                                <input
                                    type="number"
                                    name="inStock"
                                    value={formData.inStock}
                                    onChange={handleInputChange}
                                />
                            </div>
                            <div className="modal-actions">
                                <button type="button" onClick={() => setShowAddModal(false)}>
                                    Cancel
                                </button>
                                <button type="button" className="save-button" onClick={saveNewItem}>
                                    Add Item
                                </button>
                            </div>
                        </form>
                    </div>
                </div>
            )}
        </div>
    );
};

export default Inventory;