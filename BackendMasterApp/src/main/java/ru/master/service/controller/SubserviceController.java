package ru.master.service.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import ru.master.service.model.dto.request.CreateSubserviceReqDto;
import ru.master.service.model.dto.response.SubserviceResDto;
import ru.master.service.service.SubserviceService;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping
@RequiredArgsConstructor
public class SubserviceController {

    private final SubserviceService subserviceService;

    @GetMapping("/service-categories/{serviceId}/subservices")
    @ResponseStatus(HttpStatus.OK)
    public List<SubserviceResDto> getVisibleByServiceId(@PathVariable UUID serviceId) {
        return subserviceService.getVisibleByServiceId(serviceId);
    }

    @GetMapping("/admin/service-categories/{serviceId}/subservices")
    @ResponseStatus(HttpStatus.OK)
    public List<SubserviceResDto> getSubservices(@PathVariable UUID serviceId) {
        return subserviceService.getAllForAdmin(serviceId);
    }

    @PostMapping("/service-categories/{serviceId}/add-subservice")
    @ResponseStatus(HttpStatus.CREATED)
    public void create(@PathVariable UUID serviceId, @RequestBody CreateSubserviceReqDto reqDto) {
        subserviceService.create(serviceId, reqDto);
    }

    @PatchMapping("/service-categories/{serviceId}/subservices/{id}/hidden")
    @ResponseStatus(HttpStatus.OK)
    public void hidden(@PathVariable UUID serviceId, @PathVariable UUID id) {
        subserviceService.changeVisibility(serviceId, id, false);
    }

    @PatchMapping("/service-categories/{serviceId}/subservices/{id}/visible")
    @ResponseStatus(HttpStatus.OK)
    public void visible(@PathVariable UUID serviceId, @PathVariable UUID id) {
        subserviceService.changeVisibility(serviceId, id, true);
    }
}
