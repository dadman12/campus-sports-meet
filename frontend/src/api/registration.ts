import request from '@/utils/request'

export interface Registration {
  id: number
  athleteName: string
  sportsMeetName: string
  eventName: string
  registrationTime: string
  status: 'PENDING' | 'APPROVED' | 'REJECTED'
  phone?: string
  remarks?: string
  athlete?: {
    id: number
    name: string
    student: string
  }
  sportsMeet?: {
    id: number
    name: string
  }
  event?: {
    id: number
    name: string
    type: string
  }
}

export interface RegistrationListRequest {
  page?: number
  size?: number
  sportsMeetId?: number | null
  eventId?: number | null
  status?: string | null
}

export interface ApiResponse<T> {
  success: boolean
  message: string
  data: T
}

export interface PageResponse<T> {
  content: T[]
  totalElements: number
  totalPages: number
  size: number
  number: number
}

export const registrationApi = {
  // 获取报名列表
  getRegistrations: (params: RegistrationListRequest) => {
    return request.get<ApiResponse<PageResponse<Registration>>>('/api/admin/registrations', { params })
  },

  // 通过报名申请
  approveRegistration: (id: number) => {
    return request.put<ApiResponse<string>>(`/api/admin/registrations/${id}/approve`)
  },

  // 拒绝报名申请
  rejectRegistration: (id: number) => {
    return request.put<ApiResponse<string>>(`/api/admin/registrations/${id}/reject`)
  },

  // 获取报名详情
  getRegistrationById: (id: number) => {
    return request.get<ApiResponse<Registration>>(`/api/admin/registrations/${id}`)
  },

  // 删除报名记录
  deleteRegistration: (id: number) => {
    return request.delete<ApiResponse<string>>(`/api/admin/registrations/${id}`)
  },

  // 批量审核报名
  batchApproveRegistrations: (ids: number[]) => {
    return request.put<ApiResponse<string>>('/api/admin/registrations/batch-approve', { ids })
  },

  // 批量拒绝报名
  batchRejectRegistrations: (ids: number[]) => {
    return request.put<ApiResponse<string>>('/api/admin/registrations/batch-reject', { ids })
  }
}

export default registrationApi