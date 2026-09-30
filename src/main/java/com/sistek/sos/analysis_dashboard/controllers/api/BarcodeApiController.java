package com.sistek.sos.analysis_dashboard.controllers.api;

import com.sistek.sos.analysis_dashboard.dto.ApiResponse;
import com.sistek.sos.analysis_dashboard.dto.BarcodeDataDto;
import com.sistek.sos.analysis_dashboard.dto.PagedResponseDto;
import com.sistek.sos.analysis_dashboard.projections.BarcodeDetailProjection;
import com.sistek.sos.analysis_dashboard.services.LineInfoService;
import com.sistek.sos.analysis_dashboard.util.ApiValidation;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/barcodes")
public class BarcodeApiController {

    private final LineInfoService lineInfoService;

    public BarcodeApiController(
            LineInfoService lineInfoService
    ) {
        this.lineInfoService = lineInfoService;
    }

    // Barkodlari arama, durum ve line filtreleriyle sayfali olarak sorgular.
    @GetMapping
    public ResponseEntity<
            ApiResponse<PagedResponseDto<BarcodeDataDto>>
            > getBarcodes(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String lineId
    ) {
        ApiValidation.validatePagination(
                page,
                size
        );

        Pageable pageable = PageRequest.of(
                page,
                size
        );

        Page<BarcodeDetailProjection> barcodePage =
                lineInfoService.getFilteredBarcodes(
                        search,
                        status,
                        lineId,
                        pageable
                );

        PagedResponseDto<BarcodeDataDto> response =
                PagedResponseDto.fromPage(
                        barcodePage,
                        BarcodeDataDto::fromProjection
                );

        return ResponseEntity.ok(
                ApiResponse.success(response)
        );
    }
}
