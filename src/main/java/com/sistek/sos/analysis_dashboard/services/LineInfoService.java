package com.sistek.sos.analysis_dashboard.services;

import com.sistek.sos.analysis_dashboard.entities.LineInfo;
import com.sistek.sos.analysis_dashboard.projections.BarcodeDetailProjection;
import com.sistek.sos.analysis_dashboard.projections.LineBarcodeCountProjection;
import com.sistek.sos.analysis_dashboard.projections.LineStatusProjection;
import com.sistek.sos.analysis_dashboard.repositories.LineInfoRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

@Service
public class LineInfoService {

    private final LineInfoRepository lineInfoRepository;

    public LineInfoService(
            LineInfoRepository lineInfoRepository
    ) {
        this.lineInfoRepository = lineInfoRepository;
    }

    // line_info tablosundaki tum temel line entity'lerini getirir.
    public List<LineInfo> getAllLineInfo() {
        return lineInfoRepository.findAll();
    }

    // Line kimligiyle temel entity'yi arar; bulunamayan kayit icin null dondurur.
    public LineInfo getLineInfoById(
            String lineId
    ) {
        return lineInfoRepository
                .findById(lineId)
                .orElse(null);
    }

    // line_info tablosundaki toplam line sayisini dondurur.
    public long getLineCount() {
        return lineInfoRepository.count();
    }

    // Her line icin toplam barkod sayisini projection olarak getirir.
    public List<LineBarcodeCountProjection>
    getLineBarcodeCounts() {

        return lineInfoRepository
                .findLineBarcodeCounts();
    }

    // Line listesini en yeni durum ve barkod sayisiyla zenginlestirilmis olarak getirir.
    public List<LineStatusProjection>
    getAllLinesWithLatestStatusAndBarcodeCount() {

        return lineInfoRepository
                .findAllWithLatestStatusAndBarcodeCount();
    }

    // Tek bir line'a ait barkodlari veritabani seviyesinde sayfali olarak getirir.
    public Page<BarcodeDetailProjection> getBarcodesByLineId(
            String lineId,
            Pageable pageable
    ) {
        return lineInfoRepository.findBarcodesByLineId(
                lineId,
                pageable
        );
    }

    // Tum line projection'larini alir ve istenen sayfayi bellekte olusturur.
    public Page<LineStatusProjection> getLinesPage(
            Pageable pageable
    ) {
        List<LineStatusProjection> allLines =
                getAllLinesWithLatestStatusAndBarcodeCount();

        int start = (int) Math.min(
                pageable.getOffset(),
                allLines.size()
        );

        int end = Math.min(
                start + pageable.getPageSize(),
                allLines.size()
        );

        List<LineStatusProjection> pageContent =
                allLines.subList(start, end);

        return new PageImpl<>(
                pageContent,
                pageable,
                allLines.size()
        );
    }

    // Son durum listesinden verilen line kimligine ait projection'i bulur.
    public LineStatusProjection getLineWithLatestStatusById(
            String lineId
    ) {
        return getAllLinesWithLatestStatusAndBarcodeCount()
                .stream()
                .filter(line ->
                        line.getLineId().equals(lineId)
                )
                .findFirst()
                .orElse(null);
    }

    // Bir line'in tum barkodlarini alip arama ve durum filtrelerini uygulayarak bellekte sayfalar.
    public Page<BarcodeDetailProjection>
    getFilteredBarcodesByLineId(
            String lineId,
            String search,
            String status,
            Pageable pageable
    ) {
        Page<BarcodeDetailProjection> allBarcodePage =
                lineInfoRepository.findBarcodesByLineId(
                        lineId,
                        Pageable.unpaged()
                );

        String normalizedSearch =
                search == null
                        ? ""
                        : search
                        .trim()
                        .toLowerCase(Locale.ROOT);

        String normalizedStatus =
                status == null
                        ? ""
                        : status.trim();

        List<BarcodeDetailProjection> filteredBarcodes =
                allBarcodePage
                        .getContent()
                        .stream()
                        .filter(barcode ->
                                normalizedSearch.isEmpty()
                                        || (
                                        barcode.getBarcode() != null
                                                && barcode
                                                .getBarcode()
                                                .toLowerCase(Locale.ROOT)
                                                .contains(normalizedSearch)
                                )
                        )
                        .filter(barcode ->
                                normalizedStatus.isEmpty()
                                        || (
                                        barcode.getStatus() != null
                                                && barcode
                                                .getStatus()
                                                .equalsIgnoreCase(
                                                        normalizedStatus
                                                )
                                )
                        )
                        .toList();

        int start = (int) Math.min(
                pageable.getOffset(),
                filteredBarcodes.size()
        );

        int end = Math.min(
                start + pageable.getPageSize(),
                filteredBarcodes.size()
        );

        List<BarcodeDetailProjection> pageContent =
                filteredBarcodes.subList(
                        start,
                        end
                );

        return new PageImpl<>(
                pageContent,
                pageable,
                filteredBarcodes.size()
        );
    }

    // Tum line'lardaki barkodlari birlestirir; arama, durum ve line filtrelerinden sonra tarihe gore sayfalar.
    public Page<BarcodeDetailProjection> getFilteredBarcodes(
            String search,
            String status,
            String lineId,
            Pageable pageable
    ) {
        String normalizedSearch =
                search == null
                        ? ""
                        : search
                        .trim()
                        .toLowerCase(Locale.ROOT);

        String normalizedStatus =
                status == null
                        ? ""
                        : status.trim();

        String normalizedLineId =
                lineId == null
                        ? ""
                        : lineId.trim();

        List<BarcodeDetailProjection> allBarcodes =
                new ArrayList<>();

        List<LineStatusProjection> lines =
                getAllLinesWithLatestStatusAndBarcodeCount();

        for (LineStatusProjection line : lines) {

            if (!normalizedLineId.isEmpty()
                    && !line.getLineId().equals(
                    normalizedLineId
            )) {
                continue;
            }

            Page<BarcodeDetailProjection> lineBarcodes =
                    lineInfoRepository.findBarcodesByLineId(
                            line.getLineId(),
                            Pageable.unpaged()
                    );

            allBarcodes.addAll(
                    lineBarcodes.getContent()
            );
        }

        Comparator<BarcodeDetailProjection> newestFirst =
                Comparator.comparing(
                        BarcodeDetailProjection::getCreDate,
                        Comparator.nullsLast(
                                Comparator.reverseOrder()
                        )
                );

        List<BarcodeDetailProjection> filteredBarcodes =
                allBarcodes
                        .stream()
                        .filter(barcode ->
                                normalizedSearch.isEmpty()
                                        || (
                                        barcode.getBarcode() != null
                                                && barcode
                                                .getBarcode()
                                                .toLowerCase(Locale.ROOT)
                                                .contains(normalizedSearch)
                                )
                        )
                        .filter(barcode ->
                                normalizedStatus.isEmpty()
                                        || (
                                        barcode.getStatus() != null
                                                && barcode
                                                .getStatus()
                                                .equalsIgnoreCase(
                                                        normalizedStatus
                                                )
                                )
                        )
                        .sorted(newestFirst)
                        .toList();

        int start = (int) Math.min(
                pageable.getOffset(),
                filteredBarcodes.size()
        );

        int end = Math.min(
                start + pageable.getPageSize(),
                filteredBarcodes.size()
        );

        List<BarcodeDetailProjection> pageContent =
                filteredBarcodes.subList(
                        start,
                        end
                );

        return new PageImpl<>(
                pageContent,
                pageable,
                filteredBarcodes.size()
        );
    }
}
