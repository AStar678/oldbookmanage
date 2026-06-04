import request from './request'

// 学院
export const getColleges = () => request.get('/course/colleges')
export const addCollege = (data) => request.post('/course/college', data)
export const deleteCollege = (id) => request.delete(`/course/college/${id}`)

// 专业
export const getMajors = (collegeId) => request.get('/course/majors', { params: { collegeId } })
export const addMajor = (data) => request.post('/course/major', data)
export const deleteMajor = (id) => request.delete(`/course/major/${id}`)

// 课程
export const getCourses = (majorId) => request.get('/course/courses', { params: { majorId } })
export const addCourse = (data) => request.post('/course/course', data)
export const deleteCourse = (id) => request.delete(`/course/course/${id}`)

// 课程教材关联
export const getCourseBooks = (courseId) => request.get('/course/course-books', { params: { courseId } })
export const getBooksByCourse = (courseId) => request.get(`/course/course/${courseId}/books`)
export const addCourseBook = (data) => request.post('/course/course-book', data)
export const deleteCourseBook = (id) => request.delete(`/course/course-book/${id}`)
