package ru.master.service.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.master.service.auth.model.dto.response.EnumResDto;
import ru.master.service.auth.repository.UserRepo;
import ru.master.service.constant.DocumentType;
import ru.master.service.constant.ErrorMessage;
import ru.master.service.constant.MasterOrderStatus;
import ru.master.service.constant.VerificationStatus;
import ru.master.service.exception.AppException;
import ru.master.service.mapper.MasterProfileMapper;
import ru.master.service.model.MasterProfile;
import ru.master.service.model.Subservice;
import ru.master.service.model.dto.CityDto;
import ru.master.service.model.dto.MasterProfileForCreateDto;
import ru.master.service.model.dto.request.CreateMasterProfileReqDto;
import ru.master.service.model.dto.request.MasterStatusUpdateDto;
import ru.master.service.model.dto.response.*;
import ru.master.service.repository.ClientProfileRepo;
import ru.master.service.repository.MasterProfileRepo;
import ru.master.service.repository.OrderRepo;
import ru.master.service.repository.SubserviceRepo;
import ru.master.service.service.*;
import ru.master.service.util.AuthUtil;

import java.io.IOException;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Service
@Transactional
@RequiredArgsConstructor
public class MasterProfileServiceImpl implements MasterProfileService {

    private final MasterProfileRepo masterProfileRepo;
    private final AuthUtil authUtil;
    private final MasterProfileMapper masterProfileMapper;
    private final UserRepo userRepo;
    private final UserAgreementService userAgreementService;
    private final CityService cityService;
    private final S3StorageService docPhotoStorageService;
    private final SubserviceRepo subserviceRepo;
    private final MasterRequestService masterRequestService;
    private final ClientProfileRepo clientProfileRepo;
    private final OrderRepo orderRepo;

    @Override
    public List<AllMastersResDto> getAll() {
        var users = userRepo.findByVerificationStatus(VerificationStatus.APPROVED);

        return users.stream()
                .map(user -> {
                    var exsistUser = userRepo.findById(user.getId())
                            .orElseThrow(() -> new AppException(
                                    ErrorMessage.USER_NOT_FOUND,
                                    HttpStatus.NOT_FOUND
                            ));
                    var masterProfile = masterProfileRepo.findByUserId(exsistUser.getId())
                            .orElseThrow(() -> new AppException(
                                    ErrorMessage.MASTER_PROFILE_NOT_FOUND,
                                    HttpStatus.NOT_FOUND
                            ));
                    int completedOrdersCount = orderRepo.countByMasterProfileIdAndMasterOrderStatus(
                            masterProfile.getId(), MasterOrderStatus.COMPLETED
                    );
                    return masterProfileMapper.toAllMastersResDto(
                            masterProfile, completedOrdersCount
                    );
                })
                .filter(Objects::nonNull)
                .toList();
    }

    @Override
    public Page<MasterInfoForAdminResDto> getAllForAdmin(UUID cityId, int page, int size, String sortField, String sortDirection) {

        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.fromString(sortDirection), sortField));

        Page<MasterProfile> masterPage = cityId != null ?
                masterProfileRepo.findByCityIdAndVerificationStatus(cityId, VerificationStatus.APPROVED, pageable) :
                masterProfileRepo.findAllByVerificationStatus(VerificationStatus.APPROVED, pageable);

        return masterPage.map(this::toMasterInfoForAdminDto);
    }

    private MasterInfoForAdminResDto toMasterInfoForAdminDto(MasterProfile master) {
        return MasterInfoForAdminResDto.builder()
                .id(master.getId())
                .firstName(master.getFirstName())
                .lastName(master.getLastName())
                .phoneNumber(master.getUser().getPhoneNumber())
                .cityDto(master.getCity() != null ?
                        CityDto.builder()
                                .id(master.getCity().getId())
                                .name(master.getCity().getName())
                                .build() : null)
                .totalCompletedOrders(orderRepo.countByMasterProfileIdAndMasterOrderStatus(
                        master.getId(), MasterOrderStatus.COMPLETED)
                )
                .createdAt(master.getCreatedAt())
                .updatedAt(master.getUpdatedAt())
                .build();
    }

    @Override
    public MasterProfileResDto getById(UUID id) {
        var masterProfile = masterProfileRepo.findById(id)
                .orElseThrow(() -> new AppException(
                        ErrorMessage.MASTER_PROFILE_NOT_FOUND,
                        HttpStatus.NOT_FOUND
                ));

        Instant now = Instant.now();
        Instant monthAgo = now.minus(30, ChronoUnit.DAYS);

        var completedOrdersThisMonth = orderRepo.countByMasterProfileIdAndMasterOrderStatusAndClosedAtBetween(
                masterProfile.getId(),
                MasterOrderStatus.COMPLETED,
                monthAgo,
                now
        );

        var totalCompletedOrders= orderRepo.countByMasterProfileIdAndMasterOrderStatus(
                masterProfile.getId(),
                MasterOrderStatus.COMPLETED
        );

        return masterProfileMapper.toMasterProfileResDto(masterProfile, completedOrdersThisMonth, totalCompletedOrders);
    }

    @Override
    public MasterForAdminResDto getByIdForAdmin(UUID masterId) {
        var masterProfile = masterProfileRepo.findById(masterId)
                .orElseThrow(() -> new AppException(
                        ErrorMessage.MASTER_PROFILE_NOT_FOUND,
                        HttpStatus.NOT_FOUND
                ));

        Instant now = Instant.now();
        Instant monthAgo = now.minus(30, ChronoUnit.DAYS);

        var completedOrdersThisMonth = orderRepo.countByMasterProfileIdAndMasterOrderStatusAndClosedAtBetween(
                masterProfile.getId(),
                MasterOrderStatus.COMPLETED,
                monthAgo,
                now
        );

        var totalCompletedOrders= orderRepo.countByMasterProfileIdAndMasterOrderStatus(
                masterProfile.getId(),
                MasterOrderStatus.COMPLETED
        );

        return masterProfileMapper.toMasterForAdminDto(masterProfile, completedOrdersThisMonth, totalCompletedOrders);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void create(CreateMasterProfileReqDto reqDto) throws IOException {
        MasterProfileForCreateDto masterProfileDto = masterProfileMapper.toMasterProfileForCreateDto(reqDto);

        var user = authUtil.getAuthenticatedUser();
        var userId = user.getId();

        user = userRepo.findById(userId)
                .orElseThrow(() -> new AppException(
                        ErrorMessage.USER_NOT_FOUND,
                        HttpStatus.NOT_FOUND
                ));

        if (masterProfileRepo.existsByUserId(userId)) {
            throw new AppException(
                    ErrorMessage.MASTER_PROFILE_EXISTS,
                    HttpStatus.CONFLICT
            );
        }
        if (clientProfileRepo.existsByUserId(userId)) {
            throw new AppException(
                    ErrorMessage.CLIENT_PROFILE_EXISTS,
                    HttpStatus.CONFLICT
            );
        }

        userAgreementService.create(masterProfileDto.getUserAgreementDto(), user);
        List<Subservice> masterSubservices = subserviceRepo.findAllByIdIn(reqDto.getSubServiceIds());
        var city = cityService.getById(masterProfileDto.getCityDto().getId());
        var masterProfile = masterProfileMapper.toMasterProfileEntity(masterProfileDto, user, city, masterSubservices);

        addDocFile(reqDto, userId);

        masterProfileRepo.save(masterProfile);
        masterRequestService.create(user);
    }

    @Override
    public void updateMasterAverageRating(MasterProfile master, Float newRating) {
        if (newRating < 1 || newRating > 5) {
            throw new AppException("Rating must be between 1 and 5", HttpStatus.BAD_REQUEST);
        }

        long currentCount = master.getRatingCount();
        float currentAverage = master.getAverageRating();

        float updatedAverage = (currentAverage * currentCount + newRating) / (currentCount + 1);

        master.setAverageRating(updatedAverage);
        master.setRatingCount(currentCount + 1);
    }


    @Override
    public void updateMasterStatus(MasterStatusUpdateDto reqDto) {
        var user = authUtil.getAuthenticatedUser();

        var master = masterProfileRepo.findByUserId(user.getId())
                .orElseThrow(() -> new AppException(
                        ErrorMessage.MASTER_PROFILE_NOT_FOUND,
                        HttpStatus.NOT_FOUND
                ));

        master.setMasterStatus(reqDto.getMasterStatus());
        masterProfileRepo.save(master);
    }

    @Override
    public EnumResDto getMasterStatus() {
        var user = authUtil.getAuthenticatedUser();

        var master = masterProfileRepo.findByUserId(user.getId())
                .orElseThrow(() -> new AppException(
                        ErrorMessage.MASTER_PROFILE_NOT_FOUND,
                        HttpStatus.NOT_FOUND
                ));

        return EnumResDto.builder()
                .name(master.getMasterStatus().name())
                .displayName(master.getMasterStatus().getDisplayName())
                .build();
    }

    @Override
    public MasterInfoForProfileResDto getMasterInfo() {
        var user = authUtil.getAuthenticatedUser();

        var master = masterProfileRepo.findByUserId(user.getId())
                .orElseThrow(() -> new AppException(
                        ErrorMessage.MASTER_PROFILE_NOT_FOUND,
                        HttpStatus.NOT_FOUND
                ));

        return masterProfileMapper.toMasterInfoForProfileResDto(master);
    }

    @Override
    public void deleteByIdForAdmin(UUID masterId) {
        var master = masterProfileRepo.findById(masterId)
                .orElseThrow(() -> new AppException(
                        ErrorMessage.MASTER_PROFILE_NOT_FOUND,
                        HttpStatus.NOT_FOUND
                ));

        masterProfileRepo.delete(master);
    }

    @Override
    public MasterPersonalInfoResDto getPersonalInfo() {
        var user = authUtil.getAuthenticatedUser();

        var master = masterProfileRepo.findByUserId(user.getId())
                .orElseThrow(() -> new AppException(
                        ErrorMessage.MASTER_PROFILE_NOT_FOUND,
                        HttpStatus.NOT_FOUND
                ));

        return masterProfileMapper.toGetPersonalInfoDto(master);
    }

    private void addDocFile(CreateMasterProfileReqDto dto, UUID userId) throws IOException {
        docPhotoStorageService.storeFile(dto.getProfilePhoto(), DocumentType.PROFILE, userId);
        docPhotoStorageService.storeFile(dto.getPassportMainPhoto(), DocumentType.PASSPORT_MAIN, userId);
        docPhotoStorageService.storeFile(dto.getPassportRegistrationPhoto(), DocumentType.PASSPORT_REGISTRATION, userId);
        docPhotoStorageService.storeFile(dto.getSnilsPhoto(), DocumentType.SNILS, userId);
        docPhotoStorageService.storeFile(dto.getInnPhoto(), DocumentType.INN, userId);
    }
}
