import axios from 'axios'

const shopRequest = axios.create({
  baseURL: '/api',
  timeout: 10000
})

export const getShopBooks = (params) => shopRequest.get('/shop/books', { params })
export const getShopBook = (id) => shopRequest.get(`/shop/book/${id}`)
export const createShopOrder = (data) => shopRequest.post('/shop/order', data)
export const queryShopOrders = (phone) => shopRequest.get('/shop/orders', { params: { phone } })

// 课程搜索（无需认证）
export const getColleges = () => shopRequest.get('/course/colleges')
export const getMajors = (collegeId) => shopRequest.get('/course/majors', { params: { collegeId } })
export const getCourses = (majorId) => shopRequest.get('/course/courses', { params: { majorId } })
export const getBooksByCourse = (courseId) => shopRequest.get(`/course/course/${courseId}/books`)

// 退换货（无需认证）
export const submitReturn = (data) => shopRequest.post('/shop/return', data)
export const queryReturns = (phone) => shopRequest.get('/shop/returns', { params: { phone } })
