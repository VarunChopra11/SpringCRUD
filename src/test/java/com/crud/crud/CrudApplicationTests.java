package com.crud.crud;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
		"spring.mongodb.uri=mongodb://localhost:27017/crud_test",
		"spring.data.mongodb.auto-index-creation=false",
		"clerk.webhook.enabled=true",
		"clerk.webhook.secret=whsec_MfKQ9r8GKYqrTwjUPD8ILPZIo2LaLaSw",
		"clerk.jwt.issuer=https://clerk.example.test",
		"clerk.jwt.jwk-set-uri=https://clerk.example.test/.well-known/jwks.json"
})
@AutoConfigureMockMvc
class CrudApplicationTests {

	@Autowired
	private MockMvc mockMvc;

	@Test
	void contextLoads() {
	}

	@Test
	void todoEndpointsRequireAuthentication() throws Exception {
		mockMvc.perform(get("/api/todos"))
				.andExpect(status().isUnauthorized());
	}

	@Test
	void corsAllowsLocalFrontendPreflightBeforeAuthentication() throws Exception {
		mockMvc.perform(options("/api/todos")
						.header("Origin", "http://localhost:5173")
						.header("Access-Control-Request-Method", "POST")
						.header("Access-Control-Request-Headers", "authorization,content-type"))
				.andExpect(status().isOk())
				.andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:5173"))
				.andExpect(header().exists("Access-Control-Allow-Methods"));
	}

	@Test
	void swaggerDocumentationIsPublic() throws Exception {
		mockMvc.perform(get("/swagger-ui/index.html"))
				.andExpect(status().isOk());

		mockMvc.perform(get("/v3/api-docs"))
				.andExpect(status().isOk());
	}

	@Test
	void clerkWebhookEndpointIsPublicButStillProcessesSignature() throws Exception {
		mockMvc.perform(post("/api/webhooks/clerk")
						.contentType("application/json")
						.content("{}"))
				.andExpect(status().isBadRequest());
	}
}
