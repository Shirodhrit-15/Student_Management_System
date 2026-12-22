package com.managertask.student_management.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.resource.NoResourceFoundException;

@ControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ModelAndView handleTypeMismatch(MethodArgumentTypeMismatchException ex) {
        log.warn("Invalid parameter value: {} = {}", ex.getName(), ex.getValue());
        return buildErrorView(
                HttpStatus.BAD_REQUEST,
                "Invalid Request",
                "One of the URL values is not in the expected format."
        );
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ModelAndView handleNotFound(NoResourceFoundException ex) {
        log.warn("Resource not found: {}", ex.getResourcePath());
        return buildErrorView(
                HttpStatus.NOT_FOUND,
                "Page Not Found",
                "The page you requested does not exist."
        );
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ModelAndView handleIllegalArgument(IllegalArgumentException ex) {
        log.warn("Invalid argument: {}", ex.getMessage());
        boolean notFound = ex.getMessage() != null
                && ex.getMessage().toLowerCase().contains("not found");
        HttpStatus status = notFound ? HttpStatus.NOT_FOUND : HttpStatus.BAD_REQUEST;
        return buildErrorView(
                status,
                notFound ? "Record Not Found" : "Invalid Request",
                ex.getMessage()
        );
    }

    @ExceptionHandler(Exception.class)
    public ModelAndView handleGeneralException(Exception ex) {
        log.error("Unhandled exception occurred", ex);
        return buildErrorView(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Something Went Wrong",
                "Something went wrong on our end. Please try again later."
        );
    }

    private ModelAndView buildErrorView(HttpStatus status, String title, String message) {
        ModelAndView mav = new ModelAndView("error");
        mav.setStatus(status);
        mav.addObject("status", status.value());
        mav.addObject("errorTitle", title);
        mav.addObject("errorMessage", message);
        return mav;
    }
}