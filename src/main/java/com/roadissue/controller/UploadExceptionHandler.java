package com.roadissue.controller;

import com.roadissue.dto.IssueRequest;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.ui.Model;

/** Returns a friendly form message when the servlet upload limit is exceeded. */
@ControllerAdvice
public class UploadExceptionHandler {

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public String uploadTooLarge(Model model) {
        model.addAttribute("issueRequest", new IssueRequest());
        model.addAttribute("errorMessage", "Photo and form data must fit within the 10 MB upload limit.");
        return "report-issue";
    }
}
