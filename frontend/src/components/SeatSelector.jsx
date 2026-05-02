import React, { useState } from 'react';

const SeatSelector = ({ totalSeats, availableSeats, onSeatsSelected }) => {
    const [selectedSeats, setSelectedSeats] = useState([]);

    const rows = Math.ceil(Math.min(totalSeats, 100) / 10);
    const rowLetters = 'ABCDEFGHIJ'.split('');

    const toggleSeat = (seatLabel) => {
        const updated = selectedSeats.includes(seatLabel)
            ? selectedSeats.filter(s => s !== seatLabel)
            : [...selectedSeats, seatLabel];
        setSelectedSeats(updated);
        onSeatsSelected(updated);
    };

    return (
        <div className="seat-selector">
            <div className="screen-label">SCREEN</div>
            <div className="seat-grid">
                {rowLetters.slice(0, rows).map(row => (
                    <div key={row} className="seat-row">
                        <span className="row-label">{row}</span>
                        {Array.from({ length: 10 }, (_, i) => {
                            const seatLabel = `${row}${i + 1}`;
                            const isSelected = selectedSeats.includes(seatLabel);
                            const seatIndex = (rowLetters.indexOf(row) * 10) + i;
                            const isAvailable = seatIndex < availableSeats;
                            return (
                                <button
                                    key={seatLabel}
                                    className={`seat ${isSelected ? 'selected' : ''} ${!isAvailable ? 'unavailable' : ''}`}
                                    onClick={() => isAvailable && toggleSeat(seatLabel)}
                                    disabled={!isAvailable}
                                >
                                    {i + 1}
                                </button>
                            );
                        })}
                    </div>
                ))}
            </div>
            <div className="seat-legend">
                <span><span className="seat-demo available"></span> Available</span>
                <span><span className="seat-demo selected"></span> Selected</span>
                <span><span className="seat-demo unavailable"></span> Booked</span>
            </div>
        </div>
    );
};

export default SeatSelector;
