package ru.master.service.constant;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum ClientOrderStatus implements DisplayableEnum {

    SEARCHING_FOR_MASTER("В поиске мастера"),
    TAKEN_IN_WORK("Взята в работу"),
    DEFERRED_REPAIR("Отложенный ремонт"),
    COMPLETED("Завершен заказ"),
    CANCELLED("Отменен заказ"),
    FINISHED("Выполнен");

    private final String displayName;
}
