package com.enotes.api.util;

import com.enotes.api.handler.GenericResponse;
import org.apache.commons.io.FilenameUtils;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.ObjectUtils;

public class CommonUtil {
    public static ResponseEntity<?> createBuildResponse(Object data, HttpStatus status){
        GenericResponse response = GenericResponse.builder()
                .data(data)
                .responseStatus(status)
                .status("Success")
                .message("Success")
                .build();
        return response.create();
    }

    public static ResponseEntity<?> createBuildResponseMessage (String message, HttpStatus status){
        GenericResponse response = GenericResponse.builder()
                .responseStatus(status)
                .status("Success")
                .message(message)
                .build();
        return response.create();
    }

    public static ResponseEntity<?> createErrorResponse (Object data, HttpStatus status){
        GenericResponse response = GenericResponse.builder()
                .data(data)
                .responseStatus(status)
                .status("Failed")
                .message("Failed")
                .build();
        return response.create();
    }

    public static ResponseEntity<?> createErrorResponseMessage (String message, HttpStatus status){
        GenericResponse response = GenericResponse.builder()
                .responseStatus(status)
                .status("Failed")
                .message(message)
                .build();
        return response.create();
    }

    public static String getContentType(String originalFileName) {
        String extension = FilenameUtils.getExtension(originalFileName); // java_programing.pdf

        switch (extension) {
            case "pdf":
                return "application/pdf";
            case "xlsx":
                return "application/vnd.openxmlformats-officedocument.spreadsheettml.sheet";
            case "txt":
                return "text/plan";
            case "png":
                return "image/png";
            case "jpeg":
                return "image/jpeg";
            default:
                return "application/octet-stream";
        }
    }
}
