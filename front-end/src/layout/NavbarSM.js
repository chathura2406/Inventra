import React, { useState } from "react";
import "./NavbarSM.css";

const NavbarSM = () => {
    const [isOpen, setIsOpen] = useState(false);

    const navLinks = [
        { name: "Dashboard", href: "/sales-manager" },
        { name: "Pending Orders", href: "/sales-manager/pending-orders" },
        { name: "Rejected Orders", href: "/sales-manager/rejected-orders" },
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

export default NavbarSM; 