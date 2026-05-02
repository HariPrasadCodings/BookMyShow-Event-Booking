import React, { useState, useEffect } from 'react';
import { eventAPI } from '../services/api';
import EventCard from '../components/EventCard';

const categories = ['ALL', 'MOVIE', 'CONCERT', 'COMEDY', 'SPORTS', 'THEATRE'];

const HomePage = () => {
    const [events, setEvents] = useState([]);
    const [activeCategory, setActiveCategory] = useState('ALL');
    const [searchKeyword, setSearchKeyword] = useState('');
    const [loading, setLoading] = useState(true);

    useEffect(() => {
        fetchEvents();
    }, [activeCategory]);

    const fetchEvents = async () => {
        setLoading(true);
        try {
            let response;
            if (activeCategory === 'ALL') {
                response = await eventAPI.getAllEvents();
            } else {
                response = await eventAPI.getEventsByCategory(activeCategory);
            }
            setEvents(response.data);
        } catch (error) {
            console.error('Error fetching events:', error);
        }
        setLoading(false);
    };

    const handleSearch = async (e) => {
        e.preventDefault();
        if (!searchKeyword.trim()) {
            fetchEvents();
            return;
        }
        setLoading(true);
        try {
            const response = await eventAPI.searchEvents(searchKeyword);
            setEvents(response.data);
        } catch (error) {
            console.error('Error searching events:', error);
        }
        setLoading(false);
    };

    return (
        <div className="home-page">
            <div className="hero-section">
                <h1>Discover Amazing Events</h1>
                <p>Book tickets for movies, concerts, comedy shows, and more</p>
                <form className="search-bar" onSubmit={handleSearch}>
                    <input
                        type="text"
                        placeholder="Search events, venues, categories..."
                        value={searchKeyword}
                        onChange={(e) => setSearchKeyword(e.target.value)}
                    />
                    <button type="submit"><i className="fas fa-search"></i> Search</button>
                </form>
            </div>

            <div className="category-filters">
                {categories.map(cat => (
                    <button
                        key={cat}
                        className={`category-btn ${activeCategory === cat ? 'active' : ''}`}
                        onClick={() => { setActiveCategory(cat); setSearchKeyword(''); }}
                    >
                        {cat}
                    </button>
                ))}
            </div>

            {loading ? (
                <div className="loading">Loading events...</div>
            ) : (
                <div className="events-grid">
                    {events.length > 0 ? (
                        events.map(event => <EventCard key={event.id} event={event} />)
                    ) : (
                        <p className="no-results">No events found.</p>
                    )}
                </div>
            )}
        </div>
    );
};

export default HomePage;
