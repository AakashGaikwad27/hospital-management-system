import axios from 'axios'

export function getApiError(error: unknown): string {
  if (axios.isAxiosError<{ message?: string }>(error)) {
    const status = error.response?.status

    if (status === 401) {
      return 'Your session has expired. Please sign in again.'
    }

    if (status === 403) {
      return 'You do not have permission to perform this action.'
    }

    if (!error.response) {
      return 'Unable to connect to the hospital server.'
    }

    if (status && status >= 500) {
      return 'A server error occurred. Please try again.'
    }

    return error.response.data?.message ||
      'Unable to complete the request.'
  }

  return 'An unexpected error occurred.'
}