package newjoiners.rest.kafka;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.MDC;
import org.slf4j.Logger; import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.UUID;

@Component
public class RequestIdFilter extends OncePerRequestFilter {
  public static final String HDR_REQID = "X-Request-ID";
  public static final String MDC_KEY   = "requestId";
  private static final Logger log = LoggerFactory.getLogger(RequestIdFilter.class);

  @Override
  protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
      throws ServletException, IOException {
    String reqId = request.getHeader(HDR_REQID);
    if (reqId == null || reqId.isBlank()) reqId = UUID.randomUUID().toString();

    try (MDC.MDCCloseable c = MDC.putCloseable(MDC_KEY, reqId)) {
      response.setHeader(HDR_REQID, reqId); // devolve sempre o header na resposta
      chain.doFilter(request, response);
    } finally {
      MDC.clear();
    }
  }
}
