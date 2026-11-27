package plus.ruoyi.business.base.domain;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import plus.ruoyi.common.tenant.core.TenantEntity;

/** 用户固定动物档案；停用仍保留唯一绑定，不重新随机分配。 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("b_user_animal")
public class UserAnimal extends TenantEntity {
    @TableId
    private Long id;
    private Long userId;
    private Long animalId;
    private String status;
    private String remark;
    private String isDeleted;
}
