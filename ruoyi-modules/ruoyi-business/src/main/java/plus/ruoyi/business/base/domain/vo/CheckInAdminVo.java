package plus.ruoyi.business.base.domain.vo;

import cn.idev.excel.annotation.ExcelIgnoreUnannotated;
import cn.idev.excel.annotation.ExcelProperty;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;
import plus.ruoyi.business.base.domain.CheckIn;
import plus.ruoyi.common.serialmap.annotation.SerialMap;
import plus.ruoyi.common.serialmap.constant.SerialMapConstant;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDate;
import java.util.Date;

/** 后台打卡记录管理视图。 */
@Data
@ExcelIgnoreUnannotated
@AutoMapper(target = CheckIn.class)
public class CheckInAdminVo implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    /** 打卡记录ID。 */
    private Long id;

    /** 用户ID。 */
    @ExcelProperty(value = "用户ID")
    private Long userId;

    /** 用户昵称。 */
    @ExcelProperty(value = "用户昵称")
    @SerialMap(converter = SerialMapConstant.USER_ID_TO_NICKNAME, source = "userId")
    private String userNickname;

    /** 公开模糊昵称。 */
    private String publicNickname;

    /** 打卡日期。 */
    @ExcelProperty(value = "打卡日期")
    private LocalDate checkInDate;

    /** 打卡时间（JSON 固定东八区输出）。 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Shanghai")
    private Date checkInTime;

    /** 打卡时间文本（供 Excel 导出固定东八区格式，不受 JVM 默认时区影响）。 */
    @ExcelProperty(value = "打卡时间")
    private String checkInTimeText;

    /** 草原区域ID。 */
    private String regionId;

    /** 草原区域名称。 */
    @ExcelProperty(value = "打卡草原")
    private String regionName;

    /** 动物素材ID。 */
    private Long animalId;

    /** 动物名称。 */
    @ExcelProperty(value = "绑定动物")
    private String animalName;

    /** 精灵图地址。 */
    @SerialMap(converter = SerialMapConstant.PRESIGNED_URL)
    private String spriteImg;

    /** 精灵列数。 */
    private Integer frameColumns;

    /** 精灵行数。 */
    private Integer frameRows;

    /** 切帧间隔。 */
    private Integer frameInterval;

    /** 工位状态码。 */
    private String moodCode;

    /** 工位状态名称。 */
    @ExcelProperty(value = "工位状态")
    private String moodLabel;

    /** 工位小纸条。 */
    @ExcelProperty(value = "工位小纸条")
    private String moodNote;

    /** 当日收获摸摸头次数。 */
    @ExcelProperty(value = "收获摸摸头")
    private Integer patCount;

    /** 状态。 */
    private String status;

    /** 创建时间。 */
    private Date createTime;
}
