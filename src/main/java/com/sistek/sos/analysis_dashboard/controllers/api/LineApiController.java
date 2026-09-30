package com.sistek.sos.analysis_dashboard.controllers.api;

import com.sistek.sos.analysis_dashboard.dto.ApiResponse;
import com.sistek.sos.analysis_dashboard.dto.BarcodeDataDto;
import com.sistek.sos.analysis_dashboard.dto.LineInfoDto;
import com.sistek.sos.analysis_dashboard.dto.PagedResponseDto;
import com.sistek.sos.analysis_dashboard.exception.ResourceNotFoundException;
import com.sistek.sos.analysis_dashboard.projections.BarcodeDetailProjection;
import com.sistek.sos.analysis_dashboard.projections.LineStatusProjection;
import com.sistek.sos.analysis_dashboard.services.LineInfoService;
import com.sistek.sos.analysis_dashboard.util.ApiValidation;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/lines")
public class LineApiController {

    private final LineInfoService lineInfoService;

    public LineApiController(
            LineInfoService lineInfoService
    ) {
        this.lineInfoService = lineInfoService;
    }

    // Line listesini son durum bilgileriyle birlikte standart sayfali API cevabina donusturur.
    @GetMapping
    public ResponseEntity<
            ApiResponse<PagedResponseDto<LineInfoDto>>
            > getLines(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        ApiValidation.validatePagination(page, size);

        Pageable pageable = PageRequest.of(
                page,
                size
        );

        Page<LineStatusProjection> linePage =
                lineInfoService.getLinesPage(pageable);

        PagedResponseDto<LineInfoDto> response =
                PagedResponseDto.fromPage(
                        linePage,
                        LineInfoDto::fromProjection
                );

        return ResponseEntity.ok(
                ApiResponse.success(response)
        );
    }

    // Verilen line kimligine ait son durum bilgisini getirir; kayit yoksa HTTP 404 akisini baslatir.
    @GetMapping("/{lineId}")
    public ResponseEntity<ApiResponse<LineInfoDto>> getLineById(
            @PathVariable String lineId
    ) {
        ApiValidation.validateNotBlank(
                lineId,
                "lineId"
        );

        LineStatusProjection line =
                lineInfoService
                        .getLineWithLatestStatusById(lineId);

        if (line == null) {
            throw new ResourceNotFoundException(
                    "Line not found with id: " + lineId
            );
        }

        LineInfoDto lineDto =
                LineInfoDto.fromProjection(line);

        return ResponseEntity.ok(
                ApiResponse.success(lineDto)
        );
    }

    // Bir line'a ait barkodlari istege bagli arama ve durum filtreleriyle sayfali dondurur.
    @GetMapping("/{lineId}/barcodes")
    public ResponseEntity<
            ApiResponse<PagedResponseDto<BarcodeDataDto>>
            > getLineBarcodes(
            @PathVariable String lineId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String status
    ) {
        ApiValidation.validateNotBlank(
                lineId,
                "lineId"
        );

        ApiValidation.validatePagination(
                page,
                size
        );

        LineStatusProjection line =
                lineInfoService
                        .getLineWithLatestStatusById(lineId);

        if (line == null) {
            throw new ResourceNotFoundException(
                    "Line not found with id: " + lineId
            );
        }

        Pageable pageable = PageRequest.of(
                page,
                size
        );

        Page<BarcodeDetailProjection> barcodePage =
                lineInfoService.getFilteredBarcodesByLineId(
                        lineId,
                        search,
                        status,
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
