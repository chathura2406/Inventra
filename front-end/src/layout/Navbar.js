import React, { useState } from "react";
import "./Navbar.css";

const Navbar = () => {
    const [isOpen, setIsOpen] = useState(false);

    const navLinks = [
        { name: "Dashboard", href: "/" },
        { name: "Pending Orders", href: "/pendingOrders" },
        { name: "Transactions", href: "/history" },
        { name: "Login", href: "/addUser" },
    ];

    return (
        <nav className="navbar">
            <div className="navbar-container">
                <div className="navbar-logo">INVENTRA</div>
                <div className={`navbar-links ${isOpen ? "active" : ""}`}>
                    {navLinks.map((link) => (
                        <a key={link.name} href={link.href} className="navbar-link">
                            {link.name}
                        </a>
                    ))}
                </div>
                <div className="menu-toggle" onClick={() => setIsOpen(!isOpen)}>
                    <div className={`bar ${isOpen ? "open" : ""}`}></div>
                    <div className={`bar ${isOpen ? "open" : ""}`}></div>
                    <div className={`bar ${isOpen ? "open" : ""}`}></div>
                </div>
            </div>
        </nav>
    );
};

export default Navbar;
