import { createSlice } from '@reduxjs/toolkit';

const movieSlice = createSlice({
  name: 'movies',
  initialState: {
    movies: [],
    selectedMovie: null,
    shows: [],
    loading: false,
    error: null,
    totalPages: 0,
    currentPage: 0,
  },
  reducers: {
    setMovies: (state, action) => {
      state.movies = action.payload.content;
      state.totalPages = action.payload.totalPages;
      state.loading = false;
    },
    setSelectedMovie: (state, action) => {
      state.selectedMovie = action.payload;
    },
    setShows: (state, action) => {
      state.shows = action.payload;
    },
    setLoading: (state, action) => {
      state.loading = action.payload;
    },
    setError: (state, action) => {
      state.error = action.payload;
      state.loading = false;
    },
    setCurrentPage: (state, action) => {
      state.currentPage = action.payload;
    },
  },
});

export const { setMovies, setSelectedMovie, setShows, setLoading, setError, setCurrentPage } = movieSlice.actions;
export default movieSlice.reducer;
