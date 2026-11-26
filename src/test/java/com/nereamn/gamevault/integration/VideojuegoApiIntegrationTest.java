package com.nereamn.gamevault.integration;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Testcontainers
class VideojuegoApiIntegrationTest {

    @Container
    @ServiceConnection
    static final PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:18-alpine");

    @Autowired
    private MockMvc mockMvc;

    private String loginComoAdmin() throws Exception {
        String respuesta = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "username": "admin",
                                  "password": "admintest123"
                                }
                                """))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        return JsonPath.read(respuesta, "$.accessToken");
    }

    private Long crearEstudio(String adminToken, String nombre) throws Exception {
        String respuesta = mockMvc.perform(post("/api/v1/estudio")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nombre": "%s",
                                  "pais": "Australia"
                                }
                                """.formatted(nombre)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        return Long.parseLong(JsonPath.read(respuesta, "$.id").toString());
    }

    @Test
    void filtrarPorPlataforma_DebeDevolverElVideojuego_CuandoLaTiene() throws Exception {
        String adminToken = loginComoAdmin();
        Long estudioId = crearEstudio(adminToken, "Estudio filtro Steam");

        mockMvc.perform(post("/api/v1/videojuegos")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                              "titulo": "Hades prueba Steam",
                              "precio": 24.99,
                              "fechaLanzamiento": "2020-09-17",
                              "estudioId": %d,
                              "detallesPlataforma": {"steam": {"idApp": 123}}
                            }
                            """.formatted(estudioId)))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/v1/videojuegos")
                        .param("plataforma", "steam")
                        .param("titulo", "Hades prueba Steam"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].titulo").value("Hades prueba Steam"))
                .andExpect(jsonPath("$.content[0].detallesPlataforma.steam.idApp").value(123));
    }

    @Test
    void filtrarPorPlataforma_NoDebeDevolverElVideojuego_CuandoNoLaTiene() throws Exception {
        String adminToken = loginComoAdmin();
        Long estudioId = crearEstudio(adminToken, "Estudio filtro steam");

        mockMvc.perform(post("/api/v1/videojuegos")
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                         {
                         "titulo": "GTA VI prueba xbox",
                              "precio": 79.99,
                              "fechaLanzamiento": "2026-11-19",
                              "estudioId": %d,
                              "detallesPlataforma": {"xbox": {"idApp": 123}
                              }
                              }
                        """.formatted(estudioId))
        )
                        .andExpect(status().isCreated());

              mockMvc.perform(get("/api/v1/videojuegos")
                      .param("plataforma", "steam")
                      .param("titulo", "GTA VI prueba xbox")
              )
                      .andExpect(jsonPath("$.content").isEmpty());
    }

    @Test
    void crearVideojuego_DebeDevolver404_CuandoElEstudioNoExiste() throws Exception {
        String adminToken = loginComoAdmin();

        mockMvc.perform(post("/api/v1/videojuegos")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                              "titulo": "Juego fantasma",
                              "precio": 9.99,
                              "fechaLanzamiento": "2024-01-01",
                              "estudioId": 999999,
                              "detallesPlataforma": {"steam": {"idApp": 1}}
                            }
                            """))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }


    @Test
    void actualizarVideojuego_DebeDevolver400_CuandoElPrecioEsNegativo() throws Exception {
        String adminToken = loginComoAdmin();
        Long estudioId = crearEstudio(adminToken,"Estudio prueba");


        MvcResult juego = mockMvc.perform(post("/api/v1/videojuegos")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                    {
                        "titulo": "Juego inventado",
                        "precio": 14.99,
                        "fechaLanzamiento": "2025-03-01",
                        "estudioId": %d,
                        "detallesPlataforma": {
                            "steam": {
                                "idApp": 11
                            }
                        }
                    }
                    """.formatted(estudioId)))
                .andExpect(status().isCreated())
                .andReturn();


        Long videojuegoId = ((Number) JsonPath.read(
                juego.getResponse().getContentAsString(),
                "$.id"
        )).longValue();


        mockMvc.perform(put("/api/v1/videojuegos/" + videojuegoId)
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                    {
                        "titulo": "Juego inventado",
                        "precio": -14.99,
                        "fechaLanzamiento": "2025-03-01",
                        "estudioId": %d,
                        "detallesPlataforma": {
                            "steam": {
                                "idApp": 11
                            }
                        }
                    }
                    """.formatted(estudioId)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));



    }

    @Test
    void actualizarVideojuego_DebeDevolver404_CuandoElVideojuegoNoExiste() throws Exception {
        String adminToken = loginComoAdmin();
        Long estudioId = crearEstudio(adminToken,"Estudio prueba");


       mockMvc.perform(post("/api/v1/videojuegos")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                    {
                        "titulo": "Juego inventado",
                        "precio": 14.99,
                        "fechaLanzamiento": "2025-03-01",
                        "estudioId": %d,
                        "detallesPlataforma": {
                            "steam": {
                                "idApp": 11
                            }
                        }
                    }
                    """.formatted(estudioId)))
                .andExpect(status().isCreated());


        mockMvc.perform(put("/api/v1/videojuegos/999999")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                    {
                        "titulo": "Juego inventado",
                        "precio": 14.99,
                        "fechaLanzamiento": "2025-03-01",
                        "estudioId": %d,
                        "detallesPlataforma": {
                            "steam": {
                                "idApp": 11
                            }
                        }
                    }
                    """.formatted(estudioId)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));

    }


    @Test
    void actualizarVideojuego_DebeDevolver403_CuandoElUsuarioNoEsAdmin() throws Exception {
        String adminToken = loginComoAdmin();
        Long estudioId = crearEstudio(adminToken, "Estudio prueba");


        MvcResult juego = mockMvc.perform(post("/api/v1/videojuegos")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "titulo": "Juego inventado",
                                "precio": 14.99,
                                "fechaLanzamiento": "2025-03-01",
                                "estudioId": %d,
                                "detallesPlataforma": {
                                    "steam": {
                                        "idApp": 11
                                    }
                                }
                            }
                            """.formatted(estudioId)))
                .andExpect(status().isCreated())
                .andReturn();

        Long videojuegoId = ((Number) JsonPath.read(
                juego.getResponse().getContentAsString(),
                "$.id"
        )).longValue();


        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "username": "usuarioTest",
                                "password": "usuario123"
                            }
                            """))
                .andExpect(status().isCreated());


        MvcResult login = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "username": "usuarioTest",
                                "password": "usuario123"
                            }
                            """))
                .andExpect(status().isOk())
                .andReturn();

        String userToken = JsonPath.read(
                login.getResponse().getContentAsString(),
                "$.accessToken"
        );


        mockMvc.perform(put("/api/v1/videojuegos/" + videojuegoId)
                        .header("Authorization", "Bearer " + userToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "titulo": "Juego modificado",
                                "precio": 19.99,
                                "fechaLanzamiento": "2025-03-01",
                                "estudioId": %d,
                                "detallesPlataforma": {
                                    "steam": {
                                        "idApp": 11
                                    }
                                }
                            }
                            """.formatted(estudioId)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));
    }


}