package com.perso.conferencedemo;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class ControllersTests {

    @Autowired
    private MockMvc mvc;

    @Test
    void unknownIdsReturn404() throws Exception {
        mvc.perform(get("/api/v1/sessions/999")).andExpect(status().isNotFound());
        mvc.perform(get("/api/v1/speakers/999")).andExpect(status().isNotFound());
        mvc.perform(delete("/api/v1/sessions/999")).andExpect(status().isNotFound());
        mvc.perform(put("/api/v1/speakers/999").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isNotFound());
    }

    @Test
    void createReadAndDeleteSpeaker() throws Exception {
        String location = mvc.perform(post("/api/v1/speakers").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"first_name\":\"Ada\",\"company\":\"Acme\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.first_name").value("Ada"))
                .andReturn().getResponse().getContentAsString();
        String id = location.replaceAll(".*\"speaker_id\":(\\d+).*", "$1");

        mvc.perform(get("/api/v1/speakers/" + id)).andExpect(status().isOk())
                .andExpect(jsonPath("$.company").value("Acme"));
        mvc.perform(delete("/api/v1/speakers/" + id)).andExpect(status().isNoContent());
        mvc.perform(get("/api/v1/speakers/" + id)).andExpect(status().isNotFound());
    }

    @Test
    void homeReturnsVersion() throws Exception {
        mvc.perform(get("/")).andExpect(status().isOk()).andExpect(jsonPath("$.app-version").value("test"));
    }
}
