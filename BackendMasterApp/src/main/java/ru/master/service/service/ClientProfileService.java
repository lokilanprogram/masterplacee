package ru.master.service.service;

import org.springframework.data.domain.Page;
import ru.master.service.model.dto.request.CreateClientProfileReqDto;
import ru.master.service.model.dto.response.ClientInfoForAdminResDto;
import ru.master.service.model.dto.response.ClientInfoForCreateOrderResDto;

import java.util.UUID;

public interface ClientProfileService {

    void create(CreateClientProfileReqDto reqDto);

    ClientInfoForCreateOrderResDto getClientInfo();

    Page<ClientInfoForAdminResDto> getClientsForAdmin(UUID cityId,
                                                      int page,
                                                      int size,
                                                      String sortField,
                                                      String sortDirection
    );

    ClientInfoForAdminResDto getClientByIdForAdmin(UUID clientId);

    void deleteClientForAdmin(UUID clientId);
}
