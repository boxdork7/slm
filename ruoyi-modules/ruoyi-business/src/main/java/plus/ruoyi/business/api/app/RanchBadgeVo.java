package plus.ruoyi.business.api.app;

/** 牧场成就勋章视图。 */
public record RanchBadgeVo(
    String code,
    String name,
    String description,
    String icon,
    boolean unlocked,
    int current,
    int target
) {
}
