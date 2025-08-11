package ru.master.service.model.dto;

import lombok.*;
import lombok.experimental.FieldDefaults;
import ru.master.service.constant.ClientOrderStatus;

import java.util.List;
import java.util.UUID;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class OrderFilterDto {

    ClientOrderStatus status;
    List<UUID> serviceCategoryIds;
    int page;
    int size;
    String sortField;
    String sortDirection;

}
