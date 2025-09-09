package newjoiners.rest.api;

import jakarta.validation.constraints.NotBlank;
import newjoiners.rest.dto.CalcResponse;
import newjoiners.rest.kafka.KafkaGateway;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.http.*;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@Validated
public class CalcController {
  private static final Logger log = LoggerFactory.getLogger(CalcController.class);
  private final KafkaGateway gateway;

  public CalcController(KafkaGateway gateway) { this.gateway = gateway; }

  private static HttpHeaders hdrs() {
    HttpHeaders h = new HttpHeaders();
    String id = MDC.get("requestId");
    if (id != null) h.add("X-Request-ID", id);
    return h;
  }

  private ResponseEntity<Map<String, String>> ok(CalcResponse r) {
    if (r.error() != null) {
      return new ResponseEntity<>(Map.of("error", r.error()), hdrs(), HttpStatus.BAD_REQUEST);
    }
    return new ResponseEntity<>(Map.of("result", r.result()), hdrs(), HttpStatus.OK);
  }

  @GetMapping("/sum")
  public ResponseEntity<?> sum(@RequestParam("a") @NotBlank String a,
                               @RequestParam("b") @NotBlank String b,
                               @RequestHeader(value="X-Request-ID", required=false) String reqId) {
    log.info("SUM a={} b={}", a, b);
    return ok(gateway.compute("sum", a, b, reqId));
  }

  @GetMapping("/subtract")
  public ResponseEntity<?> subtract(@RequestParam("a") @NotBlank String a,
                                    @RequestParam("b") @NotBlank String b,
                                    @RequestHeader(value="X-Request-ID", required=false) String reqId) {
    log.info("SUB a={} b={}", a, b);
    return ok(gateway.compute("subtract", a, b, reqId));
  }

  @GetMapping("/multiply")
  public ResponseEntity<?> multiply(@RequestParam("a") @NotBlank String a,
                                    @RequestParam("b") @NotBlank String b,
                                    @RequestHeader(value="X-Request-ID", required=false) String reqId) {
    log.info("MUL a={} b={}", a, b);
    return ok(gateway.compute("multiply", a, b, reqId));
  }

  @GetMapping("/divide")
  public ResponseEntity<?> divide(@RequestParam("a") @NotBlank String a,
                                  @RequestParam("b") @NotBlank String b,
                                  @RequestHeader(value="X-Request-ID", required=false) String reqId) {
    log.info("DIV a={} b={}", a, b);
    return ok(gateway.compute("divide", a, b, reqId));
  }
}
