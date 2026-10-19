package com.nereamn.gamevault.catalogo;


import com.nereamn.gamevault.catalogo.dto.EstudioResponseDTO;
import org.springframework.http.MediaType;
import org.mockito.ArgumentMatchers;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultMatcher;
import org.springframework.web.server.ResponseStatusException;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(EstudioController.class)
@AutoConfigureMockMvc(addFilters = false)
class EstudioControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private EstudioService estudioService;

    @Test
    void getAll_DebeDevolverListaDeEstudios() throws Exception {
        var dto = new EstudioResponseDTO(1L, "Supergiant Games", "Canada");
        when(estudioService.findAll()).thenReturn(List.of(dto));

        mockMvc.perform(get("/api/v1/estudios"))
                .andExpect(status().isOk())
                .andExpect((ResultMatcher) jsonPath("$[0].nombre").value("Supergiant Games"));
    }

    @Test
    void getById_DebeDevolver404_CuandoNoExiste() throws Exception {
        when(estudioService.findById(999L))
                .thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "Estudio no encontrado"));

        mockMvc.perform(get("/api/v1/estudios/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void create_DebeDevolver201_CuandoEsValido() throws Exception {
        var dto = new EstudioResponseDTO(1L, "Supergiant Games", "Canada");

        String json = """
            {
                "nombre": "Supergiant Games",
                "pais": "Canada"
            }
            """;

        when(estudioService.create(ArgumentMatchers.any())).thenReturn(dto);

        mockMvc.perform(post("/api/v1/estudios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated());
    }

    @Test
    void update_DebeDevolver200_CuandoEsValido() throws Exception {
        var dto = new EstudioResponseDTO(1L, "Supergiant Games", "Estados Unidos");

        String json = """
            {
                "nombre": "Supergiant Games",
                "pais": "Estados Unidos"
            }
            """;

        when(estudioService.update(ArgumentMatchers.eq(1L), ArgumentMatchers.any())).thenReturn(dto);

        mockMvc.perform(put("/api/v1/estudios/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk());
    }

    @Test
    void delete_DebeDevolver204_CuandoExiste() throws Exception {
        doNothing().when(estudioService).delete(1L);

        mockMvc.perform(delete("/api/v1/estudios/1"))
                .andExpect(status().isNoContent());
    }
}