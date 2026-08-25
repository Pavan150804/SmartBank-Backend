package com.smartbank.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.LocalDateTime;
import java.util.Map;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class ErrorResponse {

    private LocalDateTime timestamp;
    private int status;
    private String error;
    private String message;
    private String path;
    private Map<String, String> validationErrors;

    public ErrorResponse() {
    }

    public ErrorResponse(LocalDateTime timestamp, int status, String error,
                         String message, String path,
                         Map<String, String> validationErrors) {
        this.timestamp = timestamp;
        this.status = status;
        this.error = error;
        this.message = message;
        this.path = path;
        this.validationErrors = validationErrors;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public String getError() {
        return error;
    }

    public void setError(String error) {
        this.error = error;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getPath() {
        return path;
    }

    public void setPath(String path) {
        this.path = path;
    }

    public Map<String, String> getValidationErrors() {
        return validationErrors;
    }

    public void setValidationErrors(Map<String, String> validationErrors) {
        this.validationErrors = validationErrors;
    }
}

/**@JsonInclude is a Jackson annotation.

Jackson is the library Spring Boot uses to convert Java objects into JSON.

Without @JsonInclude

Suppose:

ErrorResponse error = new ErrorResponse();

error.setStatus(400);
error.setMessage("Validation Failed");
error.setValidationErrors(null);

JSON response:

{
  "timestamp": null,
  "status": 400,
  "error": null,
  "message": "Validation Failed",
  "path": null,
  "validationErrors": null
}

Notice all the null values are included.

With
@JsonInclude(JsonInclude.Include.NON_NULL)

JSON becomes:

{
  "status": 400,
  "message": "Validation Failed"
}

All fields that are null are omitted.

**/
