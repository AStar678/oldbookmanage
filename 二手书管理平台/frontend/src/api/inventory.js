import request from './request'

export const inbound = (data) => request.post('/inventory/inbound', data)
export const getInventoryList = (params) => request.get('/inventory/page', { params })
export const getInventory = (id) => request.get(`/inventory/${id}`)
export const getInventoryByCode = (code) => request.get(`/inventory/code/${code}`)
export const updateStatus = (id, status) => request.put(`/inventory/${id}/status`, null, { params: { status } })
export const updatePrice = (id, salePrice) => request.put(`/inventory/${id}/price`, null, { params: { salePrice } })
export const getAvailableInventory = (bookInfoId) => request.get('/inventory/available', { params: { bookInfoId } })
