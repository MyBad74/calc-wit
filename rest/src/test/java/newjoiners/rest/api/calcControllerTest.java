package newjoiners.rest.api;

import newjoiners.rest.http.GlobalExceptionHandler;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CalcController.class)
@Import(GlobalExceptionHandler.class)
@AutoConfigureMockMvc(addFilters = false)
class CalcControllerTest {
  @Autowired MockMvc mvc;

  @Test void sum_ok() throws Exception {
    mvc.perform(get("/sum").param("a","1").param("b","2"))
      .andExpect(status().isOk())
      .andExpect(jsonPath("$.result").value("3"));
  }

  @Test void divide_by_zero_400() throws Exception {
    mvc.perform(get("/divide").param("a","1").param("b","0"))
      .andExpect(status().isBadRequest())
      .andExpect(jsonPath("$.error").exists());
  }
}