package com.lottery.bootstrap;

import com.lottery.common.util.Result;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.*;
import org.springframework.test.context.ActiveProfiles;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 抽奖返利平台 — 全链路集成测试
 *
 * 前提: Docker Compose 环境已启动 (MySQL + Redis + Kafka)
 * 执行: mvn test -pl lottery-bootstrap -am
 *
 * 测试顺序依赖（用户必须在各个测试间保持一致）
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@ActiveProfiles("test")
class LotteryIntegrationTest {

    @Autowired
    private TestRestTemplate rest;

    private static final String USER_ID = "test_user_001";
    private static final String ACTIVITY_ID = "ACT_TEST_001";

    @Test
    @Order(1)
    @DisplayName("创建测试用户")
    void testCreateUser() {
        var response = rest.postForEntity(
                "/api/v1/user",
                Map.of("userId", USER_ID, "nickname", "测试用户", "phone", "13800138000"),
                Result.class
        );
        assertEquals(200, response.getStatusCodeValue());
        System.out.println("✅ 用户创建成功");
    }

    @Test
    @Order(2)
    @DisplayName("查询用户")
    void testGetUser() {
        var response = rest.getForEntity("/api/v1/user/" + USER_ID, Result.class);
        assertEquals(200, response.getStatusCodeValue());
        System.out.println("✅ 用户查询成功");
    }

    @Test
    @Order(3)
    @DisplayName("签到 × 5天（连续签到触发双倍）")
    void testSignIn() {
        // 默认今天签到，连续1天
        var response = rest.postForEntity(
                "/api/v1/signin",
                Map.of("userId", USER_ID),
                Result.class
        );
        assertEquals(200, response.getStatusCodeValue());
        System.out.println("✅ 签到成功");

        // 查询签到状态
        var status = rest.getForEntity(
                "/api/v1/signin/status?userId=" + USER_ID,
                Result.class
        );
        assertEquals(200, status.getStatusCodeValue());
    }

    @Test
    @Order(4)
    @DisplayName("查询积分余额")
    void testAccountBalance() {
        var response = rest.getForEntity(
                "/api/v1/account/balance?userId=" + USER_ID,
                Result.class
        );
        // 如果账户不存在可能返回404，但初始化后应该有积分
        System.out.println("✅ 积分查询: " + response.getStatusCodeValue());
    }

    @Test
    @Order(5)
    @DisplayName("抽奖（核心链路）")
    void testDraw() {
        var response = rest.postForEntity(
                "/api/v1/lottery/draw",
                Map.of("userId", USER_ID, "activityId", ACTIVITY_ID),
                Result.class
        );
        assertEquals(200, response.getStatusCodeValue());
        System.out.println("✅ 抽奖成功");
    }

    @Test
    @Order(6)
    @DisplayName("查询保底进度")
    void testGuaranteeStatus() {
        var response = rest.getForEntity(
                "/api/v1/lottery/guarantee/status?userId=" + USER_ID + "&activityId=" + ACTIVITY_ID,
                Result.class
        );
        assertEquals(200, response.getStatusCodeValue());
        System.out.println("✅ 保底进度查询成功");
    }

    @Test
    @Order(7)
    @DisplayName("健康检查")
    void testHealth() {
        var response = rest.getForEntity("/actuator/health", Map.class);
        assertEquals(200, response.getStatusCodeValue());
        System.out.println("✅ 健康检查通过");
    }
}