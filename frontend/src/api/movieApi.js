import axiosInstance from './axiosInstance';

export const movieApi = {
  getMovies: (page = 0, size = 10) =>
    axiosInstance.get(`/api/movies?page=${page}&size=${size}`),
  getMovie: (id) => axiosInstance.get(`/api/movies/${id}`),
  getShowsForMovie: (id) => axiosInstance.get(`/api/movies/${id}/shows`),
  getSeatsForShow: (showId) => axiosInstance.get(`/api/shows/${showId}/seats`),
};
