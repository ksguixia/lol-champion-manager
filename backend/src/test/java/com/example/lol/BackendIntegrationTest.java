package com.example.lol;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class BackendIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void publicHeroEndpointsReturnSeededCatalogWithPagination() throws Exception {
        mockMvc.perform(get("/api/meta/forces"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(6)));

        mockMvc.perform(get("/api/meta/roles"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(6)));

        mockMvc.perform(get("/api/heroes").param("page", "0").param("size", "12"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements", greaterThanOrEqualTo(36)))
                .andExpect(jsonPath("$.content", hasSize(12)))
                .andExpect(jsonPath("$.totalPages", greaterThanOrEqualTo(3)));

        mockMvc.perform(get("/api/heroes").param("keyword", "亚索").param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].cid").value("Yasuo"));

        mockMvc.perform(get("/api/heroes").param("forceId", "1").param("size", "20"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(6));

        mockMvc.perform(get("/api/heroes/7"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("亚索"))
                .andExpect(jsonPath("$.spells", hasSize(5)));

        mockMvc.perform(get("/api/stats/overview"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.forceCount").value(6))
                .andExpect(jsonPath("$.approvedGuides", greaterThanOrEqualTo(4)))
                .andExpect(jsonPath("$.heroesByForce", hasSize(6)));
    }

    @Test
    void authRegisterLoginAndRoleProtectionWork() throws Exception {
        String username = "user_" + UUID.randomUUID().toString().substring(0, 8);
        String registerBody = """
                {"username":"%s","password":"test1234","displayName":"测试用户","email":"test@example.com"}
                """.formatted(username);
        MvcResult registerResult = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registerBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.token", notNullValue()))
                .andExpect(jsonPath("$.user.role").value("USER"))
                .andReturn();
        String userToken = JsonPath.read(registerResult.getResponse().getContentAsString(), "$.token");

        mockMvc.perform(get("/api/auth/me")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + userToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value(username));

        mockMvc.perform(post("/api/heroes")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + userToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"越权英雄","forceId":1,"roleId":1,"laneId":1,"difficulty":5}
                                """))
                .andExpect(status().isForbidden());

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"admin","password":"wrong-password"}
                                """))
                .andExpect(status().isUnauthorized());

        String adminToken = login("admin", "admin123");
        mockMvc.perform(get("/api/auth/me")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("ADMIN"));

        mockMvc.perform(get("/api/auth/me"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void adminCanCrudHeroesAndImportExportCsv() throws Exception {
        String adminToken = login("admin", "admin123");
        String cid = "Test" + UUID.randomUUID().toString().replace("-", "").substring(0, 8);

        String createBody = """
                {"cid":"%s","name":"测试英雄","title":"集成测试","forceId":1,"roleId":1,"laneId":1,
                 "difficulty":5,"description":"用于接口自动化测试"}
                """.formatted(cid);
        MvcResult createResult = mockMvc.perform(post("/api/heroes")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.cid").value(cid))
                .andExpect(jsonPath("$.spells", hasSize(5)))
                .andReturn();
        long heroId = ((Number) JsonPath.read(createResult.getResponse().getContentAsString(), "$.id")).longValue();

        String updateBody = """
                {"cid":"%s","name":"测试英雄·改","title":"集成测试更新","forceId":2,"roleId":3,"laneId":2,
                 "difficulty":7,"description":"更新后的简介"}
                """.formatted(cid);
        mockMvc.perform(put("/api/heroes/" + heroId)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("测试英雄·改"))
                .andExpect(jsonPath("$.difficulty").value(7));

        mockMvc.perform(get("/api/heroes/export.csv")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString(cid)));

        String csvCid = "Csv" + UUID.randomUUID().toString().replace("-", "").substring(0, 8);
        String csv = """
                cid,name,title,force,role,lane,difficulty,description
                %s,CSV导入英雄,导入测试,德玛西亚,战士,上单,5,通过 CSV 导入
                """.formatted(csvCid);
        MockMultipartFile csvFile = new MockMultipartFile(
                "file", "heroes.csv", "text/csv", csv.getBytes(StandardCharsets.UTF_8));
        mockMvc.perform(multipart("/api/heroes/import")
                        .file(csvFile)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.imported").value(1))
                .andExpect(jsonPath("$.errors", hasSize(0)));

        mockMvc.perform(get("/api/heroes").param("keyword", csvCid))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1));

        MvcResult importedResult = mockMvc.perform(get("/api/heroes").param("keyword", csvCid))
                .andReturn();
        long importedId = ((Number) JsonPath.read(
                importedResult.getResponse().getContentAsString(), "$.content[0].id")).longValue();
        mockMvc.perform(delete("/api/heroes/" + importedId)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken))
                .andExpect(status().isNoContent());

        mockMvc.perform(delete("/api/heroes/" + heroId)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken))
                .andExpect(status().isNoContent());

        mockMvc.perform(delete("/api/heroes/" + heroId)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken))
                .andExpect(status().isNotFound());
    }

    @Test
    void guideSubmissionReviewWorkflowAndFavoritesWork() throws Exception {
        String username = "guide_" + UUID.randomUUID().toString().substring(0, 8);
        String userToken = register(username, "test1234", "攻略作者");
        String adminToken = login("admin", "admin123");
        String guideTitle = "自动化测试攻略-" + UUID.randomUUID();

        MvcResult createGuide = mockMvc.perform(post("/api/guides")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + userToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"championId":1,"title":"%s","content":"这是自动化测试创建的攻略正文。"}
                                """.formatted(guideTitle)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("DRAFT"))
                .andReturn();
        long guideId = ((Number) JsonPath.read(createGuide.getResponse().getContentAsString(), "$.id")).longValue();

        mockMvc.perform(get("/api/guides/" + guideId))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(post("/api/guides/" + guideId + "/submit")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + userToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("PENDING"));

        mockMvc.perform(post("/api/guides/" + guideId + "/review")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + userToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"approved":true}
                                """))
                .andExpect(status().isForbidden());

        mockMvc.perform(post("/api/guides/" + guideId + "/review")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"approved":true}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("APPROVED"));

        mockMvc.perform(get("/api/guides").param("keyword", guideTitle))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].status").value("APPROVED"));

        String rejectTitle = "自动化测试待驳回-" + UUID.randomUUID();
        MvcResult rejectGuide = mockMvc.perform(post("/api/guides")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + userToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"championId":7,"title":"%s","content":"需要被驳回的攻略正文。"}
                                """.formatted(rejectTitle)))
                .andExpect(status().isCreated())
                .andReturn();
        long rejectId = ((Number) JsonPath.read(rejectGuide.getResponse().getContentAsString(), "$.id")).longValue();
        mockMvc.perform(post("/api/guides/" + rejectId + "/submit")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + userToken))
                .andExpect(status().isOk());
        mockMvc.perform(post("/api/guides/" + rejectId + "/review")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"approved":false,"reason":"内容需要补充技能连招细节"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("REJECTED"))
                .andExpect(jsonPath("$.rejectReason").value("内容需要补充技能连招细节"));
        mockMvc.perform(post("/api/guides/" + rejectId + "/submit")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + userToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("PENDING"));

        mockMvc.perform(get("/api/guides/mine")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + userToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(2));

        mockMvc.perform(delete("/api/guides/" + guideId)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken))
                .andExpect(status().isNoContent());

        mockMvc.perform(post("/api/favorites/2")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + userToken))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/favorites/ids")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + userToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));
        mockMvc.perform(delete("/api/favorites/2")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + userToken))
                .andExpect(status().isOk());
    }

    private String login(String username, String password) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"%s","password":"%s"}
                                """.formatted(username, password)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token", notNullValue()))
                .andReturn();
        return JsonPath.read(result.getResponse().getContentAsString(), "$.token");
    }

    private String register(String username, String password, String displayName) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"%s","password":"%s","displayName":"%s"}
                                """.formatted(username, password, displayName)))
                .andExpect(status().isCreated())
                .andReturn();
        return JsonPath.read(result.getResponse().getContentAsString(), "$.token");
    }
}
