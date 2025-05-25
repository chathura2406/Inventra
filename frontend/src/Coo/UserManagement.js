import React, { useState, useEffect } from 'react';
import axios from 'axios';
import './UserManagement.css';

const UserManagement = () => {
    const [users, setUsers] = useState([]);
    const [loading, setLoading] = useState(false);
    const [error, setError] = useState(null);
    const [message, setMessage] = useState('');

    const apiUrl = 'http://localhost:8080/api/v1';

    const loadUsers = async () => {
        try {
            setLoading(true);
            const token = localStorage.getItem('token');
            console.log('Token:', token); // Debug token
            
            const response = await axios.get(`${apiUrl}/users`, {
                headers: {
                    'Authorization': `Bearer ${token}`
                }
            });
            console.log('Response:', response.data); // Debug response
            setUsers(response.data);
        } catch (err) {
            console.error('Error details:', err.response || err); // Debug error
            setError('Error loading users');
            setMessage(err.response?.data || 'Error loading users');
        } finally {
            setLoading(false);
        }
    };

    const deleteUser = async (userId) => {
        if (window.confirm('Are you sure you want to delete this user?')) {
            try {
                const response = await axios.delete(`${apiUrl}/users/${userId}`, {
                    headers: {
                        'Authorization': `Bearer ${localStorage.getItem('token')}`
                    }
                });
                setMessage(response.data);
                loadUsers(); // Reload the users list
            } catch (err) {
                setMessage(err.response?.data || 'Error deleting user');
            }
        }
    };

    useEffect(() => {
        loadUsers();
    }, []);

    if (loading) {
        return <div className="loading">Loading users...</div>;
    }

    return (
        <div className="user-management-container">
            <h2>User Management</h2>

            <table className="users-table">
                <thead>
                    <tr>
                        <th>ID</th>
                        <th>Username</th>
                        <th>Email</th>
                        <th>Role</th>
                        <th>Actions</th>
                    </tr>
                </thead>
                <tbody>
                    {users.length === 0 ? (
                        <tr>
                            <td colSpan="5" style={{ textAlign: 'center' }}>
                                No users found
                            </td>
                        </tr>
                    ) : (
                        users.map(user => (
                            <tr key={user.id}>
                                <td>{user.id}</td>
                                <td>{user.username}</td>
                                <td>{user.email}</td>
                                <td>{user.role}</td>
                                <td>
                                    <button 
                                        onClick={() => deleteUser(user.id)}
                                        className="btn-danger"
                                    >
                                        Delete
                                    </button>
                                </td>
                            </tr>
                        ))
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

export default UserManagement; 