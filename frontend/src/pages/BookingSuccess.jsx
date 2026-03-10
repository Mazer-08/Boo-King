import React from 'react';
import { Link } from 'react-router-dom';
import { useSelector } from 'react-redux';

export default function BookingSuccess() {
  const { currentBooking } = useSelector(state => state.booking);

  return (
    <div className="min-h-screen bg-gray-950 flex items-center justify-center px-6">
      <div className="text-center max-w-md">
        <div className="text-8xl mb-6">🎉</div>
        <h1 className="text-4xl font-bold text-white mb-3">Booking Confirmed!</h1>
        <p className="text-gray-400 mb-6">
          Your tickets have been booked successfully. Enjoy the show!
        </p>
        {currentBooking && (
          <div className="bg-gray-900 border border-gray-800 rounded-xl p-4 mb-8 text-left">
            <div className="flex justify-between text-sm">
              <span className="text-gray-400">Booking ID</span>
              <span className="text-white font-mono">#{currentBooking.id}</span>
            </div>
            <div className="flex justify-between text-sm mt-2">
              <span className="text-gray-400">Amount Paid</span>
              <span className="text-green-400 font-semibold">₹{currentBooking.totalAmount?.toFixed(2)}</span>
            </div>
          </div>
        )}
        <div className="flex gap-4 justify-center">
          <Link to="/profile" className="bg-gray-800 hover:bg-gray-700 border border-gray-700 text-white px-6 py-3 rounded-xl font-medium transition">
            My Bookings
          </Link>
          <Link to="/" className="bg-red-600 hover:bg-red-700 text-white px-6 py-3 rounded-xl font-semibold transition">
            Book More
          </Link>
        </div>
      </div>
    </div>
  );
}
