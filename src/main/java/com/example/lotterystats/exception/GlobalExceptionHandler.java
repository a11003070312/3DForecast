package com.example.lotterystats.exception;

import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public String handleMaxSizeException(MaxUploadSizeExceededException exc, Model model) {
        model.addAttribute("message", "File too large!");
        return "index";
    }

    @ExceptionHandler(Exception.class)
    public String handleException(Exception exc, Model model) {
        model.addAttribute("message", "An error occurred: " + exc.getMessage());
        return "index";
    }
}
