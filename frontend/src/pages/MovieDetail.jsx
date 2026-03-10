import React, { useEffect, useState } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { useDispatch } from 'react-redux';
import { setSelectedShow } from '../store/bookingSlice';
import { movieApi } from '../api/movieApi';

export default function MovieDetail() {
  const { id } = useParams();
  const [movie, setMovie] = useState(null);
  const [shows, setShows] = useState([]);
  const dispatch = useDispatch();
  const navigate = useNavigate();

  useEffect(() => {
    movieApi.getMovie(id).then(res => setMovie(res.data));
    movieApi.getShowsForMovie(id).then(res => setShows(res.data));
  }, [id]);

  const handleSelectShow = (show) => {
    dispatch(setSelectedShow(show));
    navigate(`/shows/${show.id}`);
  };

  if (!movie) return (
    <div className="min-h-screen flex items-center justify-center">
      <div className="text-gray-400 animate-pulse">Loading...</div>
    </div>
  );

  return (
    <div className="min-h-screen bg-gray-950 px-6 py-10">
      <div className="max-w-4xl mx-auto">
        <div className="bg-gray-900 border border-gray-800 rounded-2xl overflow-hidden">
          <div className="bg-gradient-to-r from-red-900/40 to-gray-900 p-8">
            <div className="flex gap-6">
              <div className="bg-gray-800 rounded-xl w-32 h-44 flex items-center justify-center flex-shrink-0">
                <span className="text-4xl">🎬</span>
              </div>
              <div>
                <h1 className="text-4xl font-bold text-white">{movie.title}</h1>
                <div className="flex flex-wrap gap-3 mt-3">
                  {movie.genre && <span className="bg-gray-800 text-gray-300 px-3 py-1 rounded-full text-sm">{movie.genre}</span>}
                  {movie.language && <span className="bg-gray-800 text-gray-300 px-3 py-1 rounded-full text-sm">{movie.language}</span>}
                  {movie.duration && <span className="bg-gray-800 text-gray-300 px-3 py-1 rounded-full text-sm">{movie.duration} min</span>}
                  {movie.rating && <span className="bg-yellow-900/50 text-yellow-400 px-3 py-1 rounded-full text-sm">⭐ {movie.rating}</span>}
                </div>
                <p className="text-gray-400 mt-4 leading-relaxed">{movie.description}</p>
              </div>
            </div>
          </div>

          <div className="p-8">
            <h2 className="text-xl font-bold text-white mb-4">Available Shows</h2>
            {shows.length === 0 ? (
              <p className="text-gray-400">No shows scheduled yet.</p>
            ) : (
              <div className="grid gap-3">
                {shows.map(show => (
                  <div key={show.id}
                    onClick={() => handleSelectShow(show)}
                    className="bg-gray-800 hover:bg-gray-700 border border-gray-700 hover:border-red-500 rounded-xl p-4 cursor-pointer flex items-center justify-between transition">
                    <div>
                      <div className="text-white font-medium">
                        {new Date(show.startTime).toLocaleString()}
                      </div>
                      <div className="text-gray-400 text-sm mt-1">
                        {show.screen?.theatre?.name} — Screen {show.screen?.name}
                      </div>
                    </div>
                    <div className="text-right">
                      <div className="text-red-400 font-semibold">₹{show.price}</div>
                      <button className="mt-2 bg-red-600 hover:bg-red-700 text-white text-sm px-4 py-1.5 rounded-lg transition">
                        Book
                      </button>
                    </div>
                  </div>
                ))}
              </div>
            )}
          </div>
        </div>
      </div>
    </div>
  );
}
