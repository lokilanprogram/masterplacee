package ru.master.service.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import ru.master.service.constant.DocumentType;
import ru.master.service.constant.ErrorMessage;
import ru.master.service.exception.AppException;
import ru.master.service.mapper.ServiceCategoryMapper;
import ru.master.service.model.ServiceCategory;
import ru.master.service.model.dto.request.CreateServiceCategoryReqDto;
import ru.master.service.model.dto.response.ServiceCategoryResDto;
import ru.master.service.model.dto.response.ServiceCategoryWithSubserviceResDto;
import ru.master.service.repository.ServiceCategoryRepo;
import ru.master.service.service.S3StorageService;
import ru.master.service.service.ServiceCategoryService;

import java.io.IOException;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Service
@Transactional
@RequiredArgsConstructor
public class ServiceCategoryServiceImpl implements ServiceCategoryService {

    private final ServiceCategoryRepo serviceCategoryRepo;
    private final ServiceCategoryMapper serviceCategoryMapper;
    private final S3StorageService fileStorageService;

    @Override
    @Transactional(readOnly = true)
    public List<ServiceCategoryResDto> getAll(String name) {

        List<ServiceCategory> categories = StringUtils.hasText(name)
                ? serviceCategoryRepo.findByIsVisibleTrueAndNameContainingIgnoreCaseOrderByNameDesc(name)
                : serviceCategoryRepo.findAllByIsVisibleTrueOrderByNameDesc();

        return categories.stream()
                .map(serviceCategoryMapper::toServiceCategoryResDto)
                .filter(Objects::nonNull)
                .toList();
    }

    @Override
    public List<ServiceCategoryWithSubserviceResDto> getAllForAdmin() {
        return serviceCategoryRepo.findAll().stream()
                .map(serviceCategoryMapper::toServiceCategoryWithSubserviceResDto)
                .filter(Objects::nonNull)
                .toList();
    }

    @Override
    public List<ServiceCategoryWithSubserviceResDto> getAllWithSubservices() {
        return serviceCategoryRepo.findAllByIsVisibleTrueOrderByNameDesc().stream()
                .map(serviceCategoryMapper::toServiceCategoryWithSubserviceResDto)
                .toList();
    }

    @Override
    public void changeVisibility(UUID id, boolean isVisible) {
        var city = serviceCategoryRepo.findById(id)
                .orElseThrow(() -> new AppException(
                        ErrorMessage.SERVICE_CATEGORY_NOT_FOUND,
                        HttpStatus.NOT_FOUND
                ));

        city.setVisible(isVisible);
        serviceCategoryRepo.save(city);
    }

    @Override
    public void create(CreateServiceCategoryReqDto reqDto) throws IOException {

        if (serviceCategoryRepo.existsByName(reqDto.getName())) {
            throw new AppException(
                    ErrorMessage.SERVICE_CATEGORY_ALREADY_EXISTS,
                    HttpStatus.CONFLICT
            );
        }

        var serviceCategory = serviceCategoryMapper.toEntity(reqDto);

        serviceCategoryRepo.save(serviceCategory);

        fileStorageService.storeFile(
                reqDto.getPhoto(),
                DocumentType.SERVICE_CATEGORY_PHOTO,
                serviceCategory.getId()
        );
    }
}
