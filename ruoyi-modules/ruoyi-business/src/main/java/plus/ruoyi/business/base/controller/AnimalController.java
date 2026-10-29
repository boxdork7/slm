package plus.ruoyi.business.base.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import plus.ruoyi.business.base.domain.bo.AnimalBo;
import plus.ruoyi.business.base.domain.vo.AnimalVo;
import plus.ruoyi.business.base.service.IAnimalService;
import plus.ruoyi.common.core.constant.I18nKeys;
import plus.ruoyi.common.core.dict.DictOperType;
import plus.ruoyi.common.core.domain.R;
import plus.ruoyi.common.core.validate.AddGroup;
import plus.ruoyi.common.core.validate.EditGroup;
import plus.ruoyi.common.excel.utils.ExcelUtil;
import plus.ruoyi.common.idempotent.annotation.RepeatSubmit;
import plus.ruoyi.common.log.annotation.Log;
import plus.ruoyi.common.mybatis.core.page.PageQuery;
import plus.ruoyi.common.mybatis.core.page.PageResult;

import java.util.List;

/**
 * 动物精灵图管理
 *
 * @author 抓蛙师
 * @date 2026-10-29
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/base/animal")
public class AnimalController {

    private final IAnimalService animalService;

    /**
     * 分页查询动物精灵图列表。
     *
     * @param bo 查询条件
     * @param pageQuery 分页参数
     * @return 动物精灵图分页结果
     */
    @SaCheckPermission("base:animal:query")
    @GetMapping("/pageAnimals")
    public R<PageResult<AnimalVo>> pageAnimals(AnimalBo bo, PageQuery pageQuery) {
        return R.ok(animalService.page(bo, pageQuery));
    }

    /**
     * 获取动物精灵图详情。
     *
     * @param id 动物精灵图主键ID
     * @return 动物精灵图详情；ID无效时由参数校验拦截
     */
    @SaCheckPermission("base:animal:query")
    @GetMapping("/getAnimal/{id}")
    public R<AnimalVo> getAnimal(@NotNull(message = I18nKeys.Common.ID_REQUIRED) @PathVariable Long id) {
        return R.ok(animalService.get(id));
    }

    /**
     * 新增动物精灵图。
     *
     * @param bo 动物精灵图表单数据
     * @return 新增记录主键ID；字段不完整时由分组校验拦截
     */
    @SaCheckPermission("base:animal:add")
    @Log(title = "动物精灵图", operType = DictOperType.INSERT)
    @RepeatSubmit()
    @PostMapping("/addAnimal")
    public R<Long> addAnimal(@Validated(AddGroup.class) @RequestBody AnimalBo bo) {
        return R.ok(animalService.add(bo));
    }

    /**
     * 修改动物精灵图。
     *
     * @param bo 动物精灵图表单数据
     * @return 操作结果；记录不存在时返回业务异常
     */
    @SaCheckPermission("base:animal:update")
    @Log(title = "动物精灵图", operType = DictOperType.UPDATE)
    @RepeatSubmit()
    @PutMapping("/updateAnimal")
    public R<Void> updateAnimal(@Validated(EditGroup.class) @RequestBody AnimalBo bo) {
        return R.status(animalService.update(bo));
    }

    /**
     * 批量删除动物精灵图。
     *
     * @param ids 待删除主键ID数组
     * @return 操作结果；ID数组为空时由参数校验拦截
     */
    @SaCheckPermission("base:animal:delete")
    @Log(title = "动物精灵图", operType = DictOperType.DELETE)
    @DeleteMapping("/deleteAnimals/{ids}")
    public R<Void> deleteAnimals(@NotEmpty(message = I18nKeys.Common.ID_REQUIRED) @PathVariable Long[] ids) {
        return R.status(animalService.batchDelete(List.of(ids)));
    }

    /**
     * 导出动物精灵图列表。
     *
     * @param bo 查询条件
     * @param pageQuery 分页参数
     * @param response HTTP响应输出流
     * @return 无；数据量由分页参数限制，导出失败由全局异常处理
     */
    @SaCheckPermission("base:animal:export")
    @Log(title = "动物精灵图", operType = DictOperType.EXPORT)
    @PostMapping("/exportAnimals")
    public void exportAnimals(AnimalBo bo, PageQuery pageQuery, HttpServletResponse response) {
        ExcelUtil.exportExcel(animalService.page(bo, pageQuery).getRecords(), "动物精灵图", AnimalVo.class, response);
    }
}
