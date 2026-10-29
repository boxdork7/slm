package plus.ruoyi.business.base.domain.vo;

import cn.idev.excel.annotation.ExcelIgnoreUnannotated;
import cn.idev.excel.annotation.ExcelProperty;
import io.github.linpeilie.annotations.AutoMapper;
import io.github.linpeilie.annotations.AutoMappers;
import lombok.Data;
import plus.ruoyi.business.base.domain.Animal;
import plus.ruoyi.business.base.domain.bo.AnimalBo;
import plus.ruoyi.common.excel.annotation.ExcelDictFormat;
import plus.ruoyi.common.excel.convert.ExcelDictConvert;
import plus.ruoyi.common.serialmap.annotation.SerialMap;
import plus.ruoyi.common.serialmap.constant.SerialMapConstant;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

/**
 * 动物精灵图视图对象 b_animal
 *
 * @author 抓蛙师
 * @date 2026-10-29
 */
@Data
@ExcelIgnoreUnannotated
@AutoMappers({
    @AutoMapper(target = Animal.class),
    @AutoMapper(target = AnimalBo.class)
})
public class AnimalVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /** 主键ID */
    @ExcelProperty(value = "主键ID")
    private Long id;

    /** 动物名称 */
    @ExcelProperty(value = "动物名称")
    private String animalName;

    /** 动物精灵图 */
    @ExcelProperty(value = "动物精灵图")
    @SerialMap(converter = SerialMapConstant.PRESIGNED_URL)
    private String spriteImg;

    /** 精灵图列数 */
    @ExcelProperty(value = "精灵图列数")
    private Integer frameColumns;

    /** 精灵图行数 */
    @ExcelProperty(value = "精灵图行数")
    private Integer frameRows;

    /** 切帧间隔（毫秒） */
    @ExcelProperty(value = "切帧间隔（毫秒）")
    private Integer frameInterval;

    /** 排序值 */
    @ExcelProperty(value = "排序值")
    private Integer sortOrder;

    /** 状态 */
    @ExcelProperty(value = "状态", converter = ExcelDictConvert.class)
    @ExcelDictFormat(dictType = "sys_enable_status")
    private String status;

    /** 创建时间 */
    @ExcelProperty(value = "创建时间")
    private Date createTime;

    /** 更新时间 */
    @ExcelProperty(value = "更新时间")
    private Date updateTime;

    /** 备注 */
    @ExcelProperty(value = "备注")
    private String remark;
}
