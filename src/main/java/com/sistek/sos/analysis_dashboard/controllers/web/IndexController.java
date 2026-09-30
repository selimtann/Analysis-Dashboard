package com.sistek.sos.analysis_dashboard.controllers.web;

import com.sistek.sos.analysis_dashboard.services.LineInfoService;
import com.sistek.sos.analysis_dashboard.services.PlcInfoService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class IndexController {

    private final PlcInfoService plcInfoService;
    private final LineInfoService lineInfoService;

    public IndexController(
            PlcInfoService plcInfoService,
            LineInfoService lineInfoService
    ) {
        this.plcInfoService = plcInfoService;
        this.lineInfoService = lineInfoService;
    }

    // Ana sayfa icin toplam PLC ve line sayilarini Model'e ekleyip index sablonunu acar.
    @GetMapping("/")
    public String indexPage(
            Model model
    ) {
        long plcCount =
                plcInfoService.getPlcCount();

        long lineCount =
                lineInfoService.getLineCount();

        model.addAttribute(
                "plcCount",
                plcCount
        );

        model.addAttribute(
                "lineCount",
                lineCount
        );

        return "index";
    }
}
