import axios from 'axios';

export const MAIN_BASE_URL=axios.create({baseURL:"https://cashcampus.onrender.com"});
export const USER_BASE_URL=axios.create({baseURL:"https://cashcampus.onrender.com/user"})
