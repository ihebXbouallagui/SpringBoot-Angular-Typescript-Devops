package tn.esprit.portfolio.core.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import tn.esprit.portfolio.core.dto.*;
import tn.esprit.portfolio.core.entity.TodoPriority;
import tn.esprit.portfolio.core.entity.TodoStatus;
import tn.esprit.portfolio.core.service.LearnerToolsService;

import java.util.Collections;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(LearnerToolsController.class)
class LearnerToolsControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private LearnerToolsService learnerToolsService;

    @Test
    void getNotes_ShouldReturnList() throws Exception {
        PersonalNoteDto dto = new PersonalNoteDto();
        dto.setId(1L);
        dto.setContent("Test Note");

        when(learnerToolsService.getNotes(100L, 1L)).thenReturn(Collections.singletonList(dto));

        mockMvc.perform(get("/api/portfolio/learner/100/tools/notes/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].content").value("Test Note"));
    }

    @Test
    void addNote_ShouldReturnCreated() throws Exception {
        PersonalNoteDto dto = new PersonalNoteDto();
        dto.setId(1L);
        dto.setContent("New Note");

        NoteCreateDto createDto = new NoteCreateDto();
        createDto.setContent("New Note");

        when(learnerToolsService.addNote(eq(100L), eq(1L), any(NoteCreateDto.class))).thenReturn(dto);

        mockMvc.perform(post("/api/portfolio/learner/100/tools/notes/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(createDto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.content").value("New Note"));
    }

    @Test
    void getTodos_ShouldReturnList() throws Exception {
        TodoDto dto = new TodoDto();
        dto.setId(1L);
        dto.setTitle("Sample Todo");

        when(learnerToolsService.getTodos(100L)).thenReturn(Collections.singletonList(dto));

        mockMvc.perform(get("/api/portfolio/learner/100/tools/todos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Sample Todo"));
    }

    @Test
    void addTodo_ShouldReturnCreated() throws Exception {
        TodoDto dto = new TodoDto();
        dto.setId(1L);
        dto.setTitle("New Task");

        TodoCreateDto createDto = new TodoCreateDto();
        createDto.setTitle("New Task");
        createDto.setPriority(TodoPriority.HIGH);
        createDto.setStatus(TodoStatus.PENDING);

        when(learnerToolsService.addTodo(eq(100L), any(TodoCreateDto.class))).thenReturn(dto);

        mockMvc.perform(post("/api/portfolio/learner/100/tools/todos")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(createDto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("New Task"));
    }
}
