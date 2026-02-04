package com.example.taskmanager;

import com.example.taskmanager.dto.TaskRequest;
import com.example.taskmanager.model.Status;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.*;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class TaskControllerTest {

    @Autowired
    private TestRestTemplate rest;

    @Test
    void createAndList() {
        TaskRequest req = new TaskRequest();
        req.setTitle("Write Unit Test");
        req.setDescription("Ensure basic CRUD works");
        req.setStatus(Status.TODO);
        req.setPriority(2);

        ResponseEntity<String> created = rest.postForEntity("/api/tasks", req, String.class);
        assertThat(created.getStatusCode()).isEqualTo(HttpStatus.CREATED);

        ResponseEntity<String> list = rest.getForEntity("/api/tasks", String.class);
        assertThat(list.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(list.getBody()).contains("Write Unit Test");
    }
}
