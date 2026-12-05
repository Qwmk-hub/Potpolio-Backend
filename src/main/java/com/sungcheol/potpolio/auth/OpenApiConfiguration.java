package com.sungcheol.potpolio.auth;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfiguration {
    @Bean
    OpenAPI portfolioOpenApi() {
        return new OpenAPI()
                .info(new Info().title("Potpolio API").version("0.1.0")
                        .description("Google 로그인 및 JWT 인증 API. Authorize에는 로그인 응답의 accessToken을 입력합니다."))
                .components(new Components().addSecuritySchemes("bearerAuth", new SecurityScheme()
                        .type(SecurityScheme.Type.HTTP).scheme("bearer").bearerFormat("JWT")
                        .description("우리 서비스의 accessToken만 입력하세요. Bearer 접두사는 자동으로 추가됩니다.")));
    }
}
