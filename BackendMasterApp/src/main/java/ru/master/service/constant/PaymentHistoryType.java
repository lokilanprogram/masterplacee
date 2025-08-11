package ru.master.service.constant;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum PaymentHistoryType {
	
    CREDIT_ORDER("Зачисление за заказ"),
    CREDIT_TOP_UP("Пополнение баланса"),
    DEBIT_COMMISSION("Комиссия сервиса"),
    DEBIT_WITHDRAWAL("Вывод средств"),
    
    // ДОБАВЛЕНЫ НОВЫЕ ТИПЫ ДЛЯ ВЫПЛАТ
    DEBIT_WITHDRAWAL_RESERVE("Резервирование средств для вывода"),
    DEBIT_WITHDRAWAL_CONFIRMED("Подтверждение вывода средств");

    private final String description;
}