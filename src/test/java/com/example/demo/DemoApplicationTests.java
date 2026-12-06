package com.example.demo;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class DemoApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    private long creer(String url, String json) throws Exception {
        MvcResult result = mockMvc.perform(post(url).contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isCreated())
                .andReturn();
        String body = result.getResponse().getContentAsString();
        return Long.parseLong(body.replaceAll(".*?\"id\":(\\d+).*", "$1"));
    }

    private long creerClient(String email) throws Exception {
        return creer("/api/clients", "{\"firstname\":\"Awa\",\"lastname\":\"Sarr\",\"email\":\"" + email + "\"}");
    }

    private long creerProduit(String name, double price) throws Exception {
        return creer("/api/products", "{\"name\":\"" + name + "\",\"price\":" + price + "}");
    }

    @Test
    void crudClient() throws Exception {
        long id = creerClient("awa@test.sn");

        mockMvc.perform(get("/api/clients/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstname").value("Awa"));

        mockMvc.perform(put("/api/clients/" + id).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"firstname\":\"Awa\",\"lastname\":\"Diop\",\"email\":\"awa@test.sn\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.lastname").value("Diop"));

        mockMvc.perform(get("/api/clients")).andExpect(jsonPath("$", hasSize(1)));

        mockMvc.perform(delete("/api/clients/" + id)).andExpect(status().isNoContent());
        mockMvc.perform(get("/api/clients/" + id)).andExpect(status().isNotFound());
    }

    @Test
    void clientInvalide() throws Exception {
        mockMvc.perform(post("/api/clients").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"firstname\":\"\",\"lastname\":\"Sarr\",\"email\":\"pas-un-email\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void emailDejaUtilise() throws Exception {
        creerClient("double@test.sn");
        mockMvc.perform(post("/api/clients").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"firstname\":\"Fatou\",\"lastname\":\"Fall\",\"email\":\"double@test.sn\"}"))
                .andExpect(status().isConflict());
    }

    @Test
    void crudProduit() throws Exception {
        long id = creerProduit("Clavier", 15000);

        mockMvc.perform(put("/api/products/" + id).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Clavier\",\"price\":20000}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.price").value(20000.0));

        mockMvc.perform(delete("/api/products/" + id)).andExpect(status().isNoContent());
        mockMvc.perform(get("/api/products/" + id)).andExpect(status().isNotFound());
    }

    @Test
    void commandeCalculeLesTotaux() throws Exception {
        long client = creerClient("cmd@test.sn");
        long clavier = creerProduit("Clavier", 15000);
        long souris = creerProduit("Souris", 5000);

        mockMvc.perform(post("/api/orders").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"client\":{\"id\":" + client + "},\"details\":["
                                + "{\"product\":{\"id\":" + clavier + "},\"quantite\":2},"
                                + "{\"product\":{\"id\":" + souris + "},\"quantite\":3}]}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.quantity").value(5))
                .andExpect(jsonPath("$.totalPrice").value(45000.0))
                .andExpect(jsonPath("$.details", hasSize(2)))
                .andExpect(jsonPath("$.details[0].prix").value(15000.0));

        mockMvc.perform(get("/api/clients/" + client + "/orders")).andExpect(jsonPath("$", hasSize(1)));
    }

    @Test
    void modifierCommande() throws Exception {
        long client = creerClient("modif@test.sn");
        long clavier = creerProduit("Clavier", 15000);
        long order = creer("/api/orders", "{\"client\":{\"id\":" + client + "},\"details\":[{\"product\":{\"id\":" + clavier + "},\"quantite\":2}]}");

        mockMvc.perform(put("/api/orders/" + order).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"client\":{\"id\":" + client + "},\"details\":[{\"product\":{\"id\":" + clavier + "},\"quantite\":4}]}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.quantity").value(4))
                .andExpect(jsonPath("$.totalPrice").value(60000.0));

        mockMvc.perform(delete("/api/orders/" + order)).andExpect(status().isNoContent());
        mockMvc.perform(get("/api/orders/" + order)).andExpect(status().isNotFound());
    }

    @Test
    void lignesDeCommande() throws Exception {
        long client = creerClient("ligne@test.sn");
        long clavier = creerProduit("Clavier", 15000);
        long souris = creerProduit("Souris", 5000);
        long order = creer("/api/orders", "{\"client\":{\"id\":" + client + "},\"details\":[{\"product\":{\"id\":" + clavier + "},\"quantite\":1}]}");

        long ligne = creer("/api/order-details/order/" + order, "{\"product\":{\"id\":" + souris + "},\"quantite\":2}");
        mockMvc.perform(get("/api/orders/" + order))
                .andExpect(jsonPath("$.quantity").value(3))
                .andExpect(jsonPath("$.totalPrice").value(25000.0));

        mockMvc.perform(put("/api/order-details/" + ligne).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"product\":{\"id\":" + souris + "},\"quantite\":4}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.quantite").value(4));
        mockMvc.perform(get("/api/orders/" + order)).andExpect(jsonPath("$.totalPrice").value(35000.0));

        mockMvc.perform(delete("/api/order-details/" + ligne)).andExpect(status().isNoContent());
        mockMvc.perform(get("/api/orders/" + order))
                .andExpect(jsonPath("$.quantity").value(1))
                .andExpect(jsonPath("$.totalPrice").value(15000.0));
    }

    @Test
    void suppressionsBloquees() throws Exception {
        long client = creerClient("bloque@test.sn");
        long clavier = creerProduit("Clavier", 15000);
        creer("/api/orders", "{\"client\":{\"id\":" + client + "},\"details\":[{\"product\":{\"id\":" + clavier + "},\"quantite\":1}]}");

        mockMvc.perform(delete("/api/clients/" + client)).andExpect(status().isConflict());
        mockMvc.perform(delete("/api/products/" + clavier)).andExpect(status().isConflict());
    }

    @Test
    void commandeSansProduit() throws Exception {
        long client = creerClient("vide@test.sn");
        mockMvc.perform(post("/api/orders").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"client\":{\"id\":" + client + "},\"details\":[]}"))
                .andExpect(status().isBadRequest());
        mockMvc.perform(get("/api/orders/999")).andExpect(status().isNotFound());
    }
}
