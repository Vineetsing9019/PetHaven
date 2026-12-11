package com.itvedant.pethaven;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.view.RedirectView;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;

/** Swagger UI settings: the API uses HTTP Basic login, so the "Authorize" button asks for email and password. */
@Configuration
public class OpenApiConfig {

	@Bean
	public OpenAPI petHavenApi() {
		return new OpenAPI()
				.info(new Info().title("PetHaven API")
						.description("Animal shelter adoption API. Click Authorize and log in with "
								+ "admin@pethaven.com / admin@123 (ADMIN) or demo@pethaven.com / demo@123 (USER).")
						.version("1.0"))
				.components(new Components().addSecuritySchemes("basic",
						new SecurityScheme().type(SecurityScheme.Type.HTTP).scheme("basic")))
				.addSecurityItem(new SecurityRequirement().addList("basic"));
	}

	/** Opening the site root shows the API documentation. */
	@RestController
	static class Home {
		@GetMapping("/")
		public RedirectView home() {
			return new RedirectView("/swagger-ui.html");
		}
	}
}
