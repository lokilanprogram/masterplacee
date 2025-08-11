package ru.master.service.model.dto.response;

import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import ru.master.service.auth.model.dto.TimestampedDto;
import ru.master.service.constant.Education;
import ru.master.service.constant.MaritalStatus;
import ru.master.service.model.dto.CityDto;

@Getter
@Setter
@SuperBuilder
@ToString(exclude = "cityDto")
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class MasterPersonalInfoResDto extends TimestampedDto  {

    String firstName;
    String lastName;
    CityDto cityDto;
    String email;
    String phoneNumber;
    String workExperience;
    boolean hasConviction;
    float averageRating;
    long ratingCount;
    MaritalStatus maritalStatus;
    Education education;
}
