package plus.ruoyi.business.base.domain;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import plus.ruoyi.common.tenant.core.TenantEntity;

import java.time.LocalDate;
import java.util.Date;

/** 每日打卡记录；素材快照保证管理员修改素材后当日场景仍保持一致。 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("b_check_in")
public class CheckIn extends TenantEntity {
    @TableId
    private Long id;
    private Long userId;
    private LocalDate checkInDate;
    private Date checkInTime;
    private Long userAnimalId;
    private Long animalId;
    private String regionId;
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
    private String status;
    private String remark;
    private String isDeleted;
}
