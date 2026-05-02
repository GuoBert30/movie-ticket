package com.movie;

import com.movie.dto.LoginRequest;
import com.movie.dto.LoginResponse;
import com.movie.service.UsersService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
public class ApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UsersService usersService;

    @Test
    public void testFilmsApi() throws Exception {
        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setUsername("testuser");
        loginRequest.setPassword("password123");

        LoginResponse loginResponse = usersService.login(loginRequest);
        assertNotNull(loginResponse.getToken());

        mockMvc.perform(MockMvcRequestBuilders.get("/api/v1/films")
                        .header("Authorization", "Bearer " + loginResponse.getToken())
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.code").value(200));
    }

    @Test
    public void testCinemasApi() throws Exception {
        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setUsername("testuser");
        loginRequest.setPassword("password123");

        LoginResponse loginResponse = usersService.login(loginRequest);
        assertNotNull(loginResponse.getToken());

        mockMvc.perform(MockMvcRequestBuilders.get("/api/v1/cinemas")
                        .header("Authorization", "Bearer " + loginResponse.getToken())
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.code").value(200));
    }

    @Test
    public void testOrdersApi() throws Exception {
        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setUsername("testuser");
        loginRequest.setPassword("password123");

        LoginResponse loginResponse = usersService.login(loginRequest);
        assertNotNull(loginResponse.getToken());

        mockMvc.perform(MockMvcRequestBuilders.get("/api/v1/orders")
                        .header("Authorization", "Bearer " + loginResponse.getToken())
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.code").value(200));
    }

    @Test
    public void testSchedulesApi() throws Exception {
        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setUsername("testuser");
        loginRequest.setPassword("password123");

        LoginResponse loginResponse = usersService.login(loginRequest);
        assertNotNull(loginResponse.getToken());

        mockMvc.perform(MockMvcRequestBuilders.get("/api/v1/schedules")
                        .header("Authorization", "Bearer " + loginResponse.getToken())
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.code").value(200));
    }

    @Test
    public void testHallsApi() throws Exception {
        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setUsername("testuser");
        loginRequest.setPassword("password123");

        LoginResponse loginResponse = usersService.login(loginRequest);
        assertNotNull(loginResponse.getToken());

        mockMvc.perform(MockMvcRequestBuilders.get("/api/v1/halls")
                        .header("Authorization", "Bearer " + loginResponse.getToken())
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.code").value(200));
    }

    @Test
    public void testSeatsApi() throws Exception {
        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setUsername("testuser");
        loginRequest.setPassword("password123");

        LoginResponse loginResponse = usersService.login(loginRequest);
        assertNotNull(loginResponse.getToken());

        mockMvc.perform(MockMvcRequestBuilders.get("/api/v1/seats")
                        .header("Authorization", "Bearer " + loginResponse.getToken())
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.code").value(200));
    }
}
