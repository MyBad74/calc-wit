package newjoiners.rest.http;

import org.slf4j.MDC;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import jakarta.servlet.http.HttpServletResponse;
import java.util.Map;

import newjoiners.rest.kafka.RequestIdFilter;

@RestControllerAdvice
public class GlobalExceptionHandler {

  @ExceptionHandler(IllegalArgumentException.class)
  public ResponseEntity<Map<String,String>> handleBadRequest(IllegalArgumentException ex,
                                                             HttpServletResponse resp) {
    // propaga sempre o X-Request-ID na resposta de erro
    String reqId = MDC.get(RequestIdFilter.MDC_KEY);
    if (reqId != null && !reqId.isBlank()) {
      resp.setHeader(RequestIdFilter.HDR_REQID, reqId);
    }
    return ResponseEntity.status(HttpStatus.BAD_REQUEST)
        .body(Map.of("error", ex.getMessage() != null ? ex.getMessage() : "Bad request"));
  }

  @ExceptionHandler(Exception.class)
  public ResponseEntity<Map<String,String>> handleGeneric(Exception ex,
                                                          HttpServletResponse resp) {
    String reqId = MDC.get(RequestIdFilter.MDC_KEY);
    if (reqId != null && !reqId.isBlank()) {
      resp.setHeader(RequestIdFilter.HDR_REQID, reqId);
    }
    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
        .body(Map.of("error", "Internal error"));
  }
}
