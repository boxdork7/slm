package plus.ruoyi.business.base.domain;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import plus.ruoyi.common.tenant.core.TenantEntity;

import java.io.Serial;

/** 用户上下班时间配置；每租户每用户唯一，用于进场前预设班次与到点温柔提醒下班。 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("b_user_work_schedule")
public class UserWorkSchedule extends TenantEntity {
    @Serial
    private static final long serialVersionUID = 1L;

    @TableId
    private Long id;
    private Long userId;
    /** 上班时间（HH:mm，如 09:00）。 */
    private String workStartTime;
    /** 下班时间（HH:mm，如 18:00）。 */
    private String workEndTime;
    /** 是否开启到点温柔提醒（1开启 0关闭）。 */
    private String reminderEnabled;
    private String remark;
    private String isDeleted;
}
