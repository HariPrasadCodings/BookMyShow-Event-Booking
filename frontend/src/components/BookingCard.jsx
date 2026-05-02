import React from 'react';

const BookingCard = ({ booking, onCancel }) => {
    const getStatusColor = (status) => {
        const colors = { PENDING: '#f39c12', CONFIRMED: '#27ae60', CANCELLED: '#e74c3c' };
        return colors[status] || '#95a5a6';
    };

    const formatDate = (dateStr) => {
        return new Date(dateStr).toLocaleDateString('en-IN', {
            day: 'numeric', month: 'short', year: 'numeric', hour: '2-digit', minute: '2-digit'
        });
    };

    return (
        <div className="booking-card">
            <div className="booking-card-header">
                <h3>{booking.eventTitle}</h3>
                <span className="status-badge" style={{ backgroundColor: getStatusColor(booking.status) }}>
                    {booking.status}
                </span>
            </div>
            <div className="booking-card-body">
                <p><strong>Booking ID:</strong> {booking.id}</p>
                <p><strong>Seats:</strong> {booking.seats.join(', ')}</p>
                <p><strong>Total Amount:</strong> Rs. {booking.totalAmount}</p>
                <p><strong>Booked On:</strong> {formatDate(booking.bookingDate)}</p>
            </div>
            {booking.status !== 'CANCELLED' && (
                <button className="btn btn-danger" onClick={() => onCancel(booking.id)}>
                    Cancel Booking
                </button>
            )}
        </div>
    );
};

export default BookingCard;
