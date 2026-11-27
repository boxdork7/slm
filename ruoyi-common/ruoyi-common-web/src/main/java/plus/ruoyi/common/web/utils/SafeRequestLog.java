package plus.ruoyi.common.web.utils;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import plus.ruoyi.common.json.utils.JsonUtils;

import java.util.Locale;
import java.util.Set;

/** 只输出已解析并递归脱敏的参数，解析失败时不回退输出原文。 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class SafeRequestLog {
    private static final Set<String> SENSITIVE = Set.of(
        "password", "oldpassword", "newpassword", "confirmpassword", "secret", "appsecret", "clientsecret",
        "token", "accesstoken", "refreshtoken", "authorization", "openid", "unionid", "sessionkey",
        "code", "platformcode", "jscode", "encrypteddata", "rawdata", "iv", "signature", "aeskey",
        "latitude", "longitude", "privatekey", "rsaprivatekey", "sm2privatekey", "apikey"
    );

    /** JSON 请求和查询参数共用脱敏规则，不可解析时只返回固定提示。 */
    public static String sanitize(String json) {
        if (json == null || json.isBlank()) {
            return "";
        }
        try {
            JsonNode node = JsonUtils.getObjectMapper().readTree(json);
            redact(node);
            return node.toString();
        } catch (Exception ignored) {
            return "[参数已隐藏]";
        }
    }

    private static void redact(JsonNode node) {
        if (node instanceof ObjectNode object) {
            object.fields().forEachRemaining(field -> {
                String key = field.getKey().replace("_", "").replace("-", "").toLowerCase(Locale.ROOT);
                if (SENSITIVE.contains(key)) {
                    object.put(field.getKey(), "[REDACTED]");
                } else {
                    redact(field.getValue());
                }
            });
        } else if (node != null && node.isArray()) {
            node.forEach(SafeRequestLog::redact);
        }
    }
}
