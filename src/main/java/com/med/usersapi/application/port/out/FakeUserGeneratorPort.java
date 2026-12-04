package com.med.usersapi.application.port.out;

import com.med.usersapi.domain.model.User;

public interface FakeUserGeneratorPort {

    /** Génère un utilisateur aux données vraisemblables (mot de passe en clair, 6 à 10 caractères). */
    User generate();
}
