import request from '@/utils/request'

export interface EventType {
  id?: number
  name: string
  description?: string
  sortOrder?: number
  status?: boolean
  createdAt?: string
  updatedAt?: string
}

// 获取所有赛事类型
export const getAllEventTypes = () => {
  return request.get<any, {code: number, message: string, data: EventType[]}>('/api/admin/event-types')
}

// 获取所有启用的赛事类型（用于下拉选择）
export const getActiveEventTypes = () => {
  return request.get<any, {code: number, message: string, data: EventType[]}>('/api/admin/event-types/active')
}

// 根据ID获取赛事类型
export const getEventTypeById = (id: number) => {
  return request.get<any, {code: number, message: string, data: EventType}>(`/api/admin/event-types/${id}`)
}

// 创建赛事类型
export const createEventType = (data: Omit<EventType, 'id' | 'createdAt' | 'updatedAt'>) => {
  return request.post<any, {code: number, message: string, data: EventType}>('/api/admin/event-types', data)
}

// 更新赛事类型
export const updateEventType = (id: number, data: Partial<EventType>) => {
  return request.put<any, {code: number, message: string, data: EventType}>(`/api/admin/event-types/${id}`, data)
}

// 删除赛事类型
export const deleteEventType = (id: number) => {
  return request.delete<any, {code: number, message: string, data: string}>(`/api/admin/event-types/${id}`)
}

// 初始化默认赛事类型数据
export const initializeDefaultEventTypes = () => {
  return request.post<any, {code: number, message: string, data: string}>('/api/admin/event-types/initialize')
}

// 搜索赛事类型
export const searchEventTypes = (name?: string) => {
  const params = name ? `?name=${encodeURIComponent(name)}` : ''
  return request.get<any, {code: number, message: string, data: EventType[]}>(`/api/admin/event-types/search${params}`)
}

// 生成赛事类型测试数据
export const generateEventTypeTestData = () => {
  return request.post<any, {code: number, message: string, data: string}>('/api/admin/event-types/generate-test-data')
}

export default {
  getAllEventTypes,
  getActiveEventTypes,
  getEventTypeById,
  createEventType,
  updateEventType,
  deleteEventType,
  initializeDefaultEventTypes,
  searchEventTypes,
  generateEventTypeTestData
}