package ru.master.service.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.master.service.auth.model.dto.response.EnumResDto;
import ru.master.service.constant.DocumentType;
import ru.master.service.model.dto.request.CreateMasterProfileReqDto;
import ru.master.service.model.dto.request.MasterDocumentReqDto;
import ru.master.service.model.dto.request.MasterStatusUpdateDto;
import ru.master.service.model.dto.request.PaymentReqDto;
import ru.master.service.model.dto.response.*;
import ru.master.service.service.*;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping
@RequiredArgsConstructor
public class MasterProfileController {

    private final MasterProfileService masterProfileService;
    private final MasterStatisticsService masterStatisticsService;
    private final S3StorageService fileStorageService;
    private final MasterDocumentService masterDocumentService;
    private final MasterPaymentHistoryService payHistoryService;
    private final PaymentService paymentService;

    @GetMapping("/master-profiles")
    public List<AllMastersResDto> getAll() {
        return masterProfileService.getAll();
    }

    @GetMapping("/master-profiles/{id}")
    public MasterProfileResDto getById(@PathVariable UUID id) {
        return masterProfileService.getById(id);
    }

    @PostMapping(value = "/master-profiles", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public void create(@ModelAttribute CreateMasterProfileReqDto reqDto) throws Exception {
        masterProfileService.create(reqDto);
    }

    @GetMapping("/master-profiles/info")
    @ResponseStatus(HttpStatus.OK)
    public MasterInfoForProfileResDto getMasterInfo() {
        return masterProfileService.getMasterInfo();
    }

    @PostMapping("/master-profiles/change-status")
    public void updateMasterStatus(@RequestBody MasterStatusUpdateDto reqDto) {
        masterProfileService.updateMasterStatus(reqDto);
    }

    @GetMapping("/master-profiles/status")
    public EnumResDto getMasterStatus() {
        return masterProfileService.getMasterStatus();
    }

    @GetMapping("/master-profiles/statistics")
    @ResponseStatus(HttpStatus.OK)
    public MasterStatisticsResDto getMasterStatistics() {
        return masterStatisticsService.getStatisticsForMaster();
    }

    @GetMapping("/master-profiles/{id}/photo-profile")
    public ResponseEntity<byte[]> getMasterPhotoProfile(@PathVariable UUID id) {
        ImageResDto image = fileStorageService.getMasterDocumentPhoto(DocumentType.PROFILE, id);

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(image.getContentType()))
                .body(image.getData());

    }

    @GetMapping("/master-profiles/{id}/photo-passport-main")
    public ResponseEntity<byte[]> getMasterPhotoPassportMain(@PathVariable UUID id) {
        ImageResDto image = fileStorageService.getMasterDocumentPhoto(DocumentType.PASSPORT_MAIN, id);

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(image.getContentType()))
                .body(image.getData());

    }

    @GetMapping("/master-profiles/{id}/photo-passport-register")
    public ResponseEntity<byte[]> getMasterPhotoPassportRegister(@PathVariable UUID id) {
        ImageResDto image = fileStorageService.getMasterDocumentPhoto(DocumentType.PASSPORT_REGISTRATION, id);

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(image.getContentType()))
                .body(image.getData());

    }

    @GetMapping("/master-profiles/{id}/photo-snils")
    public ResponseEntity<byte[]> getMasterPhotoSnils(@PathVariable UUID id) {
        ImageResDto image = fileStorageService.getMasterDocumentPhoto(DocumentType.SNILS, id);

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(image.getContentType()))
                .body(image.getData());

    }

    @GetMapping("/master-profiles/{id}/photo-inn")
    public ResponseEntity<byte[]> getMasterPhotoInn(@PathVariable UUID id) {
        ImageResDto image = fileStorageService.getMasterDocumentPhoto(DocumentType.INN, id);

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(image.getContentType()))
                .body(image.getData());

    }

    @PostMapping(value = "/master-profiles/add-other-document", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public void addOtherDocument(@ModelAttribute MasterDocumentReqDto reqDto) throws IOException {
        masterDocumentService.add(reqDto);
    }

    @GetMapping("/master-profiles/{masterId}/other-documents")
    public List<MasterDocumentResDto> getAllDocuments(@PathVariable UUID masterId) {
        return masterDocumentService.getAll(masterId);
    }

    @GetMapping("/master-profiles/other-documents/{id}/file")
    public ResponseEntity<byte[]> getOtherDocument(@PathVariable UUID id) {
        ImageResDto file = fileStorageService.getOtherDocument(DocumentType.OTHER, id);

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(file.getContentType()))
                .body(file.getData());
    }

    @GetMapping("/master-profiles/payment-history/credits")
    public List<MasterPaymentHistoryResDto> getCreditHistory() {
        return payHistoryService.getCreditHistory();
    }

    @GetMapping("/master-profiles/payment-history/debits")
    public List<MasterPaymentHistoryResDto> getDebitHistory() {
        return payHistoryService.getDebitHistory();
    }

    @PostMapping("/master-profiles/top-up-balance")
    public PaymentResDto topUp(@RequestBody PaymentReqDto payReqDto) {
        return paymentService.createTopUpPayment(payReqDto);
    }

    @GetMapping("/master-profiles/personal-info")
    public MasterPersonalInfoResDto getPersonalInfo() {
        return masterProfileService.getPersonalInfo();
    }

    /*************** ADMIN START **********************/

    @GetMapping("/admin/master-profiles")
    @ResponseStatus(HttpStatus.OK)
    public Page<MasterInfoForAdminResDto> getAllForAdmin(
            @RequestParam(required = false) UUID cityId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortField,
            @RequestParam(defaultValue = "DESC") String sortDirection) {

        return masterProfileService.getAllForAdmin(cityId, page, size, sortField, sortDirection);
    }

    @GetMapping("/admin/master-profiles/{masterId}")
    @ResponseStatus(HttpStatus.OK)
    public MasterForAdminResDto getByIdForAdmin(@PathVariable UUID masterId) {
        return masterProfileService.getByIdForAdmin(masterId);
    }

    @DeleteMapping("/admin/master-profiles/{masterId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteByIdForAdmin(@PathVariable UUID masterId) {
        masterProfileService.deleteByIdForAdmin(masterId);
    }
}
