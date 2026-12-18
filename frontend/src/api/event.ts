import request from '@/utils/request'

export interface Event {
  id: number
  name: string
  type: string
  genderLimit: string
  maxParticipants: number
  rules: string
  eventTime?: string
  registrationEnd?: string
  location?: string
  createdAt: string
  updatedAt: string
  sportsMeet?: {
    id: number
    name: string
  }
  judge?: {
    id: number
    name: string
  }
}

export interface EventCreateRequest {
  name: string
  type: string
  genderLimit: string
  maxParticipants: number
  rules: string
  eventTime?: string
  registrationEnd?: string
  location?: string
  sportsMeetId: number
  judgeId?: number
}

export interface EventUpdateRequest {
  name: string
  type: string
  genderLimit: string
  maxParticipants: number
  rules: string
  eventTime?: string
  registrationEnd?: string
  location?: string
  sportsMeetId?: number
  judgeId?: number
}

export interface ApiResponse<T> {
  success: boolean
  message: string
  data: T
}

export const getAllEvents = () => {
  return request.get<ApiResponse<Event[]>>('/api/events')
}

export const getEventById = (id: number) => {
  return request.get<ApiResponse<Event>>(`/api/events/${id}`)
}

export const createEvent = (data: EventCreateRequest) => {
  return request.post<ApiResponse<Event>>('/api/events', data)
}

export const updateEvent = (id: number, data: EventUpdateRequest) => {
  return request.put<ApiResponse<Event>>(`/api/events/${id}`, data)
}

export const deleteEvent = (id: number) => {
  return request.delete<ApiResponse<string>>(`/api/events/${id}`)
}

export const getEventsByType = (type: string) => {
  return request.get<ApiResponse<Event[]>>(`/api/admin/events/type/${type}`)
}

export const getEventsByGenderLimit = (genderLimit: string) => {
  return request.get<ApiResponse<Event[]>>(`/api/admin/events/gender/${genderLimit}`)
}

export const getEventsBySportsMeetId = (sportsMeetId: number) => {
  return request.get<ApiResponse<Event[]>>(`/api/admin/events/sports-meet/${sportsMeetId}`)
}

export default {
  getAllEvents,
  getEventById,
  createEvent,
  updateEvent,
  deleteEvent,
  getEventsByType,
  getEventsByGenderLimit,
  getEventsBySportsMeetId
}