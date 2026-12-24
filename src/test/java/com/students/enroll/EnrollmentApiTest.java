package com.students.enroll;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.junit4.SpringRunner;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.Assert.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@RunWith(SpringRunner.class)
@SpringBootTest(properties = "spring.datasource.name=enrollment-api-test")
@AutoConfigureMockMvc
public class EnrollmentApiTest {
	@Autowired
	private MockMvc mvc;
	@Autowired
	private JdbcTemplate database;

	@Test
	public void unenrollingRemovesOnlyTheGivenStudent() throws Exception {
		String ada = addStudent("Ada");
		String bora = addStudent("Bora");
		long lesson = database.queryForObject("SELECT MIN(LESSON_ID) FROM LESSON", Long.class);
		String lessonName = database.queryForObject("SELECT LESSON_NAME FROM LESSON WHERE LESSON_ID = ?", String.class, lesson);

		mvc.perform(put("/enrollStudentToLesson/" + lesson).contentType(MediaType.APPLICATION_JSON)
				.content("[" + ada + "," + bora + "]")).andExpect(status().isOk());
		mvc.perform(delete("/unenrollStudentToLesson/" + lesson).contentType(MediaType.APPLICATION_JSON)
				.content("[" + ada + "]")).andExpect(status().isOk());

		mvc.perform(get("/studentsByLessonName/{name}", lessonName)).andExpect(status().isOk())
				.andExpect(jsonPath("$.length()").value(1))
				.andExpect(jsonPath("$[0].studentName").value("Bora"));
	}

	@Test
	public void deletesTheStudentNamedInThePath() throws Exception {
		addStudent("Cem");
		Long id = database.queryForObject("SELECT STUDENT_ID FROM STUDENT WHERE STUDENT_NAME = 'Cem'", Long.class);
		mvc.perform(delete("/student/" + id)).andExpect(status().isOk());
		assertEquals(0, count("Cem"));
	}

	private String addStudent(String name) throws Exception {
		String fields = "\"studentName\":\"" + name + "\",\"studentSurName\":\"Test\",\"studentsAge\":\"20\","
				+ "\"studentzEnterSystemDate\":\"2024-01-01\"";
		mvc.perform(post("/student").contentType(MediaType.APPLICATION_JSON).content("{" + fields + "}"))
				.andExpect(status().isOk());
		assertEquals(1, count(name));
		Long id = database.queryForObject("SELECT STUDENT_ID FROM STUDENT WHERE STUDENT_NAME = ?", Long.class, name);
		return "{\"studentId\":" + id + "," + fields + "}";
	}

	private int count(String name) {
		return database.queryForObject("SELECT COUNT(*) FROM STUDENT WHERE STUDENT_NAME = ?", Integer.class, name);
	}
}
