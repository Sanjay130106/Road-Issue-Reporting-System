package com.roadissue.controller;

import com.roadissue.service.IssueService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Administrator report list, filters and status updates. */
@Controller
@RequestMapping("/admin")
public class AdminController {

    private final IssueService issueService;

    public AdminController(IssueService issueService) {
        this.issueService = issueService;
    }

    @GetMapping("/dashboard")
    public String dashboard(
            @RequestParam(name = "status", required = false, defaultValue = "") String status,
            @RequestParam(name = "area", required = false, defaultValue = "") String area,
            Model model) {
        model.addAttribute("selectedStatus", status);
        model.addAttribute("selectedArea", area);
        try {
            model.addAttribute("issues", issueService.findForAdmin(status, area));
        } catch (IllegalArgumentException exception) {
            model.addAttribute("issues", java.util.List.of());
            model.addAttribute("errorMessage", exception.getMessage());
        }
        model.addAttribute("statuses", IssueService.ALLOWED_STATUSES);
        return "admin-dashboard";
    }

    @PostMapping("/issues/{issueId}/status")
    public String updateStatus(
            @PathVariable Integer issueId,
            @RequestParam("status") String status,
            RedirectAttributes redirectAttributes) {
        try {
            issueService.updateStatus(issueId, status);
            redirectAttributes.addFlashAttribute("successMessage", "Status updated.");
        } catch (IllegalArgumentException | com.roadissue.exception.NotFoundException exception) {
            redirectAttributes.addFlashAttribute("errorMessage", exception.getMessage());
        }
        return "redirect:/admin/dashboard";
    }
}
