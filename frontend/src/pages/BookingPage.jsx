import React, { useState, useEffect } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { eventAPI, bookingAPI } from '../services/api';
import SeatSelector from '../components/SeatSelector';
import { toast } from 'react-toastify';

const BookingPage = () => {
    const { eventId } = useParams();
    const navigate = useNavigate();
    const [event, setEvent] = useState(null);
    const [selectedSeats, setSelectedSeats] = useState([]);
    const [userId, setUserId] = useState('');
    const [loading, setLoading] = useState(true);
    const [booking, setBooking] = useState(false);

    useEffect(() => {
        const fetchEvent = async () => {
            try {
                const response = await eventAPI.getEventById(eventId);
                setEvent(response.data);
            } catch (error) {
                console.error('Error fetching event:', error);
            }
            setLoading(false);
        };
        fetchEvent();
    }, [eventId]);

    const handleBooking = async () => {
        if (!userId.trim()) {
            toast.error('Please enter your User ID');
            return;
        }
        if (selectedSeats.length === 0) {
            toast.error('Please select at least one seat');
            return;
        }

        setBooking(true);
        try {
            const bookingData = { eventId, userId: userId.trim(), seats: selectedSeats };
            const response = await bookingAPI.createBooking(bookingData);
            await bookingAPI.confirmBooking(response.data.id);
            toast.success('Booking confirmed successfully!');
            navigate('/bookings');
        } catch (error) {
            toast.error(error.response?.data?.message || 'Booking failed. Please try again.');
        }
        setBooking(false);
    };

    if (loading) return <div className="loading">Loading...</div>;
    if (!event) return <div className="error">Event not found</div>;

    return (
        <div className="booking-page">
            <h2>Book Tickets - {event.title}</h2>
            <p className="booking-subtitle">{event.venue} | Rs. {event.price} per ticket</p>

            <div className="booking-form">
                <div className="form-group">
                    <label>User ID</label>
                    <input
                        type="text"
                        placeholder="Enter your user ID (e.g., user123)"
                        value={userId}
                        onChange={(e) => setUserId(e.target.value)}
                    />
                </div>
            </div>

            <SeatSelector
                totalSeats={event.totalSeats}
                availableSeats={event.availableSeats}
                onSeatsSelected={setSelectedSeats}
            />

            <div className="booking-summary">
                <h3>Booking Summary</h3>
                <p><strong>Selected Seats:</strong> {selectedSeats.length > 0 ? selectedSeats.join(', ') : 'None'}</p>
                <p><strong>Number of Tickets:</strong> {selectedSeats.length}</p>
                <p className="total-amount"><strong>Total Amount:</strong> Rs. {selectedSeats.length * event.price}</p>
                <button
                    className="btn btn-primary btn-lg"
                    onClick={handleBooking}
                    disabled={booking || selectedSeats.length === 0}
                >
                    {booking ? 'Processing...' : 'Confirm Booking'}
                </button>
            </div>
        </div>
    );
};

export default BookingPage;
