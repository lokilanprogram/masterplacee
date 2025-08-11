package ru.master.service.model.dto.response;

import lombok.*;
import lombok.experimental.FieldDefaults;
import ru.master.service.model.dto.CityStatDto;
import ru.master.service.model.dto.TopMasterDto;

import java.math.BigDecimal;
import java.util.List;

@Getter
@Setter
@ToString
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ReportResDto {
    long totalOrders;
    long closedOrders;
    long openOrders;

    long totalMasters;
    long newMastersThisMonth;

    List<TopMasterDto> topMasters;

    List<CityStatDto> ordersByCity;
    List<CityStatDto> usersByCity;

    BigDecimal monthlyRevenue;
    BigDecimal totalRevenue;
}
