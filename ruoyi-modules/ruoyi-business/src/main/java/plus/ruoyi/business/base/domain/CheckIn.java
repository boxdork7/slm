package plus.ruoyi.business.base.domain;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import plus.ruoyi.common.tenant.core.TenantEntity;

import java.io.Serial;
import java.time.LocalDate;
import java.util.Date;

/** 每日打卡记录；素材、名称和坐标快照保证管理员修改素材后当日场景仍保持一致。 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("b_check_in")
public class CheckIn extends TenantEntity {
    @Serial
    private static final long serialVersionUID = 1L;

    @TableId
    private Long id;
    private Long userId;
    private LocalDate checkInDate;
    private Date checkInTime;
    /** 当日上班时间快照（HH:mm）。 */
    private String workStartTime;
    /** 当日下班时间快照（HH:mm）。 */
    private String workEndTime;
    /** 上海时区下班打卡时间。 */
    private Date checkOutTime;
    private Long userAnimalId;
    private Long animalId;
    /** 当日动物名称快照。 */
    private String animalName;
    private String regionId;
    /** 匿名场景标识，用于公开场景渲染及摸摸头定位，不暴露用户ID与记录主键。 */
    private String sceneId;
    private String publicNickname;
    private String spriteImg;
    private Integer frameColumns;
    private Integer frameRows;
    private Integer frameInterval;
    private String direction;
    private Integer positionX;
    private Integer positionY;
    private Integer frameOffset;
    private Integer animationDelay;
    /** 今日工位状态码。 */
    private String moodCode;
    /** 今日工位小纸条（可选）。 */
    private String moodNote;
    /** 当日收获的摸摸头次数。 */
    private Integer patCount;
    private String status;
    private String remark;
    private String isDeleted;
}
