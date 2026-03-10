import React from 'react';
import { BrowserRouter, Routes, Route, Navigate } from 'react-router-dom';
import { Provider } from 'react-redux';
import { store } from './store/store';
import { useSelector } from 'react-redux';

import Navbar from './components/Navbar';
import Home from './pages/Home';
import Login from './pages/Login';
import Register from './pages/Register';
import MovieDetail from './pages/MovieDetail';
import SeatSelection from './pages/SeatSelection';
import BookingConfirm from './pages/BookingConfirm';
import BookingSuccess from './pages/BookingSuccess';
import Profile from './pages/Profile';

/**
 * ProtectedRoute — HOC (Higher Order Component) pattern.
 *
 * HOC: A function that takes a component and returns a new component
 * with added behavior. Here, the added behavior is "redirect to /login if not authenticated".
 *
 * This keeps auth checking OUT of every page component (SRP).
 * Each page just renders its content — authentication is handled here.
 */
function ProtectedRoute({ children }) {
  const isAuthenticated = useSelector(state => state.auth.isAuthenticated);
  return isAuthenticated ? children : <Navigate to="/login" replace />;
}

function AppRoutes() {
  return (
    <>
      <Navbar />
      <Routes>
        <Route path="/" element={<Home />} />
        <Route path="/login" element={<Login />} />
        <Route path="/register" element={<Register />} />
        <Route path="/movies/:id" element={<MovieDetail />} />
        <Route path="/shows/:showId" element={
          <ProtectedRoute><SeatSelection /></ProtectedRoute>
        } />
        <Route path="/booking/confirm" element={
          <ProtectedRoute><BookingConfirm /></ProtectedRoute>
        } />
        <Route path="/booking/success" element={
          <ProtectedRoute><BookingSuccess /></ProtectedRoute>
        } />
        <Route path="/profile" element={
          <ProtectedRoute><Profile /></ProtectedRoute>
        } />
      </Routes>
    </>
  );
}

export default function App() {
  return (
    <Provider store={store}>
      <BrowserRouter>
        <AppRoutes />
      </BrowserRouter>
    </Provider>
  );
}
