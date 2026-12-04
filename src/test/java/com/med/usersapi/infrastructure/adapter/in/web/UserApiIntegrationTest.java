package com.med.usersapi.infrastructure.adapter.in.web;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasKey;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Parcours complet sur l'application démarrée avec H2 :
 * generate -> batch -> auth -> me -> {username}.
 */
@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class UserApiIntegrationTest {

    @Autowired
    MockMvc mvc;

    @Test
    void generateTriggersJsonFileDownload() throws Exception {
        mvc.perform(get("/api/users/generate").param("count", "5"))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.CONTENT_DISPOSITION, containsString("attachment")))
                .andExpect(header().string(HttpHeaders.CONTENT_DISPOSITION, containsString("users.json")))
                .andExpect(header().string(HttpHeaders.CONTENT_TYPE, containsString("application/json")))
                .andExpect(jsonPath("$.length()").value(5))
                .andExpect(jsonPath("$[0].firstName").isNotEmpty())
                .andExpect(jsonPath("$[0].birthDate").isNotEmpty())
                .andExpect(jsonPath("$[0].country").isNotEmpty())
                .andExpect(jsonPath("$[0].password").isNotEmpty())
                .andExpect(jsonPath("$[0].role").value(org.hamcrest.Matchers.oneOf("admin", "user")));
    }

    @Test
    void generateRejectsInvalidCount() throws Exception {
        mvc.perform(get("/api/users/generate").param("count", "0"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
        mvc.perform(get("/api/users/generate"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void fullFlow() throws Exception {
        byte[] file = generate(20);
        List<Map<String, Object>> users = JsonPath.read(new String(file, StandardCharsets.UTF_8), "$");

        // Import : tout passe la première fois, rien la seconde (doublons)
        mvc.perform(multipart("/api/users/batch").file(jsonFile(file)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(20))
                .andExpect(jsonPath("$.imported").value(20))
                .andExpect(jsonPath("$.notImported").value(0));
        mvc.perform(multipart("/api/users/batch").file(jsonFile(file)))
                .andExpect(jsonPath("$.total").value(20))
                .andExpect(jsonPath("$.imported").value(0))
                .andExpect(jsonPath("$.notImported").value(20));

        Map<String, Object> admin = first(users, "admin");
        Map<String, Object> user = first(users, "user");

        // Connexion par username puis par email
        String userToken = login((String) user.get("username"), (String) user.get("password"));
        String adminToken = login((String) admin.get("email"), (String) admin.get("password"));

        String payload = new String(java.util.Base64.getUrlDecoder().decode(userToken.split("\\.")[1]),
                StandardCharsets.UTF_8);
        assertThat(payload).contains((String) user.get("email"));

        // /me : profil sans mot de passe
        mvc.perform(get("/api/users/me").header(HttpHeaders.AUTHORIZATION, "Bearer " + userToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value(user.get("username")))
                .andExpect(jsonPath("$.email").value(user.get("email")))
                .andExpect(jsonPath("$", not(hasKey("password"))));

        // user : son propre profil OK, celui d'un autre 403
        mvc.perform(get("/api/users/{u}", user.get("username")).header(HttpHeaders.AUTHORIZATION, "Bearer " + userToken))
                .andExpect(status().isOk());
        mvc.perform(get("/api/users/{u}", admin.get("username")).header(HttpHeaders.AUTHORIZATION, "Bearer " + userToken))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));

        // admin : n'importe quel profil, 404 si inconnu
        mvc.perform(get("/api/users/{u}", user.get("username")).header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value(user.get("username")))
                .andExpect(jsonPath("$", not(hasKey("password"))));
        mvc.perform(get("/api/users/{u}", "inconnu.personne").header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken))
                .andExpect(status().isNotFound());
    }

    @Test
    void wrongPasswordIsRejected() throws Exception {
        byte[] file = generate(1);
        mvc.perform(multipart("/api/users/batch").file(jsonFile(file))).andExpect(status().isOk());
        String username = JsonPath.read(new String(file, StandardCharsets.UTF_8), "$[0].username");

        mvc.perform(post("/api/auth").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"" + username + "\",\"password\":\"mauvais\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.accessToken").doesNotExist());
    }

    @Test
    void securedEndpointsRequireValidToken() throws Exception {
        mvc.perform(get("/api/users/me")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/users/someone")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/users/me").header(HttpHeaders.AUTHORIZATION, "Bearer faux.jeton.jwt"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void batchRejectsInvalidFile() throws Exception {
        mvc.perform(multipart("/api/users/batch")
                        .file(new MockMultipartFile("file", "users.json", "application/json", "pas du json".getBytes())))
                .andExpect(status().isBadRequest());
        mvc.perform(multipart("/api/users/batch")).andExpect(status().isBadRequest());
    }

    @Test
    void swaggerIsExposed() throws Exception {
        mvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paths['/api/users/generate']").exists())
                .andExpect(jsonPath("$.paths['/api/users/batch']").exists())
                .andExpect(jsonPath("$.paths['/api/auth']").exists())
                .andExpect(jsonPath("$.paths['/api/users/me']").exists())
                .andExpect(jsonPath("$.paths['/api/users/{username}']").exists())
                .andExpect(jsonPath("$.components.securitySchemes.bearerAuth").exists());
    }

    private byte[] generate(int count) throws Exception {
        return mvc.perform(get("/api/users/generate").param("count", String.valueOf(count)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsByteArray();
    }

    private static MockMultipartFile jsonFile(byte[] content) {
        return new MockMultipartFile("file", "users.json", MediaType.APPLICATION_JSON_VALUE, content);
    }

    private String login(String login, String password) throws Exception {
        MvcResult result = mvc.perform(post("/api/auth").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"" + login + "\",\"password\":\"" + password.replace("\\", "\\\\").replace("\"", "\\\"") + "\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").isNotEmpty())
                .andReturn();
        return JsonPath.read(result.getResponse().getContentAsString(), "$.accessToken");
    }

    private static Map<String, Object> first(List<Map<String, Object>> users, String role) {
        return users.stream().filter(u -> role.equals(u.get("role"))).findFirst()
                .orElseThrow(() -> new AssertionError("Aucun utilisateur avec le rôle " + role + " (relancer)"));
    }
}
