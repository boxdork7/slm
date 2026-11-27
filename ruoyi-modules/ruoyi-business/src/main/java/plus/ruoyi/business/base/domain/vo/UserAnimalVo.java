package plus.ruoyi.business.base.domain.vo;

import io.github.linpeilie.annotations.AutoMapper;
import io.github.linpeilie.annotations.AutoMappers;
import lombok.Data;
import plus.ruoyi.business.base.domain.UserAnimal;
import plus.ruoyi.business.base.domain.bo.UserAnimalBo;
import plus.ruoyi.common.serialmap.annotation.SerialMap;
import plus.ruoyi.common.serialmap.constant.SerialMapConstant;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

/** 后台用户动物档案视图，不包含微信身份凭据或定位信息。 */
@Data
@AutoMappers({
    @AutoMapper(target = UserAnimal.class),
    @AutoMapper(target = UserAnimalBo.class)
})
public class UserAnimalVo implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    /** 档案ID。 */
    private Long id;
    /** 用户ID。 */
    private Long userId;
    /** 用户昵称。 */
    @SerialMap(converter = SerialMapConstant.USER_ID_TO_NICKNAME, source = "userId")
    private String userNickname;
    /** 绑定素材ID。 */
    private Long animalId;
    /** 当前素材名称；素材失效时仍保留绑定ID。 */
    private String animalName;
    /** 当前素材精灵图。 */
    @SerialMap(converter = SerialMapConstant.PRESIGNED_URL)
    private String spriteImg;
    /** 素材是否仍可用于后续打卡。 */
    private boolean animalAvailable;
    /** 精灵列数。 */
    private Integer frameColumns;
    /** 精灵行数。 */
    private Integer frameRows;
    /** 切帧间隔。 */
    private Integer frameInterval;
    /** 档案状态。 */
    private String status;
    /** 创建时间。 */
    private Date createTime;
    /** 更新时间。 */
    private Date updateTime;
    /** 管理备注。 */
    private String remark;
}
