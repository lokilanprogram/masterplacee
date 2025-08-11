package ru.master.service.controller;

import io.swagger.v3.oas.annotations.Hidden;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import ru.master.service.exception.AppException;
import ru.master.service.model.dto.request.YookassaWebhookDto;
import ru.master.service.model.dto.response.PaymentResDto;
import ru.master.service.service.PaymentService;
import ru.master.service.service.WithdrawalService;
import ru.master.service.util.IpUtil;
import ru.master.service.model.dto.request.PayoutWebhookDto;

import java.nio.charset.StandardCharsets;
import java.io.IOException;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/payments")
@RequiredArgsConstructor
public class PaymentController {
    private final PaymentService paymentService;
	private final WithdrawalService withdrawalService;
	
    @GetMapping("/status/{paymentId}")
    public PaymentResDto checkPaymentStatus(@PathVariable String paymentId) {
        try {
            var res = paymentService.checkAndUpdatePaymentStatus(paymentId);

            YookassaWebhookDto dto = new YookassaWebhookDto();
            YookassaWebhookDto.PaymentObject object = new YookassaWebhookDto.PaymentObject();
            object.setId(paymentId);
            object.setPaid(res.isPaid());
            object.setStatus(res.getStatus());

            dto.setObject(object);
            paymentService.updatePaymentStatus(dto);

            return res;
        } catch (Exception e) {
            log.error("Exception while checking payment status", e);
            throw new AppException("Error checking payment status: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
	

	@Hidden
	@PostMapping("/payout-webhook")
	public void handlePayoutWebhook(@RequestBody PayoutWebhookDto dto, HttpServletRequest request) 
		throws IOException, NoSuchAlgorithmException, InvalidKeyException {
		
		// Проверка IP (аналогично платежному вебхуку)
		String ip = request.getRemoteAddr();
		if (!isAllowedYookassaIp(ip)) {
			throw new AppException("Unauthorized IP", HttpStatus.FORBIDDEN);
		}

		// Проверка подписи
		String signature = request.getHeader("Content-HMAC");
		if (signature != null) {
			String payload = new String(request.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
			String computedSignature = paymentService.computeHmacSHA256(payload);
			
			if (!computedSignature.equals(signature)) {
				throw new AppException("Invalid signature", HttpStatus.FORBIDDEN);
			}
		}
		
		// Обработка вебхука
		withdrawalService.processPayoutWebhook(dto);
	}

    // Webhook endpoint остается без изменений
    @PostMapping("/webhook")
    public void handleWebhook(@RequestBody YookassaWebhookDto dto,
                              HttpServletRequest request
    ) throws IOException, NoSuchAlgorithmException, InvalidKeyException {

        // start test
        var res = paymentService.checkAndUpdatePaymentStatus(dto.getObject().getId());
        dto.getObject().setPaid(res.isPaid());
        dto.getObject().setStatus(res.getStatus());
        paymentService.updatePaymentStatus(dto);
        //end test


        /*String ip = request.getRemoteAddr(); // Получаем IP

        if (!isAllowedYookassaIp(ip)) {
            throw new AppException("Unauthorized IP", HttpStatus.FORBIDDEN);
        }

        String signature = request.getHeader("Content-HMAC");

        if (signature != null) {
            String payload = new String(request.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
            String computedSignature = paymentService.computeHmacSHA256(payload);

            if (!computedSignature.equals(signature)) {
                throw new AppException("Unauthorized IP", HttpStatus.FORBIDDEN);
            }
        }
        paymentService.updatePaymentStatus(dto);*/
    }

    private boolean isAllowedYookassaIp(String ip) {
        List<String> allowedCidrs = List.of(
                "185.71.76.0/27",
                "185.71.77.0/27",
                "77.75.153.0/25",
                "77.75.156.11/32",
                "77.75.156.35/32",
                "77.75.154.128/25",
                "2a02:5180::/32"
        );
        return allowedCidrs.stream().anyMatch(cidr -> IpUtil.isIpInCidr(ip, cidr));
    }
}