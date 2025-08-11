'use client'

import { useState } from 'react'
import SVGClose from '@/assets/images/close2.svg'
import Image from 'next/image'
import { IWithdrawal } from '@/lib/redux/api/withdrawalsApi'

interface RejectModalProps {
  open: boolean
  onClose: () => void
  withdrawal: IWithdrawal | null
  onReject: (id: string, reason: string) => void
  rejectMode: boolean
}

const RejectModal = ({ 
  open, 
  onClose, 
  withdrawal, 
  onReject,
  rejectMode
}: RejectModalProps) => {
  const [reason, setReason] = useState('')
  const [error, setError] = useState<string | null>(null)
  const [isSubmitting, setIsSubmitting] = useState(false)

  if (!open) return null
  
  const handleSubmit = async () => {
    if (!withdrawal) return
    
    if (!reason.trim() && rejectMode) {
      setError('Пожалуйста, укажите причину отклонения')
      return
    }
    
    try {
      setIsSubmitting(true)
      setError(null)
      await onReject(withdrawal.id, reason)
      onClose()
    } catch (err) {
      console.error('Ошибка при отклонении выплаты:', err)
      setError('Не удалось выполнить операцию. Пожалуйста, попробуйте позже.')
    } finally {
      setIsSubmitting(false)
    }
  }

  return (
    <div 
      className="fixed inset-0 flex justify-center items-center z-50 bg-black bg-opacity-50"
    >
      <div 
        className="rounded-[20px] p-6 w-full max-w-md relative bg-white shadow-lg"
      >
        <Image
          src={SVGClose}
          alt="Close"
          className="absolute top-3 right-3 cursor-pointer"
          onClick={onClose}
          width={24}
          height={24}
        />
        
        <h2 className="text-xl font-bold mb-4">
          {rejectMode ? 'Отклонить выплату' : 'Детали выплаты'}
        </h2>
        
        {error && (
          <div className="mb-4 p-2 bg-red-100 text-red-600 rounded">
            {error}
          </div>
        )}
        
        {withdrawal ? (
          <>
            <div className="mb-4">
              <p><strong>ID:</strong> {withdrawal.id.slice(0, 3)}...{withdrawal.id.slice(-3)}</p>
              <p><strong>Мастер:</strong> {withdrawal.masterName}</p>
              <p><strong>Сумма:</strong> {withdrawal.amount} ₽</p>
              <p><strong>Карта:</strong> {withdrawal.cardMask}</p>
              <p><strong>Дата создания:</strong> {new Date(withdrawal.createdAt).toLocaleString()}</p>
              {withdrawal.processedAt && (
                <p><strong>Дата обработки:</strong> {new Date(withdrawal.processedAt).toLocaleString()}</p>
              )}
              <p><strong>Статус:</strong> {withdrawal.status}</p>
            </div>
            
            {rejectMode && (
              <>
                <div className="mb-4">
                  <label className="block text-gray-700 mb-2">
                    Укажите причину отклонения:
                  </label>
                  <textarea
                    className="w-full h-24 p-2 border border-gray-300 rounded focus:ring-2 focus:ring-blue-500 focus:border-blue-500"
                    value={reason}
                    onChange={(e) => setReason(e.target.value)}
                    placeholder="Причина отклонения..."
                    disabled={isSubmitting}
                  />
                </div>
                
                <div className="flex justify-end gap-3">
                  <button
                    className="px-4 py-2 bg-gray-300 rounded hover:bg-gray-400 disabled:opacity-50"
                    onClick={onClose}
                    disabled={isSubmitting}
                  >
                    Отмена
                  </button>
                  <button
                    className="px-4 py-2 bg-red-500 text-white rounded hover:bg-red-600 disabled:bg-red-300 disabled:cursor-not-allowed"
                    onClick={handleSubmit}
                    disabled={isSubmitting || !reason.trim()}
                  >
                    {isSubmitting ? 'Обработка...' : 'Подтвердить отклонение'}
                  </button>
                </div>
              </>
            )}
          </>
        ) : (
          <div className="text-center py-4">
            <p className="text-red-500">Информация о выплате недоступна</p>
          </div>
        )}
        
        {!rejectMode && (
          <div className="flex justify-end">
            <button
              className="px-4 py-2 bg-gray-300 rounded hover:bg-gray-400"
              onClick={onClose}
            >
              Закрыть
            </button>
          </div>
        )}
      </div>
    </div>
  )
}

export default RejectModal