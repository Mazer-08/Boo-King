import React, { useEffect, useState } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { useDispatch, useSelector } from 'react-redux';
import { toggleSeatSelection, setCurrentBooking, setBookingStatus } from '../store/bookingSlice';
import { movieApi } from '../api/movieApi';
import { bookingApi } from '../api/bookingApi';

const SEAT_COLORS = {
  AVAILABLE: { REGULAR: 'bg-blue-900 hover:bg-blue-700 border-blue-700', PREMIUM: 'bg-purple-900 hover:bg-purple-700 border-purple-700', VIP: 'bg-amber-800 hover:bg-amber-700 border-amber-600' },
  SELECTED: 'bg-green-600 border-green-400',
  LOCKED: 'bg-gray-700 border-gray-600 cursor-not-allowed opacity-50',
  BOOKED: 'bg-gray-800 border-gray-700 cursor-not-allowed opacity-30',
};

export default function SeatSelection() {
  const { showId } = useParams();
  const [seats, setSeats] = useState([]);
  const [loading, setLoading] = useState(true);
  const dispatch = useDispatch();
  const navigate = useNavigate();
  const selectedSeats = useSelector(state => state.booking.selectedSeats);

  useEffect(() => {
    movieApi.getSeatsForShow(showId)
      .then(res => { setSeats(res.data); setLoading(false); })
      .catch(() => setLoading(false));
  }, [showId]);

  const handleSeatClick = (seat) => {
    if (seat.status !== 'AVAILABLE') return;
    dispatch(toggleSeatSelection(seat.id));
  };

  const handleLockSeats = async () => {
    if (selectedSeats.length === 0) return;
    dispatch(setBookingStatus('locking'));
    try {
      const res = await bookingApi.lockSeats({ showId: parseInt(showId), showSeatIds: selectedSeats });
      dispatch(setCurrentBooking(res.data));
      navigate('/booking/confirm');
    } catch (err) {
      alert('Failed to lock seats: ' + (err.response?.data?.message || err.message));
      dispatch(setBookingStatus('idle'));
    }
  };

  const getSeatColorClass = (seat) => {
    if (selectedSeats.includes(seat.id)) return `${SEAT_COLORS.SELECTED} border`;
    if (seat.status === 'LOCKED') return `${SEAT_COLORS.LOCKED} border`;
    if (seat.status === 'BOOKED') return `${SEAT_COLORS.BOOKED} border`;
    const colors = SEAT_COLORS.AVAILABLE[seat.seatType] || SEAT_COLORS.AVAILABLE.REGULAR;
    return `${colors} border cursor-pointer`;
  };

  const selectedTotal = seats
    .filter(s => selectedSeats.includes(s.id))
    .reduce((sum, s) => sum + (s.price || 0), 0);

  if (loading) return <div className="min-h-screen flex items-center justify-center"><div className="text-gray-400 animate-pulse">Loading seats...</div></div>;

  // Group by row
  const rows = seats.reduce((acc, seat) => {
    const row = seat.seatNumber?.charAt(0) || 'A';
    if (!acc[row]) acc[row] = [];
    acc[row].push(seat);
    return acc;
  }, {});

  return (
    <div className="min-h-screen bg-gray-950 px-6 py-10">
      <div className="max-w-3xl mx-auto">
        <h2 className="text-2xl font-bold text-white mb-2">Select Seats</h2>
        <p className="text-gray-400 mb-6">Click to select. Green = selected. Gray = taken.</p>

        {/* Screen */}
        <div className="text-center mb-8">
          <div className="inline-block w-3/4 h-3 bg-gradient-to-r from-transparent via-red-500 to-transparent rounded-full mb-2" />
          <div className="text-gray-500 text-xs tracking-widest">SCREEN</div>
        </div>

        {/* Legend */}
        <div className="flex gap-4 mb-6 flex-wrap">
          <div className="flex items-center gap-2"><div className="w-4 h-4 rounded bg-blue-900 border border-blue-700" /><span className="text-xs text-gray-400">Regular</span></div>
          <div className="flex items-center gap-2"><div className="w-4 h-4 rounded bg-purple-900 border border-purple-700" /><span className="text-xs text-gray-400">Premium</span></div>
          <div className="flex items-center gap-2"><div className="w-4 h-4 rounded bg-amber-800 border border-amber-600" /><span className="text-xs text-gray-400">VIP</span></div>
          <div className="flex items-center gap-2"><div className="w-4 h-4 rounded bg-green-600 border border-green-400" /><span className="text-xs text-gray-400">Selected</span></div>
          <div className="flex items-center gap-2"><div className="w-4 h-4 rounded bg-gray-700 border border-gray-600 opacity-50" /><span className="text-xs text-gray-400">Taken</span></div>
        </div>

        {/* Seat grid */}
        <div className="space-y-2">
          {Object.entries(rows).map(([row, rowSeats]) => (
            <div key={row} className="flex items-center gap-2">
              <span className="text-gray-500 text-sm w-6 text-center">{row}</span>
              <div className="flex gap-1 flex-wrap">
                {rowSeats.sort((a, b) => a.seatNumber?.localeCompare(b.seatNumber)).map(seat => (
                  <button
                    key={seat.id}
                    onClick={() => handleSeatClick(seat)}
                    className={`w-8 h-8 rounded text-xs font-medium transition-all ${getSeatColorClass(seat)}`}
                    title={`${seat.seatNumber} - ${seat.seatType} - ₹${seat.price || 0}`}
                  >
                    {seat.seatNumber?.slice(1)}
                  </button>
                ))}
              </div>
            </div>
          ))}
        </div>

        {/* Booking summary */}
        {selectedSeats.length > 0 && (
          <div className="fixed bottom-0 left-0 right-0 bg-gray-900 border-t border-gray-800 px-6 py-4 flex items-center justify-between">
            <div>
              <div className="text-white font-semibold">{selectedSeats.length} seat(s) selected</div>
              <div className="text-gray-400 text-sm">Total: ₹{selectedTotal.toFixed(2)}</div>
            </div>
            <button
              onClick={handleLockSeats}
              className="bg-red-600 hover:bg-red-700 text-white px-8 py-3 rounded-xl font-semibold transition"
            >
              Proceed to Pay →
            </button>
          </div>
        )}
      </div>
    </div>
  );
}
