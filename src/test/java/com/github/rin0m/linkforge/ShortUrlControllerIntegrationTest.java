package com.github.rin0m.linkforge;

import com.github.rin0m.linkforge.model.ShortUrl;
import com.github.rin0m.linkforge.service.ShortUrlService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class ShortUrlControllerIntegrationTest {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private ShortUrlService shortUrlService;

	@Test
	void createShortUrl_withValidUrl_returns201() throws Exception {
		mockMvc.perform(post("/api/urls")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
                                {"originalUrl": "https://github.com/Rin0m/LinkForge"}
                                """))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.shortCode").isNotEmpty())
				.andExpect(jsonPath("$.shortUrl").isNotEmpty())
				.andExpect(jsonPath("$.originalUrl").value("https://github.com/Rin0m/LinkForge"))
				.andExpect(jsonPath("$.clickCount").value(0));
	}

	@Test
	void createShortUrl_withInvalidUrl_returns400() throws Exception {
		mockMvc.perform(post("/api/urls")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
                                {"originalUrl": "not-a-valid-url"}
                                """))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.status").value(400))
				.andExpect(jsonPath("$.message").value("Validation failed"))
				.andExpect(jsonPath("$.fieldErrors.originalUrl").isNotEmpty());
	}

	@Test
	void redirect_withExistingCode_returns302AndIncrementsClickCount() throws Exception {
		ShortUrl created = shortUrlService.createShortUrl("https://spring.io");

		mockMvc.perform(get("/{code}", created.getShortCode()))
				.andExpect(status().isFound())
				.andExpect(header().string("Location", "https://spring.io"));

		mockMvc.perform(get("/api/urls/{code}", created.getShortCode()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.clickCount").value(1));
	}

	@Test
	void getStats_withUnknownCode_returns404() throws Exception {
		mockMvc.perform(get("/api/urls/unknown99"))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.status").value(404))
				.andExpect(jsonPath("$.error").value("Not Found"));
	}
}