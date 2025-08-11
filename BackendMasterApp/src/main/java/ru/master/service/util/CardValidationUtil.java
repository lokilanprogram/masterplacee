package ru.master.service.util;

import ru.master.service.exception.AppException;
import org.springframework.http.HttpStatus;

public class CardValidationUtil {

    public static CardInfo validateAndMaskCard(String cardNumber) {
        // Удаляем пробелы и нецифровые символы
        String cleaned = cardNumber.replaceAll("[^0-9]", "");

        // Проверка длины
        if (cleaned.length() < 16 || cleaned.length() > 19) {
            throw new AppException("Invalid card number length", HttpStatus.BAD_REQUEST);
        }

        // Проверка по алгоритму Луна
        if (!isLuhnValid(cleaned)) {
            throw new AppException("Invalid card number", HttpStatus.BAD_REQUEST);
        }

        // Определение типа карты
        String cardType = getCardType(cleaned);

        // Маскирование
        String masked = cleaned.substring(0, 6) + "******" + cleaned.substring(cleaned.length() - 4);

        return new CardInfo(masked, cardType);
    }

    private static boolean isLuhnValid(String cardNumber) {
        int sum = 0;
        boolean alternate = false;
        for (int i = cardNumber.length() - 1; i >= 0; i--) {
            int digit = Integer.parseInt(cardNumber.substring(i, i + 1));
            if (alternate) {
                digit *= 2;
                if (digit > 9) {
                    digit = digit % 10 + 1;
                }
            }
            sum += digit;
            alternate = !alternate;
        }
        return sum % 10 == 0;
    }

    private static String getCardType(String cardNumber) {
        String firstDigit = cardNumber.substring(0, 1);
        switch (firstDigit) {
            case "4": return "VISA";
            case "5": return "MASTERCARD";
            case "2": return "MIR";
            default: return "UNKNOWN";
        }
    }

    public static class CardInfo {
        private final String maskedCard;
        private final String cardType;

        public CardInfo(String maskedCard, String cardType) {
            this.maskedCard = maskedCard;
            this.cardType = cardType;
        }

        public String getMaskedCard() {
            return maskedCard;
        }

        public String getCardType() {
            return cardType;
        }
    }
}