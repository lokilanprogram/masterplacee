// lib/redux/api/withdrawalsApi.ts
import { createApi, fetchBaseQuery } from '@reduxjs/toolkit/query/react'

export interface IWithdrawal {
  id: string
  amount: number
  status: 'PENDING' | 'PROCESSING' | 'SUCCEEDED' | 'CANCELED' | 'FAILED'
  masterName: string
  cardMask: string
  createdAt: string
  processedAt?: string
}

// Вспомогательная функция для получения токена из localStorage
// Она должна соответствовать ключу, используемому в Zustand persist
const getAccessTokenFromStorage = (): string | null => {
  // Zustand persist использует ключ 'accessToken' для хранения состояния
  // Структура в localStorage будет примерно такой:
  // key: 'accessToken', value: '{ "state": { "accessToken": "your_actual_token_here" }, "version": 0 }'
  try {
    const item = localStorage.getItem('accessToken');
    if (item) {
      const parsed = JSON.parse(item);
      return parsed.state?.accessToken || null; // Извлекаем токен из состояния
    }
  } catch (e) {
    console.error("Ошибка при извлечении accessToken из localStorage", e);
  }
  return null;
};

export const withdrawalsApi = createApi({
  reducerPath: 'withdrawalsApi',
  baseQuery: fetchBaseQuery({
    baseUrl: `${process.env.NEXT_PUBLIC_API_URL}/`, // Убедитесь, что переменная окружения задана
    prepareHeaders: (headers) => { // Убираем getState из параметров
      // const token = (getState() as any).auth.token // Старая строка
      const token = getAccessTokenFromStorage(); // Новая строка
      if (token) {
        headers.set('Authorization', `Bearer ${token}`)
      }
      return headers
    }
  }),
  tagTypes: ['Withdrawals'],
  endpoints: (builder) => ({
    getPendingWithdrawals: builder.query<IWithdrawal[], void>({
      query: () => 'admin/withdrawals/pending',
      providesTags: ['Withdrawals']
    }),
    getWithdrawalHistory: builder.query<IWithdrawal[], void>({
      query: () => 'admin/withdrawals/history',
      providesTags: ['Withdrawals']
    }),
    approveWithdrawal: builder.mutation<void, { id: string }>({
      query: ({ id }) => ({
        url: `admin/withdrawals/${id}/approve`,
        method: 'PATCH'
      }),
      invalidatesTags: ['Withdrawals']
    }),
    // *** ИСПРАВЛЕНО: reason передается как параметр запроса (query param) ***
    rejectWithdrawal: builder.mutation<void, { id: string; reason: string }>({
      query: ({ id, reason }) => ({
        url: `admin/withdrawals/${id}/reject`,
        method: 'PATCH',
        // Отправляем reason как параметр запроса, как ожидает бэкенд (см. @RequestParam String reason)
        params: { reason }
        // body: { reason } // Убираем из тела, если бэкенд использует @RequestParam
      }),
      invalidatesTags: ['Withdrawals']
    })
  })
})

export const {
  useGetPendingWithdrawalsQuery,
  useGetWithdrawalHistoryQuery,
  useApproveWithdrawalMutation,
  useRejectWithdrawalMutation
} = withdrawalsApi