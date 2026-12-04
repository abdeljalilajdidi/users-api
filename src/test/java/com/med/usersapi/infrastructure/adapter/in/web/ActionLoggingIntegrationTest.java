package com.med.usersapi.infrastructure.adapter.in.web;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Vérifie que chaque action est tracée et qu'aucun mot de passe ni jeton n'apparaît dans les logs. */
@SpringBootTest
@AutoConfigureMockMvc
@ExtendWith(OutputCaptureExtension.class)
@DirtiesContext
class ActionLoggingIntegrationTest {

    @Autowired
    MockMvc mvc;

    @Test
    void everyActionIsLoggedWithoutSecrets(CapturedOutput output) throws Exception {
        byte[] file = mvc.perform(get("/api/users/generate").param("count", "3"))
                .andExpect(header().exists("X-Request-Id"))
                .andReturn().getResponse().getContentAsByteArray();
        List<Map<String, Object>> users = JsonPath.read(new String(file, StandardCharsets.UTF_8), "$");
        Map<String, Object> user = users.get(0);
        String username = (String) user.get("username");
        String password = (String) user.get("password");

        mvc.perform(multipart("/api/users/batch")
                .file(new MockMultipartFile("file", "users.json", MediaType.APPLICATION_JSON_VALUE, file)));
        mvc.perform(multipart("/api/users/batch")
                .file(new MockMultipartFile("file", "users.json", MediaType.APPLICATION_JSON_VALUE, file)));

        String token = JsonPath.read(mvc.perform(post("/api/auth").contentType(MediaType.APPLICATION_JSON)
                        .content(json(username, password)))
                .andReturn().getResponse().getContentAsString(), "$.accessToken");
        mvc.perform(post("/api/auth").contentType(MediaType.APPLICATION_JSON).content(json(username, "mauvais1")))
                .andExpect(status().isUnauthorized());
        mvc.perform(get("/api/users/me").header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isOk());
        mvc.perform(get("/api/users/me")).andExpect(status().isUnauthorized());

        String logs = output.getAll();
        assertThat(logs)
                .contains("Génération de 3 utilisateurs demandée")
                .contains("3 utilisateurs générés")
                .contains("Import terminé : total=3, importés=3, non importés=0")
                .contains("Import terminé : total=3, importés=0, non importés=3 (doublons=3, invalides=0)")
                .contains("Authentification réussie : username=" + username)
                .contains("Authentification refusée : mot de passe incorrect pour username=" + username)
                .contains("Consultation de son propre profil : username=" + username)
                .contains("Accès non authentifié refusé : GET /api/users/me")
                .contains("GET /api/users/generate -> 200")
                .contains("POST /api/auth -> 401")
                .contains("user=" + username + "]");
        assertThat(logs).doesNotContain(password).doesNotContain(token).doesNotContain("mauvais1");
    }

    private static String json(String username, String password) {
        return "{\"username\":\"" + username + "\",\"password\":\""
                + password.replace("\\", "\\\\").replace("\"", "\\\"") + "\"}";
    }
}
