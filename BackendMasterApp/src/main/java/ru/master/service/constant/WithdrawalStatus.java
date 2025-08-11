package ru.master.service.constant;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum WithdrawalStatus implements DisplayableEnum {
    PENDING("Ожидает подтверждения"),
    PROCESSING("В обработке"),
    SUCCEEDED("Успешно выполнено"),
    CANCELED("Отменено"),
    FAILED("Ошибка");

    private final String description;

    @Override
    public String getDisplayName() {
        return description;
    }
}