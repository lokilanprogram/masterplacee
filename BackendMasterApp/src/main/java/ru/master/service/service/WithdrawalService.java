package ru.master.service.service;

import ru.master.service.model.dto.request.PayoutWebhookDto; 
import ru.master.service.model.dto.request.WithdrawalReqDto;
import ru.master.service.model.dto.response.WithdrawalResDto;

import java.util.List;
import java.util.UUID;

public interface WithdrawalService {
    WithdrawalResDto createWithdrawal(WithdrawalReqDto request);
    List<WithdrawalResDto> getWithdrawals();
    void approveWithdrawal(UUID withdrawalId);
    void rejectWithdrawal(UUID withdrawalId, String reason);
    List<WithdrawalResDto> getPendingWithdrawals();
    void processPayoutWebhook(PayoutWebhookDto dto);
	List<WithdrawalResDto> getWithdrawalHistory();
} 