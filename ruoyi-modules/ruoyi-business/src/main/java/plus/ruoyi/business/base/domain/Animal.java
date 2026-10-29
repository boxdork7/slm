package plus.ruoyi.business.base.domain;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import plus.ruoyi.common.tenant.core.TenantEntity;

import java.io.Serial;

/**
 * 动物精灵图对象 b_animal
 *
 * @author 抓蛙师
 * @date 2026-10-29
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("b_animal")
public class Animal extends TenantEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    /** 主键ID */
    @TableId(value = "id")
    private Long id;

    /** 动物名称 */
    private String animalName;

    /** 动物精灵图 */
    private String spriteImg;

    /** 精灵图列数 */
    private Integer frameColumns;

    /** 精灵图行数 */
    private Integer frameRows;

    /** 切帧间隔（毫秒） */
    private Integer frameInterval;

    /** 排序值 */
    private Integer sortOrder;

    /** 状态 */
    private String status;

    /** 备注 */
    private String remark;

    /** 是否删除 */
    @TableLogic
    private String isDeleted;
}
