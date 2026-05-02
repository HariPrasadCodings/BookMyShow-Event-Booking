import React from 'react';
import { useNavigate } from 'react-router-dom';

const EventCard = ({ event }) => {
    const navigate = useNavigate();

    const getCategoryColor = (category) => {
        const colors = {
            MOVIE: '#e74c3c',
            CONCERT: '#9b59b6',
            COMEDY: '#f39c12',
            SPORTS: '#27ae60',
            THEATRE: '#3498db'
        };
        return colors[category] || '#95a5a6';
    };

    const formatDate = (dateStr) => {
        return new Date(dateStr).toLocaleDateString('en-IN', {
            day: 'numeric', month: 'short', year: 'numeric', hour: '2-digit', minute: '2-digit'
        });
    };

    return (
        <div className="event-card">
            <div className="event-card-image">
                <img src={event.imageUrl || 'https://via.placeholder.com/300x200?text=Event'} alt={event.title} />
                <span className="category-badge" style={{ backgroundColor: getCategoryColor(event.category) }}>
                    {event.category}
                </span>
            </div>
            <div className="event-card-body">
                <h3>{event.title}</h3>
                <p className="event-venue"><i className="fas fa-map-marker-alt"></i> {event.venue}</p>
                <p className="event-date"><i className="fas fa-calendar"></i> {formatDate(event.eventDate)}</p>
                <div className="event-card-footer">
                    <span className="event-price">Rs. {event.price}</span>
                    <span className="event-seats">{event.availableSeats} seats left</span>
                </div>
                <button className="btn btn-primary" onClick={() => navigate(`/event/${event.id}`)}>
                    View Details
                </button>
            </div>
        </div>
    );
};

export default EventCard;
