package ru.master.service.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.master.service.auth.repository.UserRepo;
import ru.master.service.auth.service.UserService;
import ru.master.service.auth.service.VerificationService;
import ru.master.service.constant.ClientOrderStatus;
import ru.master.service.constant.ErrorMessage;
import ru.master.service.constant.VerificationStatus;
import ru.master.service.exception.AppException;
import ru.master.service.mapper.ClientProfileMapper;
import ru.master.service.model.ClientProfile;
import ru.master.service.model.dto.CityDto;
import ru.master.service.model.dto.request.CreateClientProfileReqDto;
import ru.master.service.model.dto.response.ClientInfoForAdminResDto;
import ru.master.service.model.dto.response.ClientInfoForCreateOrderResDto;
import ru.master.service.repository.ClientProfileRepo;
import ru.master.service.repository.MasterProfileRepo;
import ru.master.service.repository.OrderRepo;
import ru.master.service.service.CityService;
import ru.master.service.service.ClientProfileService;
import ru.master.service.service.ReferralProgramService;
import ru.master.service.service.UserAgreementService;
import ru.master.service.util.AuthUtil;

import java.util.UUID;

@Service
@Transactional
@RequiredArgsConstructor
public class ClientProfileServiceImpl implements ClientProfileService {

    private final ClientProfileRepo clientProfileRepo;
    private final ClientProfileMapper clientProfileMapper;
    private final AuthUtil authUtil;
    private final UserRepo userRepo;
    private final UserAgreementService userAgreementService;
    private final CityService cityService;
    private final UserService userService;
    private final VerificationService verificationService;
    private final ReferralProgramService referralProgramService;
    private final MasterProfileRepo masterProfileRepo;
    private final OrderRepo orderRepo;

    @Override
    public void create(CreateClientProfileReqDto reqDto) {

        var user = authUtil.getAuthenticatedUser();

        user = userRepo.findById(user.getId())
                .orElseThrow(() -> new AppException(
                        ErrorMessage.USER_NOT_FOUND,
                        HttpStatus.NOT_FOUND
                ));

        if (clientProfileRepo.existsByUserId(user.getId())) {
            throw new AppException(
                    ErrorMessage.CLIENT_PROFILE_EXISTS,
                    HttpStatus.CONFLICT
            );
        }

        if (masterProfileRepo.existsByUserId(user.getId())) {
            throw new AppException(
                    ErrorMessage.MASTER_PROFILE_EXISTS,
                    HttpStatus.CONFLICT
            );
        }

        String referralCode = verificationService.getReferralCodeFromCache(user.getId());

        var city = cityService.getById(reqDto.getCityId());

        userAgreementService.create(reqDto.getUserAgreementDto(), user);

        var clientProfileEntity = clientProfileMapper.toEntity(reqDto, user, city);

        userService.updateVerificationStatus(user, VerificationStatus.APPROVED);

        clientProfileRepo.save(clientProfileEntity);

        if (referralCode != null) {
            var referrerProfile = clientProfileRepo.findByReferralCode(referralCode)
                    .orElse(null);

            if (referrerProfile != null) {

                referralProgramService.addReferralRegistrationPoints(referrerProfile, clientProfileEntity);
                verificationService.removeReferralCodeFromCache(user.getId());
            }
        }
    }

    @Override
    public ClientInfoForCreateOrderResDto getClientInfo() {
        var user = authUtil.getAuthenticatedUser();

        ClientProfile profile = clientProfileRepo.findByUserId(user.getId())
                .orElseThrow(() -> new AppException(
                        ErrorMessage.CLIENT_PROFILE_NOT_FOUND,
                        HttpStatus.NOT_FOUND
                ));

        return clientProfileMapper.toClientInfoForCreateOrderResDto(profile);
    }

    @Override
    public Page<ClientInfoForAdminResDto> getClientsForAdmin(UUID cityId,
                                                             int page,
                                                             int size,
                                                             String sortField,
                                                             String sortDirection
    ) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.fromString(sortDirection), sortField));

        Page<ClientProfile> clientPage = cityId != null ?
                clientProfileRepo.findByCityId(cityId, pageable) :
                clientProfileRepo.findAll(pageable);

        return clientPage.map(this::toClientInfoForAdminDto);
    }

    private ClientInfoForAdminResDto toClientInfoForAdminDto(ClientProfile client) {
        return ClientInfoForAdminResDto.builder()
                .id(client.getId())
                .firstName(client.getFirstName())
                .lastName(client.getLastName())
                .phoneNumber(client.getUser().getPhoneNumber())
                .cityDto(client.getCity() != null ?
                        CityDto.builder()
                                .id(client.getCity().getId())
                                .name(client.getCity().getName())
                                .build() : null)
                .countCreatedOrders(orderRepo.countByClientProfileId(client.getId()))
                .countCanceledOrders(orderRepo.countByClientProfileIdAndClientOrderStatus(
                        client.getId(), ClientOrderStatus.CANCELLED)
                )
                .createdAt(client.getCreatedAt())
                .updatedAt(client.getUpdatedAt())
                .build();
    }

    @Override
    public ClientInfoForAdminResDto getClientByIdForAdmin(UUID clientId) {
        var client = clientProfileRepo.findById(clientId)
                .orElseThrow(() -> new AppException(
                        ErrorMessage.CLIENT_PROFILE_NOT_FOUND,
                        HttpStatus.NOT_FOUND
                ));
        return this.toClientInfoForAdminDto(client);
    }

    @Override
    public void deleteClientForAdmin(UUID clientId) {
        var client = clientProfileRepo.findById(clientId)
                .orElseThrow(() -> new AppException(
                        ErrorMessage.CLIENT_PROFILE_NOT_FOUND,
                        HttpStatus.NOT_FOUND
                ));

        clientProfileRepo.delete(client);
    }
}
