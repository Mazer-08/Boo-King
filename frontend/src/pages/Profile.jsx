import React, { useEffect, useState } from 'react';
import { useSelector, useDispatch } from 'react-redux';
import { setMyBookings } from '../store/bookingSlice';
import { bookingApi } from '../api/bookingApi';
import { userApi } from '../api/userApi';

const STATUS_COLORS = {
  CONFIRMED: 'bg-green-900/30 text-green-400 border-green-700',
  PENDING: 'bg-yellow-900/30 text-yellow-400 border-yellow-700',
  CANCELLED: 'bg-gray-800 text-gray-400 border-gray-700',
  FAILED: 'bg-red-900/30 text-red-400 border-red-700',
};

export default function Profile() {
  const dispatch = useDispatch();
  const { myBookings } = useSelector(state => state.booking);
  const [profile, setProfile] = useState(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    Promise.all([
      userApi.getProfile().then(res => setProfile(res.data)).catch(() => {}),
      bookingApi.getMyBookings()
        .then(res => dispatch(setMyBookings(res.data)))
        .catch(() => {}),
    ]).finally(() => setLoading(false));
  }, [dispatch]);

  if (loading) return <div className="min-h-screen flex items-center justify-center"><div className="text-gray-400 animate-pulse">Loading...</div></div>;

  return (
    <div className="min-h-screen bg-gray-950 px-6 py-10">
      <div className="max-w-2xl mx-auto">
        {/* Profile Card */}
        {profile && (
          <div className="bg-gray-900 border border-gray-800 rounded-2xl p-6 mb-8">
            <div className="flex items-center gap-4">
              <div className="w-14 h-14 rounded-full bg-red-600 flex items-center justify-center text-2xl font-bold text-white">
                {profile.name?.charAt(0).toUpperCase()}
              </div>
              <div>
                <h2 className="text-xl font-bold text-white">{profile.name}</h2>
                <p className="text-gray-400">{profile.email}</p>
                {profile.phone && <p className="text-gray-500 text-sm">{profile.phone}</p>}
              </div>
            </div>
          </div>
        )}

        {/* Bookings */}
        <h3 className="text-xl font-bold text-white mb-4">My Bookings</h3>
        {myBookings.length === 0 ? (
          <div className="bg-gray-900 border border-gray-800 rounded-xl p-8 text-center">
            <div className="text-4xl mb-3">🎟️</div>
            <p className="text-gray-400">No bookings yet. Go book some tickets!</p>
          </div>
        ) : (
          <div className="space-y-3">
            {myBookings.map(booking => (
              <div key={booking.id} className="bg-gray-900 border border-gray-800 rounded-xl p-5">
                <div className="flex items-center justify-between mb-3">
                  <span className="text-white font-semibold">Booking #{booking.id}</span>
                  <span className={`text-xs px-3 py-1 rounded-full border ${STATUS_COLORS[booking.status] || STATUS_COLORS.PENDING}`}>
                    {booking.status}
                  </span>
                </div>
                <div className="text-sm text-gray-400 space-y-1">
                  <div>Show ID: {booking.showId}</div>
                  <div>Seats: {booking.bookedSeats?.map(s => s.seatNumber).join(', ') || '—'}</div>
                  <div className="flex justify-between">
                    <span>Total: <span className="text-white font-medium">₹{booking.totalAmount?.toFixed(2)}</span></span>
                    <span>{new Date(booking.createdAt).toLocaleDateString()}</span>
                  </div>
                </div>
              </div>
            ))}
          </div>
        )}
      </div>
    </div>
  );
}
