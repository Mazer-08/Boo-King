import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { useDispatch, useSelector } from 'react-redux';
import { setBookingStatus, clearBooking } from '../store/bookingSlice';
import { bookingApi } from '../api/bookingApi';

const PAYMENT_METHODS = ['UPI', 'CREDIT_CARD', 'NET_BANKING', 'WALLET'];

export default function BookingConfirm() {
  const navigate = useNavigate();
  const dispatch = useDispatch();
  const { currentBooking, selectedSeats } = useSelector(state => state.booking);
  const [paymentMethod, setPaymentMethod] = useState('UPI');
  const [paymentDetails, setPaymentDetails] = useState('');
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');

  if (!currentBooking) {
    navigate('/');
    return null;
  }

  const handleConfirm = async () => {
    setLoading(true);
    setError('');
    try {
      dispatch(setBookingStatus('confirming'));
      await bookingApi.confirmBooking({
        bookingId: currentBooking.id,
        paymentMethod,
        paymentDetails: paymentDetails || 'N/A',
      });
      dispatch(setBookingStatus('confirmed'));
      navigate('/booking/success');
    } catch (err) {
      setError(err.response?.data?.message || 'Payment failed. Please try again.');
      dispatch(setBookingStatus('locked'));
    } finally {
      setLoading(false);
    }
  };

  const handleCancel = async () => {
    try {
      await bookingApi.cancelBooking(currentBooking.id);
    } catch (e) { /* ignore */ }
    dispatch(clearBooking());
    navigate('/');
  };

  return (
    <div className="min-h-screen bg-gray-950 px-6 py-10">
      <div className="max-w-lg mx-auto">
        <h2 className="text-2xl font-bold text-white mb-6">Confirm Booking</h2>

        <div className="bg-gray-900 border border-gray-800 rounded-2xl p-6 mb-6">
          <h3 className="text-gray-400 text-sm font-medium uppercase tracking-wide mb-4">Booking Summary</h3>
          <div className="flex justify-between text-sm text-gray-300 mb-2">
            <span>Seats Selected</span>
            <span>{selectedSeats.length}</span>
          </div>
          <div className="flex justify-between text-sm text-gray-300 mb-2">
            <span>Booking ID</span>
            <span className="font-mono">#{currentBooking.id}</span>
          </div>
          <div className="flex justify-between font-bold text-white text-lg mt-4 pt-4 border-t border-gray-700">
            <span>Total</span>
            <span className="text-red-400">₹{currentBooking.totalAmount?.toFixed(2)}</span>
          </div>
        </div>

        <div className="bg-gray-900 border border-gray-800 rounded-2xl p-6 mb-6">
          <h3 className="text-gray-400 text-sm font-medium uppercase tracking-wide mb-4">Payment Method</h3>
          <div className="grid grid-cols-2 gap-3 mb-4">
            {PAYMENT_METHODS.map(method => (
              <button
                key={method}
                onClick={() => setPaymentMethod(method)}
                className={`py-2 px-4 rounded-lg text-sm font-medium border transition ${
                  paymentMethod === method
                    ? 'bg-red-600 border-red-500 text-white'
                    : 'bg-gray-800 border-gray-700 text-gray-300 hover:border-gray-500'
                }`}
              >
                {method.replace('_', ' ')}
              </button>
            ))}
          </div>
          <input
            type="text"
            placeholder={paymentMethod === 'UPI' ? 'Enter UPI ID (e.g. user@upi)' : 'Payment details'}
            value={paymentDetails}
            onChange={e => setPaymentDetails(e.target.value)}
            className="w-full bg-gray-800 border border-gray-700 rounded-lg px-4 py-3 text-white focus:outline-none focus:border-red-500 transition text-sm"
          />
        </div>

        {error && (
          <div className="bg-red-900/30 border border-red-500 text-red-400 rounded-lg px-4 py-3 mb-4 text-sm">
            {error}
          </div>
        )}

        <div className="flex gap-3">
          <button
            onClick={handleCancel}
            className="flex-1 bg-gray-800 hover:bg-gray-700 border border-gray-700 text-gray-300 py-3 rounded-xl font-medium transition"
          >
            Cancel
          </button>
          <button
            onClick={handleConfirm}
            disabled={loading}
            className="flex-1 bg-red-600 hover:bg-red-700 disabled:opacity-50 text-white py-3 rounded-xl font-semibold transition"
          >
            {loading ? 'Processing...' : `Pay ₹${currentBooking.totalAmount?.toFixed(2)}`}
          </button>
        </div>
      </div>
    </div>
  );
}
