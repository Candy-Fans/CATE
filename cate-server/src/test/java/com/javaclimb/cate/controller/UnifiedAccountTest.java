package com.javaclimb.cate.controller;

import com.javaclimb.cate.service.RegistrationCaptchaService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Opt in only on an isolated database initialized with sql/cate.sql. Each test rolls back its data. */
@SpringBootTest
@AutoConfigureMockMvc(addFilters = false) // Skip servlet-only Druid metrics; SaInterceptor remains active.
@Transactional
@EnabledIfEnvironmentVariable(named = "CATE_V11_INTEGRATION", matches = "true")
class UnifiedAccountTest {
    @Autowired MockMvc mvc;
    @Autowired JdbcTemplate db;
    @MockBean RegistrationCaptchaService captchas;

    @BeforeEach
    void isolatedDatabase() {
        assertEquals("cate_demo_v112", db.queryForObject("SELECT DATABASE()", String.class));
    }

    private String login(String name) throws Exception {
        return mvc.perform(post("/consumer/login").param("username", name).param("password", "123456"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.password").doesNotExist()).andExpect(header().exists("satoken"))
                .andReturn().getResponse().getHeader("satoken");
    }

    @Test
    void registrationAlwaysGrantsOnlyTheBaseRole() throws Exception {
        when(captchas.consume(any(), eq("id"), eq("ABCDE"))).thenReturn(true);
        mvc.perform(post("/consumer/add").param("captchaId", "id").param("captchaCode", "ABCDE")
                .param("username", "New-Demo").param("password", "123456")
                .param("roleIds", "1").param("status", "1")).andExpect(jsonPath("$.code").value(1));
        mvc.perform(get("/auth/me").header("satoken", login("NEW-DEMO")))
                .andExpect(jsonPath("$.data.user.username").value("new-demo"))
                .andExpect(jsonPath("$.data.user.nickname", startsWith("美食用户")))
                .andExpect(jsonPath("$.data.roles", contains("user")))
                .andExpect(jsonPath("$.data.canAccessAdmin").value(false));
    }

    @Test
    void profileEditsChangeOnlyPublicNicknameAndNeverExposeLoginName() throws Exception {
        String student = login("student");
        mvc.perform(post("/consumer/update").header("satoken", student).param("id", "4")
                .param("nickname", "食堂小白_2").param("status", "1").param("roleIds", "1"))
                .andExpect(jsonPath("$.code").value(1));
        mvc.perform(get("/auth/me").header("satoken", login("student")))
                .andExpect(jsonPath("$.data.user.username").value("student"))
                .andExpect(jsonPath("$.data.user.nickname").value("食堂小白_2"))
                .andExpect(jsonPath("$.data.user.createTime").isNotEmpty())
                .andExpect(jsonPath("$.data.roles", contains("user")));
        mvc.perform(get("/consumer/publicInfo").param("id", "4"))
                .andExpect(jsonPath("$", aMapWithSize(2)))
                .andExpect(jsonPath("$.nickname").value("食堂小白_2"))
                .andExpect(jsonPath("$.avatar").value("/img/user.jpg"))
                .andExpect(jsonPath("$.username").doesNotExist());
    }

    @Test
    void newAccountFormatAndCaseInsensitiveUniqueness() throws Exception {
        when(captchas.consume(any(), eq("id"), eq("ABCDE"))).thenReturn(true);
        for (String name : new String[]{"ab", " 食堂", "123", "1abc", "食堂小白", "a b", "abc ", "ab$", "a12345678901234567890"}) {
            mvc.perform(post("/consumer/add").param("captchaId", "id").param("captchaCode", "ABCDE")
                    .param("username", name).param("password", "123456")).andExpect(status().isBadRequest());
        }
        mvc.perform(post("/consumer/add").param("captchaId", "id").param("captchaCode", "ABCDE")
                .param("username", "Student").param("password", "123456")).andExpect(jsonPath("$.code").value(0));
    }

    @Test
    void legacyAccountsCanLoginAndShareNicknamesButNeitherAdminNorOwnerCanRename() throws Exception {
        db.update("UPDATE consumer SET username='老用户' WHERE id=4");
        String student = login("老用户"), admin = login("demo-admin");
        for (String token : new String[]{student, admin}) {
            mvc.perform(post("/consumer/update").header("satoken", token).param("id", "4")
                    .param("username", "other-name").param("nickname", "小白")).andExpect(status().isBadRequest());
        }
        for (String nickname : new String[]{"", "张", "校园官方", "系统管理员", "A_d-Min", "--", "张 三", "abcdefghijklmnopqrstu"}) {
            mvc.perform(post("/consumer/update").header("satoken", student).param("id", "4")
                    .param("nickname", nickname)).andExpect(status().isBadRequest());
        }
        for (String id : new String[]{"3", "4"}) {
            mvc.perform(post("/consumer/update").header("satoken", admin).param("id", id)
                    .param("nickname", "大橘")).andExpect(jsonPath("$.code").value(1));
        }
        mvc.perform(get("/auth/me").header("satoken", login("老用户")))
                .andExpect(jsonPath("$.data.user.nickname").value("大橘"));
    }

    @Test
    void rolesTakeEffectOnTheNextRequest() throws Exception {
        mvc.perform(get("/auth/me")).andExpect(status().isUnauthorized());
        String student = login("student"), admin = login("demo-admin");
        mvc.perform(get("/admin/role/list").header("satoken", student)).andExpect(status().isForbidden());
        mvc.perform(post("/admin/user/roles").header("satoken", admin).param("userId", "4").param("roleIds", "2"))
                .andExpect(status().isOk());
        mvc.perform(get("/auth/me").header("satoken", student)).andExpect(jsonPath("$.data.canAccessAdmin").value(true))
                .andExpect(jsonPath("$.data.roles", containsInAnyOrder("user", "operator")))
                .andExpect(jsonPath("$.data.permissions", hasItem("food:edit")))
                .andExpect(jsonPath("$.data.user.phoneNum").doesNotExist());
        mvc.perform(post("/admin/user/roles").header("satoken", student).param("userId", "4").param("roleIds", "1"))
                .andExpect(status().isForbidden());
        mvc.perform(post("/admin/user/roles").header("satoken", admin).param("userId", "4").param("roleIds", "4"))
                .andExpect(status().isOk());
        mvc.perform(get("/food/allFood").header("satoken", student)).andExpect(status().isForbidden());
        mvc.perform(get("/auth/me").header("satoken", student)).andExpect(jsonPath("$.data.menus", empty()));
    }

    @Test
    void disabledAccountAndLogoutInvalidateSessions() throws Exception {
        String admin = login("demo-admin"), user = login("student");
        mvc.perform(post("/admin/user/status").header("satoken", admin).param("userId", "4").param("status", "1"))
                .andExpect(status().isOk());
        mvc.perform(get("/auth/me").header("satoken", user)).andExpect(status().isUnauthorized());
        mvc.perform(post("/consumer/login").param("username", "student").param("password", "123456"))
                .andExpect(status().isForbidden());
        mvc.perform(post("/consumer/logout").header("satoken", admin)).andExpect(status().isOk());
        mvc.perform(get("/auth/me").header("satoken", admin)).andExpect(status().isUnauthorized());
    }

    @Test
    void rejectsMultipleInvalidOrDisabledRolesWithoutChangingAssignments() throws Exception {
        String admin = login("demo-admin");
        db.update("UPDATE `role` SET status=1 WHERE id=3");
        for (String ids : new String[]{"2,1", "1,2,4", "", "9999", "3"}) {
            mvc.perform(post("/admin/user/roles").header("satoken", admin).param("userId", "2").param("roleIds", ids))
                    .andExpect(status().isBadRequest());
        }
        mvc.perform(get("/admin/user/roleIds").header("satoken", admin).param("userId", "2"))
                .andExpect(jsonPath("$.data", containsInAnyOrder(2, 4)));
    }

    @Test
    void legacyAssignmentsRemainUntilExplicitReplacement() throws Exception {
        String admin = login("demo-admin");
        db.update("INSERT INTO user_role (user_id,role_id) VALUES (2,3)");
        mvc.perform(get("/consumer/allConsumer").header("satoken", admin))
                .andExpect(jsonPath("$[0].roleNames", contains("超级管理员")))
                .andExpect(jsonPath("$[1].roleNames", containsInAnyOrder("运营", "只读管理员")))
                .andExpect(jsonPath("$[3].roleNames", contains("普通用户")));
        mvc.perform(get("/admin/user/roleIds").header("satoken", admin).param("userId", "2"))
                .andExpect(jsonPath("$.data", containsInAnyOrder(2, 3, 4)));
        mvc.perform(post("/admin/user/roles").header("satoken", admin).param("userId", "2").param("roleIds", "4,3"))
                .andExpect(status().isOk());
        mvc.perform(get("/admin/user/roleIds").header("satoken", admin).param("userId", "2"))
                .andExpect(jsonPath("$.data", containsInAnyOrder(3, 4)));
    }

    @Test
    void cannotChangeOwnIdentityDisableOrDeleteSelfEvenWithAnotherSuper() throws Exception {
        String admin = login("demo-admin");
        mvc.perform(post("/admin/user/roles").header("satoken", admin).param("userId", "4").param("roleIds", "1"))
                .andExpect(status().isOk());
        mvc.perform(post("/admin/user/status").header("satoken", admin).param("userId", "1").param("status", "1"))
                .andExpect(status().isForbidden());
        mvc.perform(post("/admin/user/roles").header("satoken", admin).param("userId", "1").param("roleIds", "4"))
                .andExpect(status().isForbidden());
        mvc.perform(post("/consumer/delete").header("satoken", admin).param("id", "1")).andExpect(status().isForbidden());
        mvc.perform(get("/auth/me").header("satoken", admin)).andExpect(jsonPath("$.data.roles", hasItem("super")));
    }

    @Test
    void lastSuperCannotBeRemovedDisabledOrDemotedByAnotherAuthorizedUser() throws Exception {
        // 授予运营临时管理权限，单独验证最后一位超管保护，不依赖本人校验。
        db.update("INSERT INTO role_menu (role_id,menu_id) VALUES (2,12),(2,39),(2,40)");
        String ops = login("ops");
        mvc.perform(post("/admin/user/status").header("satoken", ops).param("userId", "1").param("status", "1"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.msg").value("至少保留一个有效超级管理员"));
        mvc.perform(post("/admin/user/roles").header("satoken", ops).param("userId", "1").param("roleIds", "4"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.msg").value("至少保留一个有效超级管理员"));
        mvc.perform(post("/consumer/delete").header("satoken", ops).param("id", "1"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.msg").value("至少保留一个有效超级管理员"));
        String admin = login("demo-admin");
        mvc.perform(post("/admin/role/update").header("satoken", admin).param("id", "1").param("status", "1"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void windowManagementAndCanteenFiltering() throws Exception {
        String guest = login("guest"), ops = login("ops");
        mvc.perform(post("/foodWindow/add").header("satoken", guest)).andExpect(status().isForbidden());
        mvc.perform(post("/foodWindow/add").header("satoken", ops).param("name", "demo-window")
                .param("canteenCode", "0").param("pic", "").param("introduction", ""))
                .andExpect(jsonPath("$.code").value(1));
        String id = db.queryForObject("SELECT id FROM food_window WHERE name='demo-window'", String.class);
        mvc.perform(post("/foodWindow/update").header("satoken", ops).param("id", id).param("name", "demo-window")
                .param("canteenCode", "1").param("introduction", "")).andExpect(jsonPath("$.code").value(1));
        mvc.perform(get("/foodWindow/foodWindowOfCanteen").param("canteenCode", "1"))
                .andExpect(jsonPath("$[*].name", hasItem("demo-window"))).andExpect(jsonPath("$[0].sex").doesNotExist());
        mvc.perform(get("/foodWindow/foodWindowOfCanteen").param("canteenCode", "0"))
                .andExpect(jsonPath("$[*].name", not(hasItem("demo-window"))));
        mvc.perform(get("/foodWindow/foodWindowOfCanteen").param("canteenCode", "2")).andExpect(status().isBadRequest());
        mvc.perform(post("/food/update").header("satoken", ops).param("id", "33").param("name", "demo")
                .param("introduction", "").param("price", "5")).andExpect(jsonPath("$.code").value(1));
    }

    @Test
    void adminsCanUseThePortalAsThemselves() throws Exception {
        String admin = login("demo-admin");
        mvc.perform(post("/collect/add").header("satoken", admin).param("userId", "4").param("foodId", "33")
                .param("type", "0")).andExpect(status().isForbidden());
        for (String path : new String[]{"/collect/add", "/comment/add", "/mark/add"}) {
            mvc.perform(post(path).header("satoken", admin).param("userId", "1").param("consumerId", "1")
                    .param("type", "0").param("typeS", "0").param("foodId", "33").param("content", "demo")
                    .param("score", "8")).andExpect(jsonPath("$.code").value(1));
        }
        mvc.perform(get("/collect/topRecommendOfUserId").header("satoken", admin).param("userId", "1"))
                .andExpect(status().isOk()).andExpect(jsonPath("$").isArray());
    }
}
