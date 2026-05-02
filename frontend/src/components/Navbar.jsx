import React from 'react';
import { Link } from 'react-router-dom';

const Navbar = () => {
    return (
        <nav className="navbar">
            <div className="navbar-brand">
                <Link to="/"><i className="fas fa-ticket-alt"></i> BookMyShow</Link>
            </div>
            <div className="navbar-links">
                <Link to="/">Home</Link>
                <Link to="/bookings">My Bookings</Link>
            </div>
        </nav>
    );
};

export default Navbar;
