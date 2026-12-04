package com.med.usersapi.infrastructure.config;

import com.med.usersapi.application.port.in.AuthenticateUseCase;
import com.med.usersapi.application.port.out.PasswordEncoderPort;
import com.med.usersapi.application.port.out.TokenProviderPort;
import com.med.usersapi.application.port.out.UserRepositoryPort;
import com.med.usersapi.application.service.AuthenticationService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Câblage de l'hexagone : les services applicatifs (Java pur, sans annotation Spring)
 * sont instanciés ici à partir des adaptateurs qui implémentent les ports sortants.
 */
@Configuration
public class BeanConfig {



    @Bean
    AuthenticateUseCase authenticateUseCase(UserRepositoryPort repository, PasswordEncoderPort encoder,
                                            TokenProviderPort tokenProvider) {
        return new AuthenticationService(repository, encoder, tokenProvider);
    }

}
