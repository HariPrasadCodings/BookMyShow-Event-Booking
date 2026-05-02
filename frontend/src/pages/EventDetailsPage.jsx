import React, { useState, useEffect } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { eventAPI } from '../services/api';

const EventDetailsPage = () => {
    const { id } = useParams();
    const navigate = useNavigate();
    const [event, setEvent] = useState(null);
    const [loading, setLoading] = useState(true);

    useEffect(() => {
        const fetchEvent = async () => {
            try {
                const response = await eventAPI.getEventById(id);
                setEvent(response.data);
            } catch (error) {
                console.error('Error fetching event:', error);
            }
            setLoading(false);
        };
        fetchEvent();
    }, [id]);

    const formatDate = (dateStr) => {
        return new Date(dateStr).toLocaleDateString('en-IN', {
            weekday: 'long', day: 'numeric', month: 'long', year: 'numeric',
            hour: '2-digit', minute: '2-digit'
        });
    };

    if (loading) return <div className="loading">Loading event details...</div>;
    if (!event) return <div className="error">Event not found</div>;

    return (
        <div className="event-details-page">
            <div className="event-details-card">
                <div className="event-details-image">
                    <img src={event.imageUrl || 'https://via.placeholder.com/600x400?text=Event'} alt={event.title} />
                </div>
                <div className="event-details-info">
                    <span className="category-tag">{event.category}</span>
                    <h1>{event.title}</h1>
                    <p className="event-description">{event.description}</p>

                    <div className="event-meta">
                        <div className="meta-item">
                            <i className="fas fa-map-marker-alt"></i>
                            <span>{event.venue}</span>
                        </div>
                        <div className="meta-item">
                            <i className="fas fa-calendar-alt"></i>
                            <span>{formatDate(event.eventDate)}</span>
                        </div>
                        <div className="meta-item">
                            <i className="fas fa-rupee-sign"></i>
                            <span>Rs. {event.price} per ticket</span>
                        </div>
                        <div className="meta-item">
                            <i className="fas fa-chair"></i>
                            <span>{event.availableSeats} / {event.totalSeats} seats available</span>
                        </div>
                    </div>

                    {event.availableSeats > 0 ? (
                        <button className="btn btn-primary btn-lg" onClick={() => navigate(`/book/${event.id}`)}>
                            <i className="fas fa-ticket-alt"></i> Book Now
                        </button>
                    ) : (
                        <button className="btn btn-disabled btn-lg" disabled>Sold Out</button>
                    )}
                </div>
            </div>
        </div>
    );
};

export default EventDetailsPage;
