package plus.ruoyi.business.base.domain;

import lombok.Getter;
import plus.ruoyi.common.core.utils.StringUtils;

import java.util.Arrays;

/**
 * 草原打工人今日工位状态枚举。
 * 统一约束服务端可接受的状态编码，避免客户端任意传入非法文案或超长标记。
 */
@Getter
public enum CheckInMood {

    /** 认真搬砖（默认状态） */
    WORK("work", "认真搬砖"),
    /** 咖啡续命 */
    COFFEE("coffee", "咖啡续命"),
    /** 快乐摸鱼 */
    MOYU("moyu", "快乐摸鱼"),
    /** 电量告急 */
    LOW_BATTERY("low_battery", "电量告急"),
    /** 沉浸专注 */
    FOCUS("focus", "沉浸专注"),
    /** 奶茶续命 */
    MILK_TEA("milk_tea", "奶茶续命"),
    /** 火力全开 */
    RUSH("rush", "火力全开"),
    /** 深夜加班 */
    OVERTIME("overtime", "深夜加班");

    private final String code;
    private final String label;

    CheckInMood(String code, String label) {
        this.code = code;
        this.label = label;
    }

    /**
     * 解析工位状态；空值回退为默认状态，非法值返回 null 供上层拒绝。
     *
     * @param code 状态码
     * @return 对应枚举，无法匹配时返回 null
     */
    public static CheckInMood resolve(String code) {
        if (StringUtils.isBlank(code)) {
            return WORK;
        }
        String normalized = code.trim();
        return Arrays.stream(values())
            .filter(item -> item.code.equals(normalized))
            .findFirst()
            .orElse(null);
    }

    /**
     * 根据状态码获取展示文案；未知历史值回退为默认文案。
     *
     * @param code 状态码
     * @return 中文标签
     */
    public static String labelOf(String code) {
        CheckInMood mood = resolve(code);
        return mood == null ? WORK.label : mood.label;
    }
}
