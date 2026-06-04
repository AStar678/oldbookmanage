import request from './request'

export const createOrder = (data) => request.post('/order', data)
export const getOrderList = (params) => request.get('/order/page', { params })
export const getOrder = (id) => request.get(`/order/${id}`)
export const getOrderByNo = (orderNo) => request.get(`/order/no/${orderNo}`)
export const approveWarehouse = (id) => request.put(`/order/${id}/approve-warehouse`)
export const shipOrder = (id) => request.put(`/order/${id}/ship`)
export const completeOrder = (id) => request.put(`/order/${id}/complete`)
export const cancelOrder = (id) => request.put(`/order/${id}/cancel`)
