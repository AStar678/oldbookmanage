import axios from 'axios'

const whRequest = axios.create({
  baseURL: '/api',
  timeout: 10000
})

// 入库
export const getPendingInbound = (params) => whRequest.get('/warehouse/pending-inbound', { params })
export const confirmInbound = (requestId, data) => whRequest.post(`/warehouse/inbound/${requestId}`, data)

// 出库
export const getPendingOutbound = (params) => whRequest.get('/warehouse/pending-outbound', { params })
export const confirmOutbound = (orderId) => whRequest.post(`/warehouse/outbound/${orderId}`)
export const getOrderItems = (orderId) => whRequest.get(`/warehouse/order-items/${orderId}`)

// 退换货
export const getPendingReturns = (params) => whRequest.get('/warehouse/pending-returns', { params })
export const handleReturn = (id, data) => whRequest.post(`/warehouse/handle-return/${id}`, data)

// 可用库存
export const getAvailableInventory = (keyword) => whRequest.get('/warehouse/available-inventory', { params: { keyword } })

// 已完成
export const getCompletedInbound = (params) => whRequest.get('/warehouse/completed-inbound', { params })
export const getCompletedOutbound = (params) => whRequest.get('/warehouse/completed-outbound', { params })

// 货架
export const getShelves = () => whRequest.get('/warehouse/shelves')
