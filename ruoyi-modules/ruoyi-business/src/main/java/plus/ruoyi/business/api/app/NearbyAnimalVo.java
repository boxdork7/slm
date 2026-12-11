package plus.ruoyi.business.api.app;

import plus.ruoyi.common.serialmap.annotation.SerialMap;
import plus.ruoyi.common.serialmap.constant.SerialMapConstant;

/**
 * 首页草原中附近已打卡动物的渲染数据。
 *
 * @param id 场景内匿名标识，不暴露用户ID
 * @param nickname 模糊昵称
 * @param spriteImg 动物精灵图地址
 * @param frameColumns 精灵图列数
 * @param frameRows 精灵图行数
 * @param frameInterval 切帧间隔，单位毫秒
 * @param direction 动物朝向，取值 left 或 right
 * @param positionX 草原内横向位置，取值 0 到 100
 * @param positionY 草原内纵向位置，取值 0 到 100
 * @param frameOffset 动画的起始帧偏移量
 * @param animationDelay 动画启动延迟，单位毫秒
 * @param isSelf 是否当前登录用户
 * @param animalName 当日动物名称快照
 * @param checkInTime 打卡时分（HH:mm）
 * @param moodCode 今日工位状态码
 * @param moodNote 今日工位小纸条
 * @param patCount 今日收获摸摸头次数
 * @param pattedByMe 当前用户今日是否已摸过该动物
 */
public record NearbyAnimalVo(
    String id,
    String nickname,
    @SerialMap(converter = SerialMapConstant.PRESIGNED_URL) String spriteImg,
    Integer frameColumns,
    Integer frameRows,
    Integer frameInterval,
    String direction,
    Integer positionX,
    Integer positionY,
    Integer frameOffset,
    Integer animationDelay,
    boolean isSelf,
    String animalName,
    String checkInTime,
    String moodCode,
    String moodNote,
    int patCount,
    boolean pattedByMe
) {
}
