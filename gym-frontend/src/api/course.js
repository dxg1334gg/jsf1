import request from '@/utils/request'

export function getCoursePage(params) {
  return request.get('/course/page', { params })
}

export function getAllCourses() {
  return request.get('/course/all')
}

export function getCourseById(id) {
  return request.get(`/course/${id}`)
}

export function addCourse(data) {
  return request.post('/course', data)
}

export function updateCourse(data) {
  return request.put('/course', data)
}

export function deleteCourse(id) {
  return request.delete(`/course/${id}`)
}
