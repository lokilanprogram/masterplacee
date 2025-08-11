package ru.master.service.service;

import ru.master.service.model.dto.request.AddCardReqDto;
import ru.master.service.model.dto.response.BankCardResDto;

import java.util.List;
import java.util.UUID; 

public interface BankCardService {
    BankCardResDto addCard(AddCardReqDto reqDto);
    List<BankCardResDto> getCards();
    void deleteCard(UUID cardId);
}