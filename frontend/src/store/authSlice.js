import { createSlice } from '@reduxjs/toolkit';

/**
 * authSlice — Redux Toolkit slice for authentication state.
 *
 * WHY Redux for auth?
 *   Token must be accessible everywhere: the Axios interceptor, the ProtectedRoute,
 *   the Navbar (show profile link if logged in), etc.
 *   Redux is the single source of truth. No prop-drilling through 10 components.
 *
 * createSlice: combines actions + reducers in one place.
 *   Old Redux: separate actionTypes, actionCreators, reducers (3 files min).
 *   Redux Toolkit: one slice = actions + reducers together. Much less boilerplate.
 */
const authSlice = createSlice({
  name: 'auth',
  initialState: {
    user: null,
    token: localStorage.getItem('token') || null, // persist across page refresh
    isAuthenticated: !!localStorage.getItem('token'),
  },
  reducers: {
    loginSuccess: (state, action) => {
      state.user = action.payload.user;
      state.token = action.payload.token;
      state.isAuthenticated = true;
      localStorage.setItem('token', action.payload.token); // persist token
    },
    logout: (state) => {
      state.user = null;
      state.token = null;
      state.isAuthenticated = false;
      localStorage.removeItem('token');
    },
    setUser: (state, action) => {
      state.user = action.payload;
    },
  },
});

export const { loginSuccess, logout, setUser } = authSlice.actions;
export default authSlice.reducer;
