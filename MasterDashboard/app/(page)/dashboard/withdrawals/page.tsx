'use client'

import { useAccessToken } from '@/lib/store/store'
import { useState } from 'react'
import NavBar from '@/components/NavBar/NavBar'
import Table, { IList } from '@/components/Table/Table'
import {
  useApproveWithdrawalMutation,
  useGetPendingWithdrawalsQuery,
  useGetWithdrawalHistoryQuery,
  useRejectWithdrawalMutation,
  IWithdrawal
} from '@/lib/redux/api/withdrawalsApi'
// import SVGArrow from '@/assets/images/arrow_black.svg' // Убедитесь, что импорты корректны
// import Image from 'next/image' // Убедитесь, что импорты корректны
import RejectModal from './components/RejectModal'

const WithdrawalsPage = () => {
  const { accessToken } = useAccessToken()

  // Используем skip для пропуска запросов если токен отсутствует
  const { data: pendingWithdrawals, isLoading: pendingLoading, isError: isPendingError } = useGetPendingWithdrawalsQuery(undefined, {
    skip: !accessToken
  });

  const { data: historyWithdrawals, isLoading: historyLoading, isError: isHistoryError } = useGetWithdrawalHistoryQuery(undefined, {
    skip: !accessToken
  });

  const [approveWithdrawal] = useApproveWithdrawalMutation()
  const [rejectWithdrawal] = useRejectWithdrawalMutation()

  const [activeTab, setActiveTab] = useState<'pending' | 'history'>('pending')
  const [modal, setModal] = useState<boolean>(false)
  const [selectedWithdrawal, setSelectedWithdrawal] = useState<IWithdrawal | null>(null)
  const [rejectMode, setRejectMode] = useState<boolean>(true)

  // Функция для преобразования статуса
  const getStatusText = (status: string): string => {
    switch (status) {
      case 'PENDING': return 'Ожидает';
      case 'PROCESSING': return 'В обработке';
      case 'SUCCEEDED': return 'Успешно';
      case 'CANCELED': return 'Отменено';
      case 'FAILED': return 'Ошибка';
      default: return status || 'Неизвестно'; // На случай, если status undefined/null
    }
  }

  // Преобразование данных для таблицы ожидающих выплат
  const pendingTableData: IList = {
    header: [
      { name: 'ID' },
      { name: 'Мастер' },
      { name: 'Сумма' },
      { name: 'Карта' },
      { name: 'Дата' },
      { name: 'Статус' },
      { name: 'Действия' },
    ],
    list: pendingWithdrawals?.map(w => [
      w.id ? w.id.slice(0, 3) + '...' + w.id.slice(-3) : 'N/A',
      w.masterName || 'Неизвестный мастер',
      `${w.amount !== undefined ? w.amount.toFixed(2) : '0.00'} ₽`,
      w.cardMask || 'Неизвестная карта',
      w.createdAt ? new Date(w.createdAt).toLocaleDateString() : 'N/A',
      getStatusText(w.status), // Преобразуем статус
      w.id, // ID для действий
    ]) || [],
  }

  // Преобразование данных для таблицы истории выплат
  const historyTableData: IList = {
    header: [
      { name: 'ID' },
      { name: 'Мастер' },
      { name: 'Сумма' },
      { name: 'Карта' },
      { name: 'Дата создания' },
      { name: 'Дата обработки' },
      { name: 'Статус' },
    ],
    list: historyWithdrawals?.map(w => [
      w.id ? w.id.slice(0, 3) + '...' + w.id.slice(-3) : 'N/A',
      w.masterName || 'Неизвестный мастер',
      `${w.amount !== undefined ? w.amount.toFixed(2) : '0.00'} ₽`,
      w.cardMask || 'Неизвестная карта',
      w.createdAt ? new Date(w.createdAt).toLocaleDateString() : 'N/A',
      w.processedAt ? new Date(w.processedAt).toLocaleDateString() : 'Не обработано',
      getStatusText(w.status), // Преобразуем статус
      // w.id, // НЕ передаем ID в последнюю ячейку для истории, чтобы Table НЕ добавлял иконку действия
    ]) || [],
  }

  const handleClick = (id: string) => {
    // Ищем сначала в pendingWithdrawals
    let withdrawal = pendingWithdrawals?.find(w => w.id === id);
    const isFromPending = !!withdrawal;
    // Если не нашли, ищем в historyWithdrawals
    if (!withdrawal) {
      withdrawal = historyWithdrawals?.find(w => w.id === id);
    }

    if (withdrawal) {
      setSelectedWithdrawal(withdrawal);
      setModal(true);
      // Устанавливаем режим отклонения только если статус PENDING и запись из pendingWithdrawals
      setRejectMode(withdrawal.status === 'PENDING' && isFromPending);
    }
  };

  const handleApprove = async (id: string) => {
    if (!id) return;
    try {
      await approveWithdrawal({ id }).unwrap();
      console.log('Выплата подтверждена');
      // Оповещение об успехе можно добавить здесь (например, через toast)
    } catch (error: any) {
      console.error('Ошибка подтверждения выплаты:', error);
      // Оповещение об ошибке можно добавить здесь
      let message = 'Ошибка подтверждения выплаты. Попробуйте позже.';
      if (error.status === 500) {
          message = 'Ошибка сервера при подтверждении выплаты. Проверьте логи.';
      } else if (error.status) {
          message = `Ошибка ${error.status}: ${error.data?.message || 'Неизвестная ошибка'}`;
      }
      alert(message);
    }
  };

  const handleReject = async (id: string, reason: string) => {
    if (!id || !reason?.trim()) {
        console.error('ID или причина отклонения отсутствуют');
        // Оповещение об ошибке валидации можно добавить здесь
        alert('Пожалуйста, укажите причину отклонения.');
        return;
    }
    try {
      await rejectWithdrawal({ id, reason }).unwrap();
      setModal(false);
      console.log('Выплата отклонена');
      // Оповещение об успехе можно добавить здесь
    } catch (error: any) {
      console.error('Ошибка отклонения выплаты:', error);
      // Оповещение об ошибке можно добавить здесь
      let message = 'Ошибка отклонения выплаты. Попробуйте позже.';
      if (error.status === 400) {
          message = 'Ошибка в данных для отклонения.';
      } else if (error.status === 500) {
          message = 'Ошибка сервера при отклонении выплаты.';
      } else if (error.status) {
          message = `Ошибка ${error.status}: ${error.data?.message || 'Неизвестная ошибка'}`;
      }
      alert(message);
    }
  };

  if (pendingLoading || historyLoading) {
    return <div className="p-4">Загрузка...</div>;
  }

  if (isPendingError || isHistoryError) {
    return <div className="p-4 text-red-500">Ошибка загрузки данных. Пожалуйста, попробуйте позже.</div>;
  }

  return (
    <>
      <NavBar active='withdrawals' />

      <div className="flex gap-4 mb-4 px-4 md:px-30 pt-5"> {/* Добавлены px-4 для мобильных */}
        <button
          className={`px-4 py-2 rounded text-white transition-colors ${
            activeTab === 'pending'
              ? 'bg-[#9E9E9E]'
              : 'bg-gray-300 hover:bg-gray-400'
          }`}
          onClick={() => setActiveTab('pending')}
        >
          Ожидающие выплаты
        </button>
        <button
          className={`px-4 py-2 rounded text-white transition-colors ${
            activeTab === 'history'
              ? 'bg-[#9E9E9E]'
              : 'bg-gray-300 hover:bg-gray-400'
          }`}
          onClick={() => setActiveTab('history')}
        >
          История выплат
        </button>
      </div>

      <div className="px-4 md:px-30"> {/* Добавлены отступы для содержимого */}
        {activeTab === 'pending' && (
          <div>
            {pendingWithdrawals && pendingWithdrawals.length > 0 ? (
              <Table
                list={pendingTableData}
                // onClick={handleClick} // Не передаем onClick, чтобы Table НЕ добавлял свою иконку
                // Вместо этого используем actions для полного контроля
                actions={(id) => (
                  <div className="flex gap-2 flex-wrap items-center justify-center"> {/* flex-wrap для маленьких экранов */}
                    {/* Иконка "Подтвердить" (галочка) */}
                    <button
                      className="p-2 bg-green-500 text-white rounded-full hover:bg-green-600 transition-colors focus:outline-none focus:ring-2 focus:ring-green-300"
                      onClick={(e) => {
                        e.stopPropagation(); // Предотвращаем всплытие клика по строке
                        handleApprove(id);
                      }}
                      title="Подтвердить"
                      aria-label="Подтвердить выплату"
                    >
                      {/* Heroicons name: outline/check */}
                      <svg xmlns="http://www.w3.org/2000/svg" className="h-4 w-4" viewBox="0 0 20 20" fill="currentColor">
                        <path fillRule="evenodd" d="M16.707 5.293a1 1 0 010 1.414l-8 8a1 1 0 01-1.414 0l-4-4a1 1 0 011.414-1.414L8 12.586l7.293-7.293a1 1 0 011.414 0z" clipRule="evenodd" />
                      </svg>
                    </button>
                    {/* Иконка "Отклонить" (крестик) */}
                    <button
                      className="p-2 bg-red-500 text-white rounded-full hover:bg-red-600 transition-colors focus:outline-none focus:ring-2 focus:ring-red-300"
                      onClick={(e) => {
                        e.stopPropagation(); // Предотвращаем всплытие клика по строке
                        // --- ИСПРАВЛЕННЫЙ ФРАГМЕНТ С ТИПИЗАЦИЕЙ ---
                        const withdrawal = pendingWithdrawals?.find(w => w.id === id);
                        if (withdrawal) { // Проверяем, что withdrawal не undefined
                          setSelectedWithdrawal(withdrawal); // Теперь тип совместим
                          setRejectMode(true);
                          setModal(true);
                        } else {
                            console.error('Withdrawal not found for ID:', id);
                        }
                        // --- КОНЕЦ ИСПРАВЛЕННОГО ФРАГМЕНТА ---
                      }}
                      title="Отклонить"
                      aria-label="Отклонить выплату"
                    >
                      {/* Heroicons name: outline/x */}
                      <svg xmlns="http://www.w3.org/2000/svg" className="h-4 w-4" viewBox="0 0 20 20" fill="currentColor">
                        <path fillRule="evenodd" d="M4.293 4.293a1 1 0 011.414 0L10 8.586l4.293-4.293a1 1 0 111.414 1.414L11.414 10l4.293 4.293a1 1 0 01-1.414 1.414L10 11.414l-4.293 4.293a1 1 0 01-1.414-1.414L8.586 10 4.293 5.707a1 1 0 010-1.414z" clipRule="evenodd" />
                      </svg>
                    </button>
                  </div>
                )}
              />
            ) : (
              <div className="text-center mt-4 p-4 bg-gray-100 rounded">
                Нет ожидающих выплат
              </div>
            )}
          </div>
        )}

        {activeTab === 'history' && (
          <div>
            {historyWithdrawals && historyWithdrawals.length > 0 ? (
              <Table
                list={historyTableData}
                // onClick={handleClick} // Не передаем onClick, чтобы Table НЕ добавлял свою иконку
                // actions не передаем, так как для истории нет специальных действий,
                // и мы хотим видеть только текст статуса
              />
            ) : (
              <div className="text-center mt-4 p-4 bg-gray-100 rounded">
                История выплат пуста
              </div>
            )}
          </div>
        )}
      </div>

      {selectedWithdrawal && modal && (
        <RejectModal
          open={modal}
          onClose={() => {
            setModal(false);
            setSelectedWithdrawal(null); // Сброс выбранной записи при закрытии
          }}
          withdrawal={selectedWithdrawal}
          onReject={handleReject}
          rejectMode={rejectMode}
        />
      )}
    </>
  )
}

export default WithdrawalsPage