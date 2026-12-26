package br.edu.ifpb.glassshop;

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
class QuoteControllerTest {

    @Autowired
    private MockMvc mvc;

    @Test
    void listsStock() throws Exception {
        mvc.perform(get("/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(3));
    }

    @Test
    void createsQuoteCalculatingTotalPrice() throws Exception {
        mvc.perform(post("/quotes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"customer": "Maria", "productId": 1, "width": 1.20, "height": 2.00}
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/quotes/1"))
                .andExpect(jsonPath("$.totalPrice").value(432.00))
                .andExpect(jsonPath("$.product.name").value("Vidro temperado incolor 8mm"));

        mvc.perform(get("/quotes").param("customer", "maria"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    void fullCrud() throws Exception {
        // CREATE
        mvc.perform(post("/quotes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"customer": "Maria", "productId": 1, "width": 1.20, "height": 2.00}
                                """))
                .andExpect(status().isCreated());

        // READ
        mvc.perform(get("/quotes/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.customer").value("Maria"));

        // UPDATE: vidro comum 1,00 x 1,00 = 1 m2 x R$ 75 = R$ 75,00
        mvc.perform(put("/quotes/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"customer": "Maria", "productId": 2, "width": 1.00, "height": 1.00}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalPrice").value(75.00))
                .andExpect(jsonPath("$.product.name").value("Vidro comum incolor 4mm"));

        // DELETE
        mvc.perform(delete("/quotes/1"))
                .andExpect(status().isNoContent());

        // depois de excluir: 404
        mvc.perform(get("/quotes/1"))
                .andExpect(status().isNotFound());
        mvc.perform(delete("/quotes/1"))
                .andExpect(status().isNotFound());
    }

    @Test
    void rejectsQuoteWithoutStockWith400() throws Exception {
        mvc.perform(post("/quotes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"customer": "João", "productId": 3, "width": 1.50, "height": 1.50}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Insufficient stock for Espelho prata 4mm"));
    }

    @Test
    void rejectsInvalidFieldsWith400() throws Exception {
        String[] invalidBodies = {
                """
                {"customer": "", "productId": 1, "width": 1.00, "height": 1.00}
                """,
                """
                {"customer": "João", "width": 1.00, "height": 1.00}
                """,
                """
                {"customer": "João", "productId": 1, "width": -1.00, "height": 1.00}
                """,
                """
                {"customer": "João", "productId": 1, "width": 1.00, "height": 0}
                """
        };
        for (String body : invalidBodies) {
            mvc.perform(post("/quotes").contentType(MediaType.APPLICATION_JSON).content(body))
                    .andExpect(status().isBadRequest());
            mvc.perform(put("/quotes/1").contentType(MediaType.APPLICATION_JSON).content(body))
                    .andExpect(status().isBadRequest());
        }
    }

    @Test
    void unknownProductReturns404() throws Exception {
        mvc.perform(post("/quotes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"customer": "João", "productId": 99, "width": 1.00, "height": 1.00}
                                """))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Product not found"));
    }
}
