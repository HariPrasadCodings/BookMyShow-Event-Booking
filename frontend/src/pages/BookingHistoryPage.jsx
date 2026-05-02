import React, { useState } from 'react';
import { bookingAPI } from '../services/api';
import BookingCard from '../components/BookingCard';
import { toast } from 'react-toastify';

const BookingHistoryPage = () => {
    const [userId, setUserId] = useState('');
    const [bookings, setBookings] = useState([]);
    const [searched, setSearched] = useState(false);
    const [loading, setLoading] = useState(false);

    const fetchBookings = async (e) => {
        e.preventDefault();
        if (!userId.trim()) {
            toast.error('Please enter your User ID');
            return;
        }
        setLoading(true);
        try {
            const response = await bookingAPI.getBookingsByUserId(userId.trim());
            setBookings(response.data);
            setSearched(true);
        } catch (error) {
            console.error('Error fetching bookings:', error);
            toast.error('Error fetching bookings');
        }
        setLoading(false);
    };

    const handleCancel = async (bookingId) => {
        if (!window.confirm('Are you sure you want to cancel this booking?')) return;
        try {
            await bookingAPI.cancelBooking(bookingId);
            toast.success('Booking cancelled successfully');
            const response = await bookingAPI.getBookingsByUserId(userId.trim());
            setBookings(response.data);
        } catch (error) {
            toast.error('Error cancelling booking');
        }
    };

    return (
        <div className="booking-history-page">
            <h2>My Bookings</h2>
            <form className="search-bar" onSubmit={fetchBookings}>
                <input
                    type="text"
                    placeholder="Enter your User ID (e.g., user123)"
                    value={userId}
                    onChange={(e) => setUserId(e.target.value)}
                />
                <button type="submit"><i className="fas fa-search"></i> Search</button>
            </form>

            {loading && <div className="loading">Loading bookings...</div>}

            {searched && !loading && (
                <div className="bookings-list">
                    {bookings.length > 0 ? (
                        bookings.map(booking => (
                            <BookingCard key={booking.id} booking={booking} onCancel={handleCancel} />
                        ))
                    ) : (
                        <p className="no-results">No bookings found for this user.</p>
                    )}
                </div>
            )}
        </div>
    );
};

export default BookingHistoryPage;
