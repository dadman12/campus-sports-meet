import request from '@/utils/request'

export interface SportsMeet {
  id?: number
  name: string
  description?: string
  startTime: string
  endTime: string
  status: 'preparing' | 'registering' | 'ongoing' | 'finished'
  createdAt?: string
  updatedAt?: string
}

export interface PageResponse<T> {
  content: T[]
  totalElements: number
  totalPages: number
  size: number
  number: number
  first: boolean
  last: boolean
}

export interface SportsMeetCreateRequest {
  name: string
  description?: string
  startTime: string
  endTime: string
  status: 'preparing' | 'registering' | 'ongoing' | 'finished'
}

export interface SportsMeetUpdateRequest {
  name?: string
  description?: string
  startTime?: string
  endTime?: string
  status?: 'preparing' | 'registering' | 'ongoing' | 'finished'
}

// 获取所有运动会
export const getAllSportsMeets = (page: number = 0, size: number = 100) => {
  return request.get<any, {code: number, message: string, data: PageResponse<SportsMeet>}>('/api/admin/sports-meets', {
    params: { page, size }
  })
}

// 获取所有运动会（不分页，用于下拉选择）
export const getAllSportsMeetsForSelect = () => {
  return request.get<any, {code: number, message: string, data: PageResponse<SportsMeet>}>('/api/admin/sports-meets', {
    params: { page: 0, size: 1000 }
  }).then(response => {
    // 转换分页响应为数组响应
    return {
      code: response.code,
      message: response.message,
      data: response.data.content
    }
  })
}

// 根据ID获取运动会
export const getSportsMeetById = (id: number) => {
  return request.get<any, {code: number, message: string, data: SportsMeet}>(`/api/admin/sports-meets/${id}`)
}

// 创建运动会
export const createSportsMeet = (data: SportsMeetCreateRequest) => {
  return request.post<any, {code: number, message: string, data: SportsMeet}>('/api/admin/sports-meets', data)
}

// 更新运动会
export const updateSportsMeet = (id: number, data: SportsMeetUpdateRequest) => {
  return request.put<any, {code: number, message: string, data: SportsMeet}>(`/api/admin/sports-meets/${id}`, data)
}

// 删除运动会
export const deleteSportsMeet = (id: number) => {
  return request.delete<any, {code: number, message: string, data: string}>(`/api/admin/sports-meets/${id}`)
}

// 根据状态获取运动会
export const getSportsMeetsByStatus = (status: string) => {
  return request.get<any, {code: number, message: string, data: SportsMeet[]}>(`/api/admin/sports-meets/status/${status}`)
}

// 获取即将开始的运动会
export const getUpcomingSportsMeets = () => {
  return request.get<any, {code: number, message: string, data: SportsMeet[]}>('/api/admin/sports-meets/upcoming')
}

// 获取活跃的运动会
export const getActiveSportsMeets = () => {
  return request.get<any, {code: number, message: string, data: SportsMeet[]}>('/api/admin/sports-meets/active')
}

export default {
  getAllSportsMeets,
  getAllSportsMeetsForSelect,
  getSportsMeetById,
  createSportsMeet,
  updateSportsMeet,
  deleteSportsMeet,
  getSportsMeetsByStatus,
  getUpcomingSportsMeets,
  getActiveSportsMeets
}