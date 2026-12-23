package com.splitmate.controller;

import com.fasterxml.jackson.databind.*;
import com.splitmate.repository.UserRepository;
import java.util.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.*;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import static org.assertj.core.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ApiTest {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;
    @Autowired UserRepository users;

    private MockHttpServletRequestBuilder body(MockHttpServletRequestBuilder request, Object data) throws Exception {
        return request.contentType("application/json").content(json.writeValueAsBytes(data));
    }

    private JsonNode response(MockHttpServletRequestBuilder request, int status) throws Exception {
        var result = mvc.perform(request).andExpect(status().is(status)).andReturn();
        return json.readTree(result.getResponse().getContentAsByteArray());
    }

    private JsonNode register(String name) throws Exception {
        return response(body(post("/api/auth/register"),Map.of("name",name,
                "email",name+"@test.org","password","example123")),201);
    }

    @Test void securedWorkflow() throws Exception {
        response(get("/api/users/me"),401);
        response(get("/api/users/me").header("Authorization","Bearer invalid"),401);
        var alice = register("alice");
        var bob = register("bob");
        var auth = "Authorization";
        var a = "Bearer " + alice.get("accessToken").asText();
        var b = "Bearer " + bob.get("accessToken").asText();
        var bobId = bob.get("userId").asText();
        assertThat(users.findByEmail("alice@test.org").orElseThrow().passwordHash()).startsWith("$2");
        response(body(post("/api/auth/login"),Map.of("email","alice@test.org","password","wrong")),401);
        response(body(post("/api/auth/login"),Map.of("email","ALICE@test.org","password","example123")),200);
        assertThat(response(get("/api/users/me").header(auth,a),200).toString()).doesNotContain("password");
        String group = "/api/groups/" + response(body(post("/api/groups").header(auth,a),
                Map.of("name","Trip")),201).get("id").asText();
        response(get(group).header(auth,b),403);
        var bill = Map.of("description","Lunch","amount","12.01","splitType","EQUAL",
                "expenseDate","2026-01-01","participants",List.of(Map.of("userId",bobId),
                Map.of("userId",alice.get("userId"))));
        response(body(post(group+"/expenses").header(auth,a),bill),400);
        response(body(post(group+"/members").header(auth,a),Map.of("userId",bobId)),204);
        var expense = response(body(post(group+"/expenses").header(auth,a),bill),201);
        String path = "/api/expenses/" + expense.get("id").asText()+"?version=0";
        response(body(put(path).header(auth,b),bill),403);
        response(delete(path).header(auth,b),403);
        response(body(put(path).header(auth,a),bill),200);
        response(delete(path).header(auth,a),409);
        response(get(group+"/balances").header(auth,b),200);
        response(body(post(group+"/settlements").header(auth,b),
                Map.of("receiver",alice.get("userId"),"amount",3)),201);
        response(body(post(group+"/settlements").header(auth,b),
                Map.of("receiver",alice.get("userId"),"amount",4)),409);
        assertThat(response(get(group+"/settlements?size=1").header(auth,a),200).get("total").asInt()).isOne();
        assertThat(response(get("/v3/api-docs"),200).get("paths").has("/api/groups/{id}/expenses")).isTrue();
    }
}
