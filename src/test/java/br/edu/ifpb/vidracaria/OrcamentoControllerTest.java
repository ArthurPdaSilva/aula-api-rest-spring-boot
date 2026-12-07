package br.edu.ifpb.vidracaria;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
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
class OrcamentoControllerTest {

    @Autowired
    private MockMvc mvc;

    @Test
    void listaOEstoque() throws Exception {
        mvc.perform(get("/produtos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(3));
    }

    @Test
    void criaOrcamentoCalculandoOValor() throws Exception {
        mvc.perform(post("/orcamentos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"cliente": "Maria", "produtoId": 1, "largura": 1.20, "altura": 2.00}
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/orcamentos/1"))
                .andExpect(jsonPath("$.valorTotal").value(432.00))
                .andExpect(jsonPath("$.produto.nome").value("Vidro temperado incolor 8mm"));

        mvc.perform(get("/orcamentos").param("cliente", "maria"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    void recusaOrcamentoSemEstoqueCom400() throws Exception {
        mvc.perform(post("/orcamentos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"cliente": "João", "produtoId": 3, "largura": 1.50, "altura": 1.50}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erro").value("Estoque insuficiente para Espelho prata 4mm"));
    }

    @Test
    void produtoInexistenteRetorna404() throws Exception {
        mvc.perform(post("/orcamentos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"cliente": "João", "produtoId": 99, "largura": 1.00, "altura": 1.00}
                                """))
                .andExpect(status().isNotFound());
    }

    @Test
    void crudCompletoDoOrcamento() throws Exception {
        // CREATE
        mvc.perform(post("/orcamentos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"cliente": "Maria", "produtoId": 1, "largura": 1.20, "altura": 2.00}
                                """))
                .andExpect(status().isCreated());

        // READ (um só)
        mvc.perform(get("/orcamentos/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cliente").value("Maria"));

        // UPDATE: troca para vidro comum 1,00 x 1,00 = 1 m2 x R$ 75 = R$ 75,00
        mvc.perform(put("/orcamentos/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"cliente": "Maria", "produtoId": 2, "largura": 1.00, "altura": 1.00}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.valorTotal").value(75.00))
                .andExpect(jsonPath("$.produto.nome").value("Vidro comum incolor 4mm"));

        // DELETE
        mvc.perform(delete("/orcamentos/1"))
                .andExpect(status().isNoContent());

        // depois de excluir: 404
        mvc.perform(get("/orcamentos/1"))
                .andExpect(status().isNotFound());
        mvc.perform(delete("/orcamentos/1"))
                .andExpect(status().isNotFound());
    }
}
