package com.sistek.sos.analysis_dashboard.controllers.web;

import com.sistek.sos.analysis_dashboard.entities.LineInfo;
import com.sistek.sos.analysis_dashboard.projections.BarcodeDetailProjection;
import com.sistek.sos.analysis_dashboard.projections.LineStatusProjection;
import com.sistek.sos.analysis_dashboard.services.LineInfoService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Controller
public class LineController {

    private final LineInfoService lineInfoService;

    public LineController(
            LineInfoService lineInfoService
    ) {
        this.lineInfoService = lineInfoService;
    }

    // Tum line kayitlarini son durum ve barkod sayilariyla birlikte liste sablonuna aktarir.
    @GetMapping("/lines")
    public String lineListPage(
            Model model
    ) {
        List<LineStatusProjection> lineList =
                lineInfoService
                        .getAllLinesWithLatestStatusAndBarcodeCount();

        model.addAttribute(
                "lineList",
                lineList
        );

        model.addAttribute(
                "lineCount",
                lineList.size()
        );

        return "line-list";
    }

    // Secilen line'in barkodlarini sayfali getirir; gecersiz sayfa degerlerini guvenli araliga duzeltir.
    @GetMapping("/lines/{lineId}")
    public String lineDetailPage(
            @PathVariable String lineId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size,
            Model model
    ) {
        int safePage =
                Math.max(page, 0);

        int safeSize =
                Math.max(
                        10,
                        Math.min(size, 100)
                );

        LineInfo selectedLine =
                lineInfoService.getLineInfoById(
                        lineId
                );

        if (selectedLine == null) {
            return "redirect:/lines";
        }

        Pageable pageable =
                PageRequest.of(
                        safePage,
                        safeSize
                );

        Page<BarcodeDetailProjection> barcodePage =
                lineInfoService.getBarcodesByLineId(
                        lineId,
                        pageable
                );

        if (barcodePage.getTotalPages() > 0
                && safePage >= barcodePage.getTotalPages()) {

            int lastPage =
                    barcodePage.getTotalPages() - 1;

            return "redirect:/lines/"
                    + lineId
                    + "?page="
                    + lastPage
                    + "&size="
                    + safeSize;
        }

        if (barcodePage.getTotalPages() == 0
                && safePage > 0) {

            return "redirect:/lines/"
                    + lineId
                    + "?page=0&size="
                    + safeSize;
        }

        model.addAttribute(
                "line",
                selectedLine
        );

        model.addAttribute(
                "barcodes",
                barcodePage.getContent()
        );

        model.addAttribute(
                "barcodePage",
                barcodePage
        );

        model.addAttribute(
                "currentPage",
                safePage
        );

        model.addAttribute(
                "pageSize",
                safeSize
        );

        model.addAttribute(
                "totalPages",
                barcodePage.getTotalPages()
        );

        model.addAttribute(
                "totalItems",
                barcodePage.getTotalElements()
        );

        return "line-detail";
    }
}
