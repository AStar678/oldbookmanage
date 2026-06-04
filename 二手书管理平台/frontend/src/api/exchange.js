import request from './request'

export const exchange = (data) => request.post('/exchange', data)
export const getExchangeList = (params) => request.get('/exchange/page', { params })
export const approveExchange = (id) => request.put(`/exchange/${id}/approve`)
