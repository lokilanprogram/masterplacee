package ru.master.service.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import ru.master.service.model.dto.request.CreateClientProfileReqDto;
import ru.master.service.model.dto.response.ClientInfoForAdminResDto;
import ru.master.service.model.dto.response.ClientInfoForCreateOrderResDto;
import ru.master.service.model.dto.response.ClientReferralInfoResDto;
import ru.master.service.service.ClientProfileService;
import ru.master.service.service.ReferralProgramService;

import java.util.UUID;

@RestController
@RequestMapping
@RequiredArgsConstructor
public class ClientProfileController {

    private final ClientProfileService clientProfileService;
    private final ReferralProgramService referralProgramService;

    @GetMapping("/client-profiles/info")
    @ResponseStatus(HttpStatus.OK)
    public ClientInfoForCreateOrderResDto getClientInfo() {
        return clientProfileService.getClientInfo();
    }

    @PostMapping("/client-profiles")
    @ResponseStatus(HttpStatus.CREATED)
    public void create(@RequestBody CreateClientProfileReqDto reqDto) {
        clientProfileService.create(reqDto);
    }

    @GetMapping("/client-profiles/referral/info")
    public ClientReferralInfoResDto getReferralInfo() {
        return referralProgramService.getReferralInfo();
    }

    /********************** ADMIN START ************************/

    @GetMapping("/admin/client-profiles")
    @ResponseStatus(HttpStatus.OK)
    public Page<ClientInfoForAdminResDto> getClientsForAdmin(
            @RequestParam(required = false) UUID cityId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortField,
            @RequestParam(defaultValue = "DESC") String sortDirection) {

        return clientProfileService.getClientsForAdmin(cityId, page, size, sortField, sortDirection);
    }

    @GetMapping("/admin/client-profiles/{clientId}")
    @ResponseStatus(HttpStatus.OK)
    public ClientInfoForAdminResDto getClientByIdForAdmin (@PathVariable UUID clientId) {
        return clientProfileService.getClientByIdForAdmin(clientId);
    }

    @DeleteMapping("/admin/client-profiles/{clientId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void getClientsForAdmin(@PathVariable UUID clientId) {
        clientProfileService.deleteClientForAdmin(clientId);
    }
}
