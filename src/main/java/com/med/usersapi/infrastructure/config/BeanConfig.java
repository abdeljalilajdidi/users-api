package com.med.usersapi.infrastructure.config;

import com.med.usersapi.application.port.in.AuthenticateUseCase;
import com.med.usersapi.application.port.in.GenerateUsersUseCase;
import com.med.usersapi.application.port.in.GetProfileUseCase;
import com.med.usersapi.application.port.out.FakeUserGeneratorPort;
import com.med.usersapi.application.port.out.PasswordEncoderPort;
import com.med.usersapi.application.port.out.TokenProviderPort;
import com.med.usersapi.application.port.out.UserRepositoryPort;
import com.med.usersapi.application.service.AuthenticationService;
import com.med.usersapi.application.service.GenerateUsersService;
import com.med.usersapi.application.service.ProfileService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Câblage de l'hexagone : les services applicatifs (Java pur, sans annotation Spring)
 * sont instanciés ici à partir des adaptateurs qui implémentent les ports sortants.
 */
@Configuration
public class BeanConfig {

    @Bean
    GenerateUsersUseCase generateUsersUseCase(FakeUserGeneratorPort generator,
                                              @Value("${app.generation.max-count:10000}") int maxCount) {
        return new GenerateUsersService(generator, maxCount);
    }


    @Bean
    AuthenticateUseCase authenticateUseCase(UserRepositoryPort repository, PasswordEncoderPort encoder,
                                            TokenProviderPort tokenProvider) {
        return new AuthenticationService(repository, encoder, tokenProvider);
    }

    @Bean
    GetProfileUseCase getProfileUseCase(UserRepositoryPort repository) {
        return new ProfileService(repository);
    }
}
