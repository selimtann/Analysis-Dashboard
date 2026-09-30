package com.sistek.sos.analysis_dashboard.controllers.web;

import com.sistek.sos.analysis_dashboard.dto.PlcCreateDto;
import com.sistek.sos.analysis_dashboard.dto.PlcUpdateDto;
import com.sistek.sos.analysis_dashboard.entities.PlcInfo;
import com.sistek.sos.analysis_dashboard.exception.InvalidParameterException;
import com.sistek.sos.analysis_dashboard.exception.ResourceNotFoundException;
import com.sistek.sos.analysis_dashboard.projections.PlcStatusProjection;
import com.sistek.sos.analysis_dashboard.services.PlcInfoService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/admin/plcs")
public class AdminPlcController {

    private final PlcInfoService plcInfoService;

    public AdminPlcController(
            PlcInfoService plcInfoService
    ) {
        this.plcInfoService = plcInfoService;
    }

    /*
     * Admin PLC yönetim listesini ortak PLC şablonuyla açar.
     */
    @GetMapping
    public String plcManagementPage(
            Model model
    ) {
        List<PlcStatusProjection> plcList =
                plcInfoService
                        .getAllPlcsWithLatestStatus();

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
                true
        );

        return "plc-list";
    }

    /*
     * Yeni PLC oluşturma formunu açar.
     */
    @GetMapping("/new")
    public String plcCreatePage(
            Model model
    ) {
        if (!model.containsAttribute(
                "plcCreateDto"
        )) {
            model.addAttribute(
                    "plcCreateDto",
                    new PlcCreateDto()
            );
        }

        return "admin/plc-create";
    }

    /*
     * Yeni PLC kaydını oluşturur.
     */
    @PostMapping
    public String createPlc(
            @Valid
            @ModelAttribute("plcCreateDto")
            PlcCreateDto plcCreateDto,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            return "admin/plc-create";
        }

        try {
            PlcInfo createdPlc =
                    plcInfoService.createPlc(
                            plcCreateDto
                    );

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "PLC başarıyla oluşturuldu: "
                            + createdPlc.getPlcId()
            );

            return "redirect:/admin/plcs";
        } catch (InvalidParameterException exception) {
            bindingResult.reject(
                    "plc.create.failed",
                    exception.getMessage()
            );

            return "admin/plc-create";
        }
    }

    /*
     * Mevcut PLC güncelleme formunu açar.
     */
    @GetMapping("/{plcId}/edit")
    public String plcEditPage(
            @PathVariable
            String plcId,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        PlcInfo plcInfo =
                plcInfoService.getPlcInfoById(
                        plcId
                );

        if (plcInfo == null) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Güncellenecek PLC bulunamadı: "
                            + plcId
            );

            return "redirect:/admin/plcs";
        }

        if (!model.containsAttribute(
                "plcUpdateDto"
        )) {
            model.addAttribute(
                    "plcUpdateDto",
                    new PlcUpdateDto(
                            plcInfo.getPlcIp(),
                            plcInfo.getStatus()
                    )
            );
        }

        model.addAttribute(
                "plcId",
                plcInfo.getPlcId()
        );

        return "admin/plc-edit";
    }

    /*
     * Mevcut PLC'nin IP adresini ve durumunu günceller.
     */
    @PostMapping("/{plcId}/edit")
    public String updatePlc(
            @PathVariable
            String plcId,
            @Valid
            @ModelAttribute("plcUpdateDto")
            PlcUpdateDto plcUpdateDto,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            model.addAttribute(
                    "plcId",
                    plcId
            );

            return "admin/plc-edit";
        }

        try {
            PlcInfo updatedPlc =
                    plcInfoService.updatePlc(
                            plcId,
                            plcUpdateDto
                    );

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "PLC başarıyla güncellendi: "
                            + updatedPlc.getPlcId()
            );

            return "redirect:/admin/plcs";
        } catch (
                InvalidParameterException
                | ResourceNotFoundException exception
        ) {
            bindingResult.reject(
                    "plc.update.failed",
                    exception.getMessage()
            );

            model.addAttribute(
                    "plcId",
                    plcId
            );

            return "admin/plc-edit";
        }
    }
}