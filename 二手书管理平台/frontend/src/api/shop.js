import axios from 'axios'

const shopRequest = axios.create({
  baseURL: '/api',
  timeout: 10000
})

export const getShopBooks = (params) => shopRequest.get('/shop/books', { params })
export const getShopBook = (id) => shopRequest.get(`/shop/book/${id}`)
export const createShopOrder = (data) => shopRequest.post('/shop/order', data)
export const queryShopOrders = (phone) => shopRequest.get('/shop/orders', { params: { phone } })
