package com.sistek.sos.analysis_dashboard.services;

import com.sistek.sos.analysis_dashboard.dto.PlcCreateDto;
import com.sistek.sos.analysis_dashboard.dto.PlcUpdateDto;
import com.sistek.sos.analysis_dashboard.entities.PlcInfo;
import com.sistek.sos.analysis_dashboard.exception.InvalidParameterException;
import com.sistek.sos.analysis_dashboard.exception.ResourceNotFoundException;
import com.sistek.sos.analysis_dashboard.projections.PlcStatusProjection;
import com.sistek.sos.analysis_dashboard.repositories.PlcInfoRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

@Service
public class PlcInfoService {

    private final PlcInfoRepository plcInfoRepository;

    public PlcInfoService(
            PlcInfoRepository plcInfoRepository
    ) {
        this.plcInfoRepository = plcInfoRepository;
    }

    public List<PlcInfo> getAllPlcInfo() {
        return plcInfoRepository.findAll();
    }

    /*
     * Yeni bir PLC kaydı oluşturur.
     *
     * Bu metot REST API üzerinden yalnızca ADMIN
     * rolünün kullanacağı oluşturma işlemi içindir.
     */
    @Transactional
    public PlcInfo createPlc(
            PlcCreateDto plcCreateDto
    ) {
        if (plcCreateDto == null) {
            throw new InvalidParameterException(
                    "PLC bilgileri boş olamaz"
            );
        }

        String normalizedPlcId =
                normalizeRequiredText(
                        plcCreateDto.getPlcId(),
                        "PLC ID boş bırakılamaz"
                );

        String normalizedPlcIp =
                normalizeRequiredText(
                        plcCreateDto.getPlcIp(),
                        "PLC IP adresi boş bırakılamaz"
                );

        String normalizedStatus =
                normalizeStatus(
                        plcCreateDto.getStatus()
                );

        if (plcInfoRepository.existsById(
                normalizedPlcId
        )) {
            throw new InvalidParameterException(
                    "Bu PLC ID zaten kullanılmaktadır: "
                            + normalizedPlcId
            );
        }

        PlcInfo plcInfo = new PlcInfo();

        plcInfo.setPlcId(normalizedPlcId);
        plcInfo.setPlcIp(normalizedPlcIp);
        plcInfo.setStatus(normalizedStatus);
        plcInfo.setLastStatusDate(
                LocalDateTime.now()
        );

        return plcInfoRepository.save(plcInfo);
    }

    /*
     * Var olan PLC'nin IP adresini ve durumunu günceller.
     */
    @Transactional
    public PlcInfo updatePlc(
            String plcId,
            PlcUpdateDto plcUpdateDto
    ) {
        if (plcUpdateDto == null) {
            throw new InvalidParameterException(
                    "PLC güncelleme bilgileri boş olamaz"
            );
        }

        String normalizedPlcId =
                normalizeRequiredText(
                        plcId,
                        "PLC ID boş bırakılamaz"
                );

        PlcInfo plcInfo = plcInfoRepository
                .findById(normalizedPlcId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "PLC not found with id: "
                                        + normalizedPlcId
                        )
                );

        String normalizedPlcIp =
                normalizeRequiredText(
                        plcUpdateDto.getPlcIp(),
                        "PLC IP adresi boş bırakılamaz"
                );

        String normalizedStatus =
                normalizeStatus(
                        plcUpdateDto.getStatus()
                );

        plcInfo.setPlcIp(normalizedPlcIp);
        plcInfo.setStatus(normalizedStatus);
        plcInfo.setLastStatusDate(
                LocalDateTime.now()
        );

        return plcInfoRepository.save(plcInfo);
    }

    public PlcInfo getPlcInfoById(
            String plcId
    ) {
        return plcInfoRepository
                .findById(plcId)
                .orElse(null);
    }

    public long getPlcCount() {
        return plcInfoRepository.count();
    }

    public List<PlcStatusProjection>
    getAllPlcsWithLatestStatus() {

        return plcInfoRepository
                .findAllWithLatestStatus();
    }

    public Page<PlcStatusProjection> getPlcsPage(
            Pageable pageable
    ) {
        List<PlcStatusProjection> allPlcs =
                getAllPlcsWithLatestStatus();

        int start = (int) Math.min(
                pageable.getOffset(),
                allPlcs.size()
        );

        int end = Math.min(
                start + pageable.getPageSize(),
                allPlcs.size()
        );

        List<PlcStatusProjection> pageContent =
                allPlcs.subList(
                        start,
                        end
                );

        return new PageImpl<>(
                pageContent,
                pageable,
                allPlcs.size()
        );
    }

    public PlcStatusProjection getPlcWithLatestStatusById(
            String plcId
    ) {
        return getAllPlcsWithLatestStatus()
                .stream()
                .filter(plc ->
                        Objects.equals(
                                plc.getPlcId(),
                                plcId
                        )
                )
                .findFirst()
                .orElse(null);
    }

    private String normalizeStatus(
            String status
    ) {
        String normalizedStatus =
                normalizeRequiredText(
                        status,
                        "PLC durumu boş bırakılamaz"
                )
                        .toUpperCase(Locale.ROOT);

        if (!normalizedStatus.equals("ACTIVE")
                && !normalizedStatus.equals("PASSIVE")
                && !normalizedStatus.equals("NOCOMM")) {
            throw new InvalidParameterException(
                    "PLC durumu ACTIVE, PASSIVE veya NOCOMM olmalıdır"
            );
        }

        return normalizedStatus;
    }

    private String normalizeRequiredText(
            String value,
            String errorMessage
    ) {
        if (value == null || value.isBlank()) {
            throw new InvalidParameterException(
                    errorMessage
            );
        }

        return value.trim();
    }

}