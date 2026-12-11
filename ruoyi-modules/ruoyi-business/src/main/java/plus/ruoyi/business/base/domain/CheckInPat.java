package plus.ruoyi.business.base.domain;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import plus.ruoyi.common.tenant.core.TenantEntity;

import java.io.Serial;
import java.time.LocalDate;

/** 草原「摸摸头」暖心互动记录；通过数据库唯一键防止同一用户重复给同一动物刷赞。 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("b_check_in_pat")
public class CheckInPat extends TenantEntity {
    @Serial
    private static final long serialVersionUID = 1L;

    @TableId
    private Long id;
    /** 目标打卡记录ID。 */
    private Long checkInId;
    /** 上海时区打卡日期。 */
    private LocalDate checkInDate;
    /** 发起摸摸头的用户ID。 */
    private Long fromUserId;
    /** 被摸摸头的用户ID。 */
    private Long targetUserId;
    private String remark;
    private String isDeleted;
}
