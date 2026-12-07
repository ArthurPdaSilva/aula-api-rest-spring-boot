package br.edu.ifpb.biblioteca;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
class LivroControllerTest {

    @Autowired
    private MockMvc mvc;

    @Test
    void listaOsLivrosIniciais() throws Exception {
        mvc.perform(get("/livros"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void cadastraLivroERetorna201() throws Exception {
        mvc.perform(post("/livros")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"titulo": "Spring in Action", "isbn": "9780000000003", "anoPublicacao": 2022}
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/livros/3"))
                .andExpect(jsonPath("$.id").value(3));
    }

    @Test
    void recusaIsbnRepetidoCom400() throws Exception {
        mvc.perform(post("/livros")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"titulo": "Outro título", "isbn": "9780000000001", "anoPublicacao": 2024}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erro").value("Já existe um livro com esse ISBN"));
    }
}
