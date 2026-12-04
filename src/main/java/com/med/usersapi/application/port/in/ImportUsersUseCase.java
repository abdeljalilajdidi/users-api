package com.med.usersapi.application.port.in;

import com.med.usersapi.application.dto.ImportReport;
import com.med.usersapi.domain.model.User;

import java.util.List;

public interface ImportUsersUseCase {

    /** Importe les utilisateurs en ignorant les doublons (email / username) et retourne le bilan. */
    ImportReport importUsers(List<User> users);
}
