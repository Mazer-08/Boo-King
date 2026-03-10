import { createSlice } from '@reduxjs/toolkit';

const bookingSlice = createSlice({
  name: 'booking',
  initialState: {
    selectedShow: null,
    selectedSeats: [],   // ShowSeat IDs the user clicked
    lockedSeats: [],     // ShowSeat IDs successfully locked
    currentBooking: null,
    bookingStatus: 'idle', // idle | locking | locked | confirming | confirmed | failed
    myBookings: [],
  },
  reducers: {
    setSelectedShow: (state, action) => {
      state.selectedShow = action.payload;
      state.selectedSeats = [];
    },
    toggleSeatSelection: (state, action) => {
      const seatId = action.payload;
      const idx = state.selectedSeats.indexOf(seatId);
      if (idx >= 0) {
        state.selectedSeats.splice(idx, 1); // deselect
      } else {
        state.selectedSeats.push(seatId);   // select
      }
    },
    setLockedSeats: (state, action) => {
      state.lockedSeats = action.payload;
      state.bookingStatus = 'locked';
    },
    setCurrentBooking: (state, action) => {
      state.currentBooking = action.payload;
    },
    setBookingStatus: (state, action) => {
      state.bookingStatus = action.payload;
    },
    setMyBookings: (state, action) => {
      state.myBookings = action.payload;
    },
    clearBooking: (state) => {
      state.selectedSeats = [];
      state.lockedSeats = [];
      state.currentBooking = null;
      state.bookingStatus = 'idle';
    },
  },
});

export const {
  setSelectedShow, toggleSeatSelection, setLockedSeats,
  setCurrentBooking, setBookingStatus, setMyBookings, clearBooking
} = bookingSlice.actions;
export default bookingSlice.reducer;
