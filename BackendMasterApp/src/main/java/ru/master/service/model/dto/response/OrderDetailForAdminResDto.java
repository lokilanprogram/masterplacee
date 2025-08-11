package ru.master.service.model.dto.response;

import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import ru.master.service.auth.model.dto.TimestampedDto;
import ru.master.service.constant.ClientOrderStatus;
import ru.master.service.constant.ServiceType;
import ru.master.service.model.dto.*;
import ru.master.service.model.dto.request.PostponeReqForMasterDto;

import java.time.Instant;

@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@ToString(exclude = {
        "masterInfoDto",
        "masterFeedbackDto",
        "serviceCategoryDto",
        "cityDto",
        "clientInfoDto",
        "postponeDto"
})
@FieldDefaults(level = AccessLevel.PRIVATE)
public class OrderDetailForAdminResDto extends TimestampedDto {

    ServiceCategoryForClientOrderDetailDto serviceCategoryDto;
    CityDto cityDto;
    ClientOrderStatus status;
    ServiceType serviceType;
    Instant preferredDateTime;
    boolean urgent;
    String comment;
    MasterInfoForAdminOrderDetailDto masterInfoDto;
    ClientInfoForAdminOrderDetailDto clientInfoDto;
    MasterFeedbackForMasterOrderDetailDto masterFeedbackDto;
    PostponeReqForMasterDto postponeDto;
}
