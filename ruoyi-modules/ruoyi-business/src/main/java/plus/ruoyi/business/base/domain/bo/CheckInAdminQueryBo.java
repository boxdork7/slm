package plus.ruoyi.business.base.domain.bo;

import lombok.Data;
import lombok.EqualsAndHashCode;
import plus.ruoyi.common.mybatis.core.domain.BaseEntity;

import java.io.Serial;
import java.time.LocalDate;

/** 后台打卡记录分页查询参数。 */
@Data
@EqualsAndHashCode(callSuper = true)
public class CheckInAdminQueryBo extends BaseEntity {
    @Serial
    private static final long serialVersionUID = 1L;

    /** 用户ID。 */
    private Long userId;
    /** 动物素材ID。 */
    private Long animalId;
    /** 草原区域标识。 */
    private String regionId;
    /** 工位状态码。 */
    private String moodCode;
    /** 打卡日期。 */
    private LocalDate checkInDate;
    /** 状态。 */
    private String status;
}
