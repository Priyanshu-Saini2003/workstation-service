package com.in2it.cats.workstation.exception;

import com.in2it.cats.workstation.model.CustomErrorResponseDTO;
import com.in2it.cats.workstation.model.ResponseDTO;
import jakarta.validation.ConstraintViolationException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.elasticsearch.ElasticsearchException;
import org.elasticsearch.ElasticsearchStatusException;
import org.elasticsearch.ResourceAlreadyExistsException;
import org.elasticsearch.client.ResponseException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.Locale;
import java.util.NoSuchElementException;

@ControllerAdvice
public class CustomExceptionHandler {

    private static final Logger LOG = LogManager.getLogger(CustomExceptionHandler.class);

    private final MessageSource messageSource;

    @Autowired
    public CustomExceptionHandler(MessageSource messageSource) {
        this.messageSource = messageSource;
    }

    @ExceptionHandler(value = CatsCustomException.class)
    public ResponseEntity<ResponseDTO> handleCatsCustomException(CatsCustomException e, Locale locale) {
        LOG.error("Handled CatsCustomException: {} || {}", e.getMessage(), e);

        String msgKey = e.getErrorMsg();
        String errorCode = e.getErrorCode();
        Object[] args = e.getArgs();
        String errorDesc = e.getCause() != null ? e.getCause().getLocalizedMessage() : null;

        if (e.getCause() instanceof ConstraintViolationException) {
            msgKey = "missing.request.body.msg";
            errorCode = HttpStatus.BAD_REQUEST.toString();
        } else if (e.getCause() instanceof DataIntegrityViolationException) {
            msgKey = "missing.request.body.msg.notexist";
            errorCode = HttpStatus.BAD_REQUEST.toString();
        } else if (e.getCause() instanceof IOException) {
            msgKey = "retrieve.error.msg";
            errorCode = HttpStatus.INTERNAL_SERVER_ERROR.toString();
        }

        return generateResponse(errorCode, messageSource.getMessage(msgKey, args, locale), errorDesc);
    }

    @ExceptionHandler(value = Exception.class)
    public ResponseEntity<ResponseDTO> handleGeneralException(Exception e, Locale locale) {
        LOG.error("Handled Exception: {} || {}", e.getMessage(), e);

        String errorCode = HttpStatus.INTERNAL_SERVER_ERROR.toString();
        String msgKey = "default.error.msg";

        if (e instanceof HttpRequestMethodNotSupportedException) {
            msgKey = "method.not.supported.msg";
            errorCode = HttpStatus.METHOD_NOT_ALLOWED.toString();
        } else if (e instanceof HttpMessageNotReadableException) {
            msgKey = "missing.request.body.msg";
            errorCode = HttpStatus.BAD_REQUEST.toString();
        } else if (e instanceof MissingServletRequestParameterException) {
            msgKey = "missing.request.param.msg";
            errorCode = HttpStatus.BAD_REQUEST.toString();
        } else if (e instanceof FileNotFoundException) {
            msgKey = "missing.request.file.msg";
            errorCode = HttpStatus.BAD_REQUEST.toString();
        } else if (e instanceof ConstraintViolationException) {
            msgKey = "missing.request.body.msg";
            errorCode = HttpStatus.BAD_REQUEST.toString();
        } else if (e instanceof NoSuchElementException) {
            msgKey = "core.element.error";
            errorCode = HttpStatus.NOT_FOUND.toString();
        }  else if (e instanceof ElasticsearchException) {
            errorCode = HttpStatus.BAD_REQUEST.toString();
            msgKey = "missing.request.body.msg.notexist";
        } else if (e instanceof ElasticsearchStatusException) {
            errorCode = HttpStatus.BAD_REQUEST.toString();
            msgKey = "missing.request.body.msg.notexist";
        } else if (e instanceof DataIntegrityViolationException) {
            errorCode = HttpStatus.BAD_REQUEST.toString();
            msgKey = "missing.request.body.msg.notexist";
        } else if (e instanceof ResourceAlreadyExistsException) {
            errorCode = HttpStatus.PARTIAL_CONTENT.toString();
            msgKey = "already.used.data";
        } else if (e instanceof CatsResponseNotFoundException) {
            errorCode = HttpStatus.NOT_FOUND.toString();
            msgKey = "response.not.found";
        } else if (e instanceof IOException) {
            errorCode = HttpStatus.BAD_REQUEST.toString();
            msgKey = "retrieve.error.mssg";
        } else if (e instanceof ResponseException) {
            errorCode = HttpStatus.BAD_REQUEST.toString();
            msgKey = "iterate.response.index";
        }
        
        
        

        return generateResponse(errorCode, messageSource.getMessage(msgKey, null, locale), e.getLocalizedMessage());
    }

    private ResponseEntity<ResponseDTO> generateResponse(String errorCode, String errorMsg, String errorDesc) {
        HttpStatus status = getHttpStatusFromCode(errorCode);
        ResponseDTO response = new ResponseDTO(false, null, new CustomErrorResponseDTO(errorCode, errorMsg, errorDesc));
        return ResponseEntity.status(status).body(response);
    }

    private HttpStatus getHttpStatusFromCode(String errorCode) {
        try {
            int code = Integer.parseInt(errorCode.split(" ")[0]);
            return HttpStatus.valueOf(code);
        } catch (IllegalArgumentException e) {
            LOG.error("Invalid error code format: {}. Returning internal server error.", errorCode, e);
            return HttpStatus.INTERNAL_SERVER_ERROR;
        }
    }
}
