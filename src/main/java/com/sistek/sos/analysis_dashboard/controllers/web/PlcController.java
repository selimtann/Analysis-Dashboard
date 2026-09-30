package com.sistek.sos.analysis_dashboard.controllers.web;

import com.sistek.sos.analysis_dashboard.projections.PlcStatusProjection;
import com.sistek.sos.analysis_dashboard.services.PlcInfoService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Controller
public class PlcController {

    private final PlcInfoService plcInfoService;

    public PlcController(
            PlcInfoService plcInfoService
    ) {
        this.plcInfoService = plcInfoService;
    }

    // Son durumlariyla tum PLC'leri getirir ve admin eylemlerinin gorunurlugunu Model uzerinden belirler.
    @GetMapping("/plcs")
    public String plcListPage(
            Model model,
            Authentication authentication
    ) {
        List<PlcStatusProjection> plcList =
                plcInfoService
                        .getAllPlcsWithLatestStatus();

        boolean isAdmin =
                authentication != null
                        && authentication
                        .getAuthorities()
                        .stream()
                        .anyMatch(authority ->
                                authority
                                        .getAuthority()
                                        .equals("ROLE_ADMIN")
                        );

        model.addAttribute(
                "plcList",
                plcList
        );

        model.addAttribute(
                "plcCount",
                plcList.size()
        );

        model.addAttribute(
                "isAdmin",
                isAdmin
        );

        return "plc-list";
    }
}
