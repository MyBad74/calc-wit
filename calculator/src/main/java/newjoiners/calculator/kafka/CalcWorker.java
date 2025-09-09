package newjoiners.calculator.kafka;

import com.fasterxml.jackson.databind.ObjectMapper;
import newjoiners.calculator.CalculatorService;
import newjoiners.calculator.dto.CalcRequest;
import newjoiners.calculator.dto.CalcResponse;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.common.header.Header;
import org.apache.kafka.common.header.internals.RecordHeader;
import org.slf4j.Logger; import org.slf4j.LoggerFactory; import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;

@Component
public class CalcWorker {
  private static final Logger log = LoggerFactory.getLogger(CalcWorker.class);
  private static final String HDR_REQID = "X-Request-ID";

  private final CalculatorService calc = new CalculatorService();
  private final KafkaTemplate<String, String> kafka;
  private final ObjectMapper json = new ObjectMapper();

  @Value("${app.topics.responses:calc.responses}")
  private String respTopic;

  public CalcWorker(KafkaTemplate<String, String> kafka) {
    this.kafka = kafka;
  }

  @KafkaListener(topics = "${app.topics.requests:calc.requests}", groupId = "calculator")
  public void handle(ConsumerRecord<String, String> rec) throws Exception {
    String reqId = header(rec, HDR_REQID);
    if (reqId != null) MDC.put("requestId", reqId);
    try {
      CalcRequest req = json.readValue(rec.value(), CalcRequest.class);
      log.info("Request id={} reqId={} op={} a={} b={}", req.id(), reqId, req.op(), req.a(), req.b());

      CalcResponse resp = compute(req);
      String payload = json.writeValueAsString(resp);

      ProducerRecord<String, String> out = new ProducerRecord<>(respTopic, req.id(), payload);
      out.headers().add(new RecordHeader(HDR_REQID, (reqId == null ? req.id() : reqId).getBytes(StandardCharsets.UTF_8)));
      out.headers().add(new RecordHeader(KafkaHeaders.CORRELATION_ID, req.id().getBytes(StandardCharsets.UTF_8)));

      kafka.send(out);
      log.info("Responded id={} reqId={} result={} error={}", resp.id(), reqId, resp.result(), resp.error());
    } finally {
      MDC.clear();
    }
  }

  private CalcResponse compute(CalcRequest r) {
    try {
      BigDecimal result = switch (r.op()) {
        case "sum"       -> calc.add(r.a(), r.b());
        case "subtract"  -> calc.subtract(r.a(), r.b());
        case "multiply"  -> calc.multiply(r.a(), r.b());
        case "divide"    -> calc.divide(r.a(), r.b());
        default          -> throw new IllegalArgumentException("Unknown op: " + r.op());
      };
      return new CalcResponse(r.id(), result.stripTrailingZeros().toPlainString(), null);
    } catch (IllegalArgumentException e) {
      return new CalcResponse(r.id(), null, e.getMessage());
    }
  }

  private static String header(ConsumerRecord<?,?> rec, String name) {
    Header h = rec.headers().lastHeader(name);
    return h == null ? null : new String(h.value(), StandardCharsets.UTF_8);
  }
}
