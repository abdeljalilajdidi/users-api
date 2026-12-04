package com.med.usersapi.infrastructure.adapter.out.faker;

import com.med.usersapi.application.port.out.FakeUserGeneratorPort;
import com.med.usersapi.domain.model.Role;
import com.med.usersapi.domain.model.User;
import net.datafaker.Faker;
import org.springframework.stereotype.Component;

import java.text.Normalizer;
import java.util.List;
import java.util.Locale;
import java.util.Random;

/**
 * Adaptateur sortant : génère des utilisateurs vraisemblables avec Datafaker.
 * Chaque utilisateur est généré avec une locale unique (FR, ES, PT) pour que
 * le nom, la ville, le pays (code ISO2) et le téléphone soient cohérents entre eux.
 */
@Component
public class DatafakerUserGeneratorAdapter implements FakeUserGeneratorPort {

    private static final List<Locale> LOCALES = List.of(
            Locale.FRANCE, Locale.of("es", "ES"), Locale.of("pt", "PT"));

    private final Random random;
    private final List<Faker> fakers;

    public DatafakerUserGeneratorAdapter() {
        this(new Random());
    }

    DatafakerUserGeneratorAdapter(Random random) {
        this.random = random;
        this.fakers = LOCALES.stream().map(locale -> new Faker(locale, random)).toList();
    }

    @Override
    public User generate() {
        int index = random.nextInt(fakers.size());
        Faker faker = fakers.get(index);
        Locale locale = LOCALES.get(index);

        String firstName = faker.name().firstName();
        String lastName = faker.name().lastName();
        String base = slug(firstName) + "." + slug(lastName);
        String username = base + faker.number().numberBetween(1, 1000);
        String email = faker.internet().emailAddress(base + faker.number().numberBetween(1, 100));

        return new User(
                null,
                firstName,
                lastName,
                faker.timeAndDate().birthday(18, 70),
                faker.address().cityName(),
                locale.getCountry(),
                "https://i.pravatar.cc/300?u=" + username,
                faker.company().name(),
                faker.job().title(),
                faker.phoneNumber().cellPhone(),
                username,
                email,
                faker.credentials().password(6, 10, true, true, true),
                random.nextBoolean() ? Role.ADMIN : Role.USER);
    }

    /** Supprime accents, espaces et caractères spéciaux : "Hernán Badillo" -> "hernan" / "badillo". */
    private static String slug(String value) {
        return Normalizer.normalize(value, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .replaceAll("[^A-Za-z]", "")
                .toLowerCase(Locale.ROOT);
    }
}
