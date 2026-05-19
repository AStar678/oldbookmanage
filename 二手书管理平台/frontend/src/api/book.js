import request from './request'

export const getBookList = (params) => request.get('/book/page', { params })
export const addBook = (data) => request.post('/book', data)
export const updateBook = (id, data) => request.put(`/book/${id}`, data)
export const deleteBook = (id) => request.delete(`/book/${id}`)
export const getBook = (id) => request.get(`/book/${id}`)
export const getBookByIsbn = (isbn) => request.get(`/book/isbn/${isbn}`)
