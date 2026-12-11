package plus.ruoyi.business.base.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import plus.ruoyi.business.base.domain.bo.CheckInAdminQueryBo;
import plus.ruoyi.business.base.domain.vo.CheckInAdminVo;
import plus.ruoyi.business.base.domain.vo.CheckInOverviewVo;
import plus.ruoyi.business.base.service.ICheckInAdminService;
import plus.ruoyi.common.core.dict.DictOperType;
import plus.ruoyi.common.core.domain.R;
import plus.ruoyi.common.excel.utils.ExcelUtil;
import plus.ruoyi.common.log.annotation.Log;
import plus.ruoyi.common.mybatis.core.page.PageQuery;
import plus.ruoyi.common.mybatis.core.page.PageResult;

/** 后台草原打卡记录与统计看板接口。 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/base/checkIn")
public class CheckInAdminController {
    private final ICheckInAdminService checkInAdminService;

    /**
     * 分页查询当前租户的草原打卡记录。
     *
     * @param bo 筛选条件
     * @param pageQuery 分页参数
     * @return 打卡记录分页结果
     */
    @SaCheckPermission("base:checkIn:query")
    @GetMapping("/pageCheckIns")
    public R<PageResult<CheckInAdminVo>> pageCheckIns(CheckInAdminQueryBo bo, PageQuery pageQuery) {
        return R.ok(checkInAdminService.page(bo, pageQuery));
    }

    /**
     * 查询当前租户的草原打卡概览与近7日趋势。
     *
     * @return 打卡统计概览
     */
    @SaCheckPermission("base:checkIn:query")
    @GetMapping("/getCheckInOverview")
    public R<CheckInOverviewVo> getCheckInOverview() {
        return R.ok(checkInAdminService.getOverview());
    }

    /**
     * 导出当前筛选条件下的打卡记录。
     *
     * @param bo 筛选条件
     * @param pageQuery 分页参数
     * @param response HTTP 响应输出流
     */
    @SaCheckPermission("base:checkIn:export")
    @Log(title = "草原打卡记录", operType = DictOperType.EXPORT)
    @PostMapping("/exportCheckIns")
    public void exportCheckIns(CheckInAdminQueryBo bo, PageQuery pageQuery, HttpServletResponse response) {
        ExcelUtil.exportExcel(checkInAdminService.page(bo, pageQuery).getRecords(), "草原打卡记录", CheckInAdminVo.class, response);
    }
}
