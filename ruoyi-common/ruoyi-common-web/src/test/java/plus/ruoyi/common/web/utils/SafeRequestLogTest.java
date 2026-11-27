package plus.ruoyi.common.web.utils;

import cn.hutool.extra.spring.SpringUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import plus.ruoyi.common.test.base.BaseUnitTest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mockStatic;

@Tag("dev")
@DisplayName("请求日志敏感信息脱敏")
class SafeRequestLogTest extends BaseUnitTest {
    private MockedStatic<SpringUtil> spring;

    @BeforeEach
    void init() {
        spring = mockStatic(SpringUtil.class);
        spring.when(() -> SpringUtil.getBean(ObjectMapper.class)).thenReturn(new ObjectMapper());
    }

    @AfterEach
    void cleanup() {
        spring.close();
    }

    @Test
    @DisplayName("递归隐藏密钥、身份与授权码")
    void testNestedSecrets() {
        String result = SafeRequestLog.sanitize("""
            {"regionId":"public","secret":"secret-value","rows":[{"open_id":"private-id",
            "access_token":"token-value","platformCode":"temporary-code","latitude":31.1}]}
            """);
        assertThat(result).contains("public", "[REDACTED]")
            .doesNotContain("secret-value", "private-id", "token-value", "temporary-code", "31.1");
    }

    @Test
    @DisplayName("损坏参数不回显原始请求")
    void testMalformed() {
        assertThat(SafeRequestLog.sanitize("{secret: secret-value")).isEqualTo("[参数已隐藏]");
    }
}
