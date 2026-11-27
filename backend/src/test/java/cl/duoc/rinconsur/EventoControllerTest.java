package cl.duoc.rinconsur;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import cl.duoc.rinconsur.repository.EventoRepository;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:rinconsur-test;DB_CLOSE_DELAY=-1")
@AutoConfigureMockMvc
class EventoControllerTest {
    @Autowired MockMvc mvc;
    @Autowired EventoRepository repositorio;

    @BeforeEach void limpiar() { repositorio.deleteAll(); }

    @Test void saludResponde() throws Exception {
        mvc.perform(get("/api/health")).andExpect(status().isOk()).andExpect(jsonPath("$.estado").value("OK"));
    }
    @Test void crudCompletoPersisteYDevuelveElRegistro() throws Exception {
        mvc.perform(post("/api/eventos").contentType(MediaType.APPLICATION_JSON)
             .content("{\"tipo\":\"TEST\",\"detalle\":\"Ejemplo\"}"))
             .andExpect(status().isCreated()).andExpect(header().exists("Location"))
             .andExpect(jsonPath("$.id").isNumber()).andExpect(jsonPath("$.tipo").value("TEST"))
             .andExpect(jsonPath("$.detalle").value("Ejemplo"))
             .andReturn();
        Long id = repositorio.findAll().get(0).getId();

        mvc.perform(get("/api/eventos/{id}", id)).andExpect(status().isOk())
                .andExpect(jsonPath("$.detalle").value("Ejemplo"));
        mvc.perform(get("/api/eventos")).andExpect(status().isOk())
                .andExpect(jsonPath("$[0].tipo").value("TEST"));

        mvc.perform(put("/api/eventos/{id}", id).contentType(MediaType.APPLICATION_JSON)
                .content("{\"tipo\":\"ACTUALIZADO\",\"detalle\":\"Persistido\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.tipo").value("ACTUALIZADO"));
        mvc.perform(get("/api/eventos/{id}", id)).andExpect(status().isOk())
                .andExpect(jsonPath("$.detalle").value("Persistido"));

        mvc.perform(delete("/api/eventos/{id}", id)).andExpect(status().isNoContent());
        mvc.perform(get("/api/eventos/{id}", id)).andExpect(status().isNotFound());
        mvc.perform(delete("/api/eventos/{id}", id)).andExpect(status().isNotFound());
    }

    @Test void validaCamposYDevuelve404ParaRecursosInexistentes() throws Exception {
        mvc.perform(post("/api/eventos").contentType(MediaType.APPLICATION_JSON)
                .content("{\"tipo\":\" \",\"detalle\":\"Ejemplo\"}"))
                .andExpect(status().isBadRequest());
        mvc.perform(put("/api/eventos/{id}", 99999).contentType(MediaType.APPLICATION_JSON)
                .content("{\"tipo\":\"TEST\",\"detalle\":\"Ejemplo\"}"))
                .andExpect(status().isNotFound());
    }
}
