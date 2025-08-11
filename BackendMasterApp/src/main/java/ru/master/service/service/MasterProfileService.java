package ru.master.service.service;

import org.springframework.data.domain.Page;
import ru.master.service.auth.model.dto.response.EnumResDto;
import ru.master.service.model.MasterProfile;
import ru.master.service.model.dto.request.CreateMasterProfileReqDto;
import ru.master.service.model.dto.request.MasterStatusUpdateDto;
import ru.master.service.model.dto.response.*;

import java.util.List;
import java.util.UUID;

public interface MasterProfileService {

    List<AllMastersResDto> getAll();

    Page<MasterInfoForAdminResDto> getAllForAdmin(UUID cityId,
                                                  int page,
                                                  int size,
                                                  String sortField,
                                                  String sortDirection
    );

    MasterProfileResDto getById(UUID id);

    MasterForAdminResDto getByIdForAdmin(UUID masterId);

    void create(CreateMasterProfileReqDto reqDto) throws Exception;

    void updateMasterAverageRating(MasterProfile masterProfile, Float rating);

    void updateMasterStatus(MasterStatusUpdateDto reqDto);

    EnumResDto getMasterStatus();

    MasterInfoForProfileResDto getMasterInfo();

    void deleteByIdForAdmin(UUID masterId);

    MasterPersonalInfoResDto getPersonalInfo();
}
