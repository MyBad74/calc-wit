package newjoiners.rest.kafka;

import com.fasterxml.jackson.databind.ObjectMapper;
import newjoiners.rest.dto.CalcRequest;
import newjoiners.rest.dto.CalcResponse;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.common.header.internals.RecordHeader;
import org.slf4j.Logger; import org.slf4j.LoggerFactory; import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.*;

@Service
public class KafkaGateway {
  private static final Logger log = LoggerFactory.getLogger(KafkaGateway.class);

  private static final String HDR_REQID = "X-Request-ID";
  private static final String MDC_KEY   = "requestId";

  private final KafkaTemplate<String, String> kafka;
  private final ObjectMapper json = new ObjectMapper();
  private final Map<String, CompletableFuture<CalcResponse>> pending = new ConcurrentHashMap<>();

  @Value("${app.topics.requests:calc.requests}")  private String reqTopic;
  @Value("${app.topics.responses:calc.responses}") private String respTopic;
  @Value("${app.reply-timeout-ms:3000}")           private long timeoutMs;

  public KafkaGateway(KafkaTemplate<String, String> kafka) {
    this.kafka = kafka;
  }

  public CalcResponse compute(String op, String a, String b, String requestId) {
    // Request-ID: header -> MDC -> null
    String reqId = (requestId != null && !requestId.isBlank()) ? requestId : MDC.get(MDC_KEY);

    // correlation id interno para Kafka request/reply
    String corrId = UUID.randomUUID().toString();
    CalcRequest req = new CalcRequest(corrId, op, a, b);

    CompletableFuture<CalcResponse> future = new CompletableFuture<>();
    pending.put(corrId, future);

    try (MDC.MDCCloseable c = (reqId != null && !reqId.isBlank()) ? MDC.putCloseable(MDC_KEY, reqId) : null) {
      String payload = json.writeValueAsString(req);
      ProducerRecord<String,String> rec = new ProducerRecord<>(reqTopic, corrId, payload);

      if (reqId != null && !reqId.isBlank()) {
        rec.headers().add(new RecordHeader(HDR_REQID, reqId.getBytes(StandardCharsets.UTF_8)));
      }

      kafka.send(rec);
      log.info("Kafka -> sent corrId={} reqId={} op={} a={} b={}", corrId, reqId, op, a, b);

      return future.get(timeoutMs, TimeUnit.MILLISECONDS);
    } catch (TimeoutException te) {
      throw new RuntimeException("Upstream timeout");
    } catch (Exception e) {
      throw new RuntimeException(e.getMessage(), e);
    } finally {
      pending.remove(corrId);
    }
  }

  @KafkaListener(topics = "${app.topics.responses:calc.responses}", groupId = "rest-gateway")
  public void onResponse(ConsumerRecord<String,String> rec) throws Exception {
    String reqId = null;
    var header = rec.headers().lastHeader(HDR_REQID);
    if (header != null) reqId = new String(header.value(), StandardCharsets.UTF_8);

    try (MDC.MDCCloseable c = (reqId != null && !reqId.isBlank()) ? MDC.putCloseable(MDC_KEY, reqId) : null) {
      CalcResponse resp = json.readValue(rec.value(), CalcResponse.class);
      log.info("Kafka <- received corrId={} reqId={} result={} error={}", resp.id(), reqId, resp.result(), resp.error());

      var fut = pending.get(resp.id());
      if (fut != null) {
        fut.complete(resp);
      } else {
        log.warn("No pending future for corrId={}, dropping response", resp.id());
      }
    }
  }
}
