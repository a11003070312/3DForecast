package com.example.lotterystats.exception;

import com.example.lotterystats.model.StatsResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

@Slf4j
@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public String handleMaxSizeException(MaxUploadSizeExceededException exc, Model model) {
        log.error("File upload error: ", exc);
        model.addAttribute("message", "File too large!");
        model.addAttribute("stats", new StatsResult());
        return "index";
    }

    @ExceptionHandler(Exception.class)
    public String handleException(Exception exc, Model model) {
        log.error("Unexpected error: ", exc);
        model.addAttribute("message", "An error occurred: " + exc.getMessage());
        model.addAttribute("stats", new StatsResult());
        return "index";
    }
}
