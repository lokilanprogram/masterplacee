package ru.master.service.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.master.service.model.dto.response.ReportResDto;
import ru.master.service.service.ReportService;

@RestController
@RequiredArgsConstructor
@RequestMapping("/admin/report")
public class ReportController {

    private final ReportService reportService;

    @GetMapping
    public ReportResDto getReport() {
        return reportService.getReport();
    }
}
