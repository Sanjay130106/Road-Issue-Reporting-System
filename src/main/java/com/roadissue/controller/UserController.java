package com.roadissue.controller;

import com.roadissue.dto.IssueRequest;
import com.roadissue.service.FileStorageService;
import com.roadissue.service.IssueService;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** User-facing issue dashboard, report form and protected photo route. */
@Controller
public class UserController {

    private final IssueService issueService;

    public UserController(IssueService issueService) {
        this.issueService = issueService;
    }

    @GetMapping("/")
    public String home(Authentication authentication) {
        if (authentication == null || authentication.getAuthorities().stream()
                .noneMatch(authority -> authority.getAuthority().startsWith("ROLE_"))) {
            return "redirect:/login";
        }
        boolean administrator = authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMIN"));
        return administrator ? "redirect:/admin/dashboard" : "redirect:/dashboard";
    }

    @GetMapping("/dashboard")
    public String dashboard(Authentication authentication, Model model) {
        model.addAttribute("issues", issueService.findForUser(authentication.getName()));
        return "user-dashboard";
    }

    @GetMapping("/report")
    public String reportPage(Model model) {
        model.addAttribute("issueRequest", new IssueRequest());
        return "report-issue";
    }

    @PostMapping("/report")
    public String submitReport(
            @ModelAttribute("issueRequest") IssueRequest request,
            @RequestParam(name = "photo", required = false) MultipartFile photo,
            Authentication authentication,
            Model model,
            RedirectAttributes redirectAttributes) {
        try {
            issueService.submit(authentication.getName(), request, photo);
            redirectAttributes.addFlashAttribute("successMessage", "Issue reported successfully.");
            return "redirect:/dashboard";
        } catch (IllegalArgumentException exception) {
            model.addAttribute("errorMessage", exception.getMessage());
            return "report-issue";
        } catch (IllegalStateException exception) {
            model.addAttribute("errorMessage", "The photo could not be stored. Please try again.");
            return "report-issue";
        }
    }

    @GetMapping("/uploads/{filename:.+}")
    public ResponseEntity<?> uploadedPhoto(@PathVariable String filename, Authentication authentication) {
        boolean administrator = authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMIN"));
        FileStorageService.StoredImage photo = issueService.loadPhoto(
                filename, authentication.getName(), administrator);
        return ResponseEntity.ok()
                .contentType(photo.mediaType())
                .cacheControl(CacheControl.noCache().cachePrivate())
                .header("X-Content-Type-Options", "nosniff")
                .body(photo.resource());
    }
}
