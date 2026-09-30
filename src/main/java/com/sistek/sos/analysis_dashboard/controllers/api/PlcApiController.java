package com.sistek.sos.analysis_dashboard.controllers.api;

import com.sistek.sos.analysis_dashboard.dto.ApiResponse;
import com.sistek.sos.analysis_dashboard.dto.PagedResponseDto;
import com.sistek.sos.analysis_dashboard.dto.PlcCreateDto;
import com.sistek.sos.analysis_dashboard.dto.PlcInfoDto;
import com.sistek.sos.analysis_dashboard.dto.PlcUpdateDto;
import com.sistek.sos.analysis_dashboard.entities.PlcInfo;
import com.sistek.sos.analysis_dashboard.exception.ResourceNotFoundException;
import com.sistek.sos.analysis_dashboard.projections.PlcStatusProjection;
import com.sistek.sos.analysis_dashboard.services.PlcInfoService;
import com.sistek.sos.analysis_dashboard.util.ApiValidation;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/plcs")
public class PlcApiController {

    private final PlcInfoService plcInfoService;

    public PlcApiController(
            PlcInfoService plcInfoService
    ) {
        this.plcInfoService = plcInfoService;
    }

    /*
     * Yeni PLC oluşturur.
     *
     * SecurityConfig nedeniyle bu endpoint yalnızca
     * ADMIN rolü tarafından kullanılabilir.
     */
    @PostMapping
    public ResponseEntity<ApiResponse<PlcInfoDto>> createPlc(
            @Valid
            @RequestBody
            PlcCreateDto plcCreateDto
    ) {
        PlcInfo createdPlc =
                plcInfoService.createPlc(
                        plcCreateDto
                );

        PlcInfoDto response =
                PlcInfoDto.fromEntity(
                        createdPlc
                );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(
                        ApiResponse.success(response)
                );
    }

    /*
     * Var olan PLC'nin IP adresini ve durumunu günceller.
     *
     * SecurityConfig nedeniyle bu endpoint yalnızca
     * ADMIN rolü tarafından kullanılabilir.
     */
    @PutMapping("/{plcId}")
    public ResponseEntity<ApiResponse<PlcInfoDto>> updatePlc(
            @PathVariable String plcId,
            @Valid
            @RequestBody
            PlcUpdateDto plcUpdateDto
    ) {
        ApiValidation.validateNotBlank(
                plcId,
                "plcId"
        );

        PlcInfo updatedPlc =
                plcInfoService.updatePlc(
                        plcId,
                        plcUpdateDto
                );

        PlcInfoDto response =
                PlcInfoDto.fromEntity(
                        updatedPlc
                );

        return ResponseEntity.ok(
                ApiResponse.success(response)
        );
    }

    // PLC listesini son durum projection'larindan DTO'lara cevirerek sayfali dondurur.
    @GetMapping
    public ResponseEntity<
            ApiResponse<PagedResponseDto<PlcInfoDto>>
            > getPlcs(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        ApiValidation.validatePagination(
                page,
                size
        );

        Pageable pageable = PageRequest.of(
                page,
                size
        );

        Page<PlcStatusProjection> plcPage =
                plcInfoService.getPlcsPage(pageable);

        PagedResponseDto<PlcInfoDto> response =
                PagedResponseDto.fromPage(
                        plcPage,
                        PlcInfoDto::fromProjection
                );

        return ResponseEntity.ok(
                ApiResponse.success(response)
        );
    }

    // Tek bir PLC'nin loglardan hesaplanan en guncel durumunu getirir; bulunamazsa HTTP 404 uretir.
    @GetMapping("/{plcId}")
    public ResponseEntity<ApiResponse<PlcInfoDto>> getPlcById(
            @PathVariable String plcId
    ) {
        ApiValidation.validateNotBlank(
                plcId,
                "plcId"
        );

        PlcStatusProjection plc =
                plcInfoService
                        .getPlcWithLatestStatusById(plcId);

        if (plc == null) {
            throw new ResourceNotFoundException(
                    "PLC not found with id: " + plcId
            );
        }

        PlcInfoDto plcDto =
                PlcInfoDto.fromProjection(plc);

        return ResponseEntity.ok(
                ApiResponse.success(plcDto)
        );
    }
}
