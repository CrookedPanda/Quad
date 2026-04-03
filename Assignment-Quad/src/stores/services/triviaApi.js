import axios from 'axios';

const triviaApi = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL
});

export default triviaApi;