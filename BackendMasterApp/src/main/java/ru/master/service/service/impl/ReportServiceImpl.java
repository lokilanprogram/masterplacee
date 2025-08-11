package ru.master.service.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.master.service.model.dto.CityStatDto;
import ru.master.service.model.dto.TopMasterDto;
import ru.master.service.model.dto.response.ReportResDto;
import ru.master.service.repository.ClientProfileRepo;
import ru.master.service.repository.MasterProfileRepo;
import ru.master.service.repository.OrderRepo;
import ru.master.service.service.ReportService;

import java.math.BigDecimal;
import java.time.LocalDate;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class ReportServiceImpl implements ReportService {

    private final OrderRepo orderRepo;
    private final MasterProfileRepo masterRepo;
    private final ClientProfileRepo clientRepo;

    @Override
    public ReportResDto getReport() {
        long totalOrders = orderRepo.countAllOrders();
        long closedOrders = orderRepo.countClosedOrders();
        long openOrders = totalOrders - closedOrders;

        long totalMasters = masterRepo.countAllMasters();
        long newMastersThisMonth = masterRepo.countNewMastersThisMonth(LocalDate.now().getMonthValue(), LocalDate.now().getYear());

        var topMasters = masterRepo.findTop3MastersByClosedOrders(PageRequest.of(0, 3)).stream()
                .map(obj -> new TopMasterDto((String) obj[0], (String) obj[1], ((Long) obj[2]).intValue()))
                .toList();

        var ordersByCity = orderRepo.countOrdersByCity().stream()
                .map(obj -> new CityStatDto((String) obj[0], ((Long) obj[1]).intValue()))
                .toList();

        var usersByCity = clientRepo.countUsersByCity().stream()
                .map(obj -> new CityStatDto((String) obj[0], ((Long) obj[1]).intValue()))
                .toList();

        BigDecimal revenueMonth = orderRepo.totalClosedOrderSumThisMonth(LocalDate.now().getMonthValue(), LocalDate.now().getYear());
        BigDecimal revenueTotal = orderRepo.totalRevenue();

        return ReportResDto.builder()
                .totalOrders(totalOrders)
                .closedOrders(closedOrders)
                .openOrders(openOrders)
                .totalMasters(totalMasters)
                .newMastersThisMonth(newMastersThisMonth)
                .topMasters(topMasters)
                .ordersByCity(ordersByCity)
                .usersByCity(usersByCity)
                .monthlyRevenue(revenueMonth)
                .totalRevenue(revenueTotal)
                .build();
    }
}
