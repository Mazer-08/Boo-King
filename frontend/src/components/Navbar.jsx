import React from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { useSelector, useDispatch } from 'react-redux';
import { logout } from '../store/authSlice';

export default function Navbar() {
  const { isAuthenticated, user } = useSelector(state => state.auth);
  const dispatch = useDispatch();
  const navigate = useNavigate();

  const handleLogout = () => {
    dispatch(logout());
    navigate('/login');
  };

  return (
    <nav className="bg-gray-900 border-b border-gray-800 px-6 py-4 flex items-center justify-between">
      <Link to="/" className="text-2xl font-bold text-red-500 tracking-tight">
        🎬 BookMyShow
      </Link>
      <div className="flex items-center gap-6">
        <Link to="/" className="text-gray-300 hover:text-white transition">Movies</Link>
        {isAuthenticated ? (
          <>
            <Link to="/profile" className="text-gray-300 hover:text-white transition">
              {user?.name || 'Profile'}
            </Link>
            <button
              onClick={handleLogout}
              className="bg-red-600 hover:bg-red-700 px-4 py-2 rounded-lg text-sm font-medium transition"
            >
              Logout
            </button>
          </>
        ) : (
          <>
            <Link to="/login" className="text-gray-300 hover:text-white transition">Login</Link>
            <Link to="/register"
              className="bg-red-600 hover:bg-red-700 px-4 py-2 rounded-lg text-sm font-medium transition">
              Register
            </Link>
          </>
        )}
      </div>
    </nav>
  );
}
