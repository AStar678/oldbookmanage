import request from './request'

export const getRecycleList = (params) => request.get('/recycle/page', { params })
export const reviewRecycle = (id, data) => request.put(`/recycle/${id}/review`, data)
export const markPaid = (id) => request.put(`/recycle/${id}/pay`)
export const approveWarehouse = (id) => request.put(`/recycle/${id}/approve-warehouse`)
