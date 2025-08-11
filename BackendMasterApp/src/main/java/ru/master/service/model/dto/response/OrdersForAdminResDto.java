package ru.master.service.model.dto.response;


import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import ru.master.service.auth.model.dto.TimestampedDto;
import ru.master.service.constant.ClientOrderStatus;
import ru.master.service.constant.ServiceType;
import ru.master.service.model.dto.CityDto;
import ru.master.service.model.dto.ServiceCategoryForOrdersForAdminDto;

@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class OrdersForAdminResDto extends TimestampedDto {

    CityDto cityDto;
    ServiceCategoryForOrdersForAdminDto serviceCategoryDto;
    ServiceType serviceType;
    ClientOrderStatus status;
}
