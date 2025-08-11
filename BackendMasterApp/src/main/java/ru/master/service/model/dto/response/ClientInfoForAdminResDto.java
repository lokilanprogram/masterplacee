package ru.master.service.model.dto.response;


import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import ru.master.service.auth.model.dto.TimestampedDto;
import ru.master.service.model.dto.CityDto;

@Getter
@Setter
@ToString(exclude = "cityDto")
@SuperBuilder
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ClientInfoForAdminResDto extends TimestampedDto {

    String firstName;
    String lastName;
    CityDto cityDto;
    String phoneNumber;
    int countCreatedOrders;
    int countCanceledOrders;
}
