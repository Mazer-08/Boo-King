import React, { useEffect } from 'react';
import { useDispatch, useSelector } from 'react-redux';
import { Link } from 'react-router-dom';
import { setMovies, setLoading, setError } from '../store/movieSlice';
import { movieApi } from '../api/movieApi';

export default function Home() {
  const dispatch = useDispatch();
  const { movies, loading, error } = useSelector(state => state.movies);

  useEffect(() => {
    dispatch(setLoading(true));
    movieApi.getMovies()
      .then(res => dispatch(setMovies(res.data)))
      .catch(err => dispatch(setError(err.message)));
  }, [dispatch]);

  if (loading) return (
    <div className="min-h-screen flex items-center justify-center">
      <div className="text-gray-400 text-lg animate-pulse">Loading movies...</div>
    </div>
  );

  return (
    <div className="min-h-screen bg-gray-950 px-6 py-10">
      <div className="max-w-6xl mx-auto">
        <h2 className="text-3xl font-bold text-white mb-2">Now Showing</h2>
        <p className="text-gray-400 mb-8">Book your tickets for the latest movies</p>

        {error && (
          <div className="bg-yellow-900/30 border border-yellow-600 text-yellow-400 rounded-lg px-4 py-3 mb-6">
            Could not load movies. Make sure movie-service is running.
          </div>
        )}

        {movies.length === 0 && !loading && !error && (
          <div className="text-center py-20">
            <div className="text-6xl mb-4">🎬</div>
            <p className="text-gray-400">No movies yet. Add some via the API!</p>
          </div>
        )}

        <div className="grid grid-cols-2 sm:grid-cols-3 lg:grid-cols-4 gap-6">
          {movies.map(movie => (
            <Link to={`/movies/${movie.id}`} key={movie.id}>
              <div className="bg-gray-900 border border-gray-800 rounded-xl overflow-hidden hover:border-red-500 hover:shadow-lg hover:shadow-red-900/20 transition-all duration-200 cursor-pointer group">
                <div className="bg-gradient-to-br from-gray-800 to-gray-700 h-48 flex items-center justify-center">
                  {movie.posterUrl ? (
                    <img src={movie.posterUrl} alt={movie.title} className="h-full w-full object-cover" />
                  ) : (
                    <span className="text-5xl">🎬</span>
                  )}
                </div>
                <div className="p-4">
                  <h3 className="font-semibold text-white group-hover:text-red-400 transition text-sm line-clamp-2">
                    {movie.title}
                  </h3>
                  <p className="text-gray-400 text-xs mt-1">{movie.genre}</p>
                  <div className="flex items-center justify-between mt-2">
                    <span className="text-xs text-gray-500">{movie.language}</span>
                    {movie.rating && (
                      <span className="text-xs text-yellow-400">⭐ {movie.rating}</span>
                    )}
                  </div>
                </div>
              </div>
            </Link>
          ))}
        </div>
      </div>
    </div>
  );
}
