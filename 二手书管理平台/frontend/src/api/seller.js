import axios from 'axios'

const sellerRequest = axios.create({
  baseURL: '/api',
  timeout: 10000
})

export const submitRequest = (data) => sellerRequest.post('/seller/request', data)
export const getMyRequests = (params) => sellerRequest.get('/seller/requests', { params })
export const confirmRequest = (id) => sellerRequest.put(`/seller/request/${id}/confirm`)
