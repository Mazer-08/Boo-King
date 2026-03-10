import { configureStore } from '@reduxjs/toolkit';
import authReducer from './authSlice';
import movieReducer from './movieSlice';
import bookingReducer from './bookingSlice';

/**
 * Redux Store — configureStore from Redux Toolkit.
 * Automatically sets up Redux DevTools and middleware (thunk for async actions).
 */
export const store = configureStore({
  reducer: {
    auth: authReducer,
    movies: movieReducer,
    booking: bookingReducer,
  },
});
