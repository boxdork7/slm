package plus.ruoyi.business.base.service;

import plus.ruoyi.business.base.domain.bo.CheckInAdminQueryBo;
import plus.ruoyi.business.base.domain.vo.CheckInAdminVo;
import plus.ruoyi.business.base.domain.vo.CheckInOverviewVo;
import plus.ruoyi.common.mybatis.core.page.PageQuery;
import plus.ruoyi.common.mybatis.core.page.PageResult;

/** 后台草原打卡记录查询与统计看板服务。 */
public interface ICheckInAdminService {

    /** 分页查询当前租户的打卡记录。 */
    PageResult<CheckInAdminVo> page(CheckInAdminQueryBo bo, PageQuery pageQuery);

    /** 查询当前租户草原打卡概览与近7日趋势。 */
    CheckInOverviewVo getOverview();
}
