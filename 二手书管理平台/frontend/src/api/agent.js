import request from './request'

export const getAgentList = (params) => request.get('/agent/page', { params })
export const getAllAgents = () => request.get('/agent/list')
export const addAgent = (data) => request.post('/agent', data)
export const updateAgent = (id, data) => request.put(`/agent/${id}`, data)
export const deleteAgent = (id) => request.delete(`/agent/${id}`)
export const getAgent = (id) => request.get(`/agent/${id}`)
