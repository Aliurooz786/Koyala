import axios, { AxiosError, type AxiosInstance } from 'axios'
import { ApiError, type ApiErrorBody, type ApiResponse } from '@/lib/api/types'

const baseURL = import.meta.env.VITE_API_BASE_URL ?? ''

export const apiClient: AxiosInstance = axios.create({
  baseURL,
  headers: {
    'Content-Type': 'application/json',
  },
  timeout: 30_000,
})

apiClient.interceptors.response.use(
  (response) => {
    const payload = response.data as ApiResponse<unknown> | unknown
    if (
      payload &&
      typeof payload === 'object' &&
      'success' in payload &&
      (payload as ApiResponse<unknown>).success === true &&
      'data' in payload
    ) {
      return {
        ...response,
        data: (payload as ApiResponse<unknown>).data,
      }
    }
    return response
  },
  (error: AxiosError<ApiErrorBody>) => {
    const body = error.response?.data
    if (body?.error) {
      return Promise.reject(
        new ApiError(
          body.error.code ?? 'INTERNAL_ERROR',
          body.error.message ?? 'Request failed',
          body.error.details ?? [],
          error.response?.status,
        ),
      )
    }
    if (error.code === 'ERR_NETWORK') {
      return Promise.reject(
        new ApiError('NETWORK_ERROR', 'Unable to reach the Koyala API. Is the backend running?'),
      )
    }
    return Promise.reject(
      new ApiError('INTERNAL_ERROR', error.message || 'Unexpected error'),
    )
  },
)

export function getErrorMessage(error: unknown, fallback = 'Something went wrong'): string {
  if (error instanceof ApiError) return error.message
  if (error instanceof Error) return error.message
  return fallback
}

export function getFieldErrors(error: unknown): Record<string, string> {
  if (!(error instanceof ApiError) || !error.details?.length) return {}
  const map: Record<string, string> = {}
  for (const detail of error.details) {
    if (detail.field) {
      map[detail.field] = detail.message
    }
  }
  return map
}
