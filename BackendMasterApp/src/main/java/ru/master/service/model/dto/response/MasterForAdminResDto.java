package ru.master.service.model.dto.response;

import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import ru.master.service.auth.model.dto.TimestampedDto;
import ru.master.service.model.dto.MasterProfileForMasterRequestResDto;
import ru.master.service.model.dto.UserDto;

@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@ToString(exclude = {"masterInfoDto", "userDto"})
@FieldDefaults(level = AccessLevel.PRIVATE)
public class MasterForAdminResDto extends TimestampedDto {

    UserDto userDto;
    MasterProfileForMasterRequestResDto masterInfoDto;
    int completedOrdersThisMonth;
    int totalCompletedOrders;
}
