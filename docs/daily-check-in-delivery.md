# 每日打卡草原交付说明

验证日期：2026-11-27，业务日期统一使用 Asia/Shanghai。

## 已实现

- 保留原草原图片、远近云层、栅栏离场、动物精灵切帧和景深缩放。
- 保留动物素材管理。`b_animal` 仍是素材库，新增 `b_user_animal` 保存用户固定动物。
- 首次打卡从当前租户启用素材中确定一只动物并持久化，以后不再随机选取。绑定素材停用或删除时提示联系管理员，不自动换动物。
- 每日打卡以数据库唯一键兜底，重复请求返回原记录。更换区域、停用或软删除记录均不会释放当日次数。
- 区域采用主动选择的省级区域或公共草原，不调用定位接口，也不保存、返回经纬度。微信 manifest 已移除无实际用途的定位能力声明，AppID 未变更。
- 当天动物列表只含匿名场景标识、模糊昵称、精灵数据、朝向、场景坐标和本人标志。场景标识不是用户ID。
- 坐标由租户、日期、区域、用户计算并存储，素材参数也保存快照，刷新不改变位置和当日形象。
- 同屏最多200只动物；已打卡本人的动物保证在本区域列表内。这是当前渲染上限，不代表区域总人数。
- 首页包括未打卡、提交中、已打卡及时间、空草原、请求失败重试、会话过期静默恢复；前台每分钟重新检查日期。

## 登录验证

完整链路为：

`uni.login(provider=weixin) → 加密 POST /auth/userLogin → 按租户及 AppID 选择微信配置 → code2Session → 获取有效 openid → 原子读取/注册本地用户并绑定 → Sa-Token → 查询本人状态`

已通过微信官方凭据接口确认当前后台启用的 AppID/AppSecret 配对有效。随后使用微信开发者工具的真实登录 code 验证后端返回 token；再次获取新 code 登录，仍返回同一用户。测试未使用模拟 openid 替代真实登录。AppSecret、openid、token 未写入交付文档或测试脚本。

登录修复包括：

- AppID 必填，配置必须启用且属于当前租户；切换失败不能误用默认微信应用。
- 拒绝空平台身份，阻止无实现的平台分支创建无身份账号。
- 首次账号读取/注册/绑定在同一分布式锁和事务内执行；查询绑定额外包含 AppID。
- 已绑定账号删除或停用后拒绝登录，不能通过重新注册绕过停用。
- 去掉前端完整登录请求日志、构建环境对象日志和后端微信异常原文。
- 请求参数递归脱敏；错误日志扩充微信字段脱敏；平台写操作不保存请求/响应审计内容。
- P6Spy 排除平台、微信绑定和新打卡表；关闭微信 SDK/HTTP 调试及平台/绑定 Mapper 日志。
- 缓存 token 过期后清理本地会话并重新静默登录，避免应用初始化等待自身造成死锁。

## 接口

| 方法 | 地址 | 参数和用途 |
| --- | --- | --- |
| POST | `/auth/userLogin` | 沿用现有加密认证接口；`authType=miniapp`、`platform=mp-weixin`、`appid`、`platformCode` |
| GET | `/app/checkIn/getTodayCheckIn` | 本人今日状态，不写入记录 |
| POST | `/app/checkIn/addCheckIn` | JSON：`{"regionId":"public"}`；用户、日期、动物均由服务端确定 |
| GET | `/app/checkIn/listNearbyAnimals?regionId=public` | 当前租户选定区域当日可见动物 |
| GET | `/app/checkIn/listCheckInRegions` | 允许选择的区域 |
| GET | `/app/home/listNearbyAnimals?regionId=public` | 旧路径兼容，已替换为真实打卡数据并要求登录 |

所有打卡接口均要求登录。响应采用原有 `R<T>`。打卡状态包含 `checkedIn`、`checkInDate`、`checkInTime`、`regionId`、本人 `animal` 及 `newlyCheckedIn`。重复提交为成功响应，但 `newlyCheckedIn=false`。

列表条目只含 `id`、`nickname`、`spriteImg`、`frameColumns`、`frameRows`、`frameInterval`、`direction`、`positionX`、`positionY`、`frameOffset`、`animationDelay`、`isSelf`。

## 数据库

更新脚本：`script/sql/update/mysql_daily_check_in.sql`。已在当前本地 `ryplus_uni` 数据库执行；脚本可重复运行，不包含凭据或真实用户数据。

执行顺序：

1. 已有环境保留原数据；尚未安装动物管理的环境先运行 `script/sql/update/mysql_animal_management.sql`。
2. 运行 `script/sql/update/mysql_daily_check_in.sql`。
3. 部署新后端，再部署小程序。

| 表 | 主要字段 | 约束 |
| --- | --- | --- |
| `b_user_animal` | `id`、`tenant_id`、`user_id`、`animal_id`、`status`、审计和删除字段 | `UNIQUE(tenant_id,user_id)` |
| `b_check_in` | `id`、`tenant_id`、`user_id`、`check_in_date`、`check_in_time`、`user_animal_id`、`animal_id`、`region_id`、模糊昵称、素材和坐标快照、状态及审计字段 | `UNIQUE(tenant_id,user_id,check_in_date)` |

两个主键均沿用雪花ID。租户字段及唯一键字段不允许空值。区域查询索引为 `(tenant_id,region_id,check_in_date,status,is_deleted,id)`。

并发处理先获取用户级锁，再在独立事务中创建档案和打卡；如果发生唯一键冲突，回滚完成后重新读取成功记录。打卡时间在写入前截断到秒，与 MySQL `datetime` 精度一致。

## 用户动物档案管理补充

入口：后台“APP配置 → 用户动物档案”，本地页面为 `http://localhost/appConfiguration/userAnimal`。

- 支持按用户ID、绑定动物、档案状态、创建日期筛选，并查看昵称、素材预览、素材可用状态和档案详情。
- 支持修改绑定动物、档案启停状态和备注。档案所属用户、租户及创建信息不可编辑。
- 档案仍由首次打卡自动创建，后台不提供删除或重置档案操作。调整绑定只影响后续打卡，已经生成的记录和当日场景快照保持不变。
- 停用或删除的素材不能重新绑定；已有素材失效的档案仍可停用。重新启用时必须选用有效素材。
- 菜单脚本为 `script/sql/update/mysql_user_animal_menu.sql`，已在本地执行；可重复执行，沿用原动物管理对应角色的查看、查询、修改授权。
- 后台开发配置 `plus-ui/env/.env.development` 已将代理端口改为5501；`plus-ui/vite.config.ts` 移除完整环境对象日志，避免输出传输配置。

| 方法 | 管理接口 | 权限 |
| --- | --- | --- |
| GET | `/base/userAnimal/pageUserAnimals` | `base:userAnimal:query` |
| GET | `/base/userAnimal/getUserAnimal/{id}` | `base:userAnimal:query` |
| GET | `/base/userAnimal/listUserAnimalOptions` | `base:userAnimal:query` |
| PUT | `/base/userAnimal/updateUserAnimal` | `base:userAnimal:update` |

新增文件：后台 `base/controller/UserAnimalController.java`、`base/domain/bo/UserAnimalBo.java`、`base/domain/vo/UserAnimalVo.java`、`base/service/IUserAnimalService.java`、`base/service/impl/UserAnimalServiceImpl.java`；前端 `plus-ui/src/api/business/base/userAnimal/` 和 `plus-ui/src/views/business/base/userAnimal/userAnimal.vue`；测试 `ruoyi-admin/src/test/java/plus/ruoyi/business/base/service/impl/UserAnimalServiceTest.java`。原 `IUserAnimalDao` 和 `UserAnimalDaoImpl` 增加后台查询条件，两个后台语言包补充菜单名称。

验证结果：后端编译打包通过；新增5项档案单元测试与原有9项回归测试均通过；前端开发构建和新增文件ESLint通过。实际HTTP验证了管理端查询、修改、状态筛选、清空备注、跨租户拒绝、普通用户权限拒绝、非法素材拒绝、伪造所属用户无效及打卡快照不变。临时测试用户和档案已清理。浏览器验证了列表、详情、保存和空列表筛选；截图为 `output/playwright/user-animal-admin.png`。

## 开发阶段重复体验打卡

开发小程序首页在已打卡后可显示“重置今日打卡（开发）”，确认后清除本人当天测试记录、恢复关门状态，再次点击“立即打卡”即可重新体验。固定动物档案、其他日期和其他用户不受影响。此功能不取消每日唯一约束，普通重复提交仍返回原记录。

- `GET /app/checkIn/getDevelopmentResetAvailable` 返回本人是否有开发重置权限。
- `POST /app/checkIn/development/resetTodayCheckIn` 不接收用户或日期参数，仅重置登录用户当天记录。
- 仅 `dev` 且没有 `prod` profile、`GRASSLAND_DEVELOPMENT_RESET_ENABLED=true`、当前账号在 `GRASSLAND_DEVELOPMENT_ALLOWED_USERS` 白名单时可用。白名单格式为 `租户ID:用户ID`，多个用逗号分隔。
- 两项配置在 `application-dev.yml` 中默认关闭、白名单为空；真实账号由本地启动环境传入，不写入仓库。正式模式不会注册重置路由，即使误开开关也无效。
- 小程序仅在 `VITE_APP_ENV=development` 时请求能力并展示按钮，按钮仍以服务端授权为准。

新增代码：`CheckInDevelopmentController`、`ICheckInDevelopmentService`、`CheckInDevelopmentServiceImpl`、`CheckInDevelopmentServiceTest`；现有打卡 DAO 添加显式限定租户、用户和日期的测试删除方法，首页增加确认弹窗和重置交互。

本地测试启动器为被 Git 忽略的 `logs/grassland-tools/start-development-reset.ps1`，可在5501未运行时执行；它只在数据库中能唯一确定当前微信测试用户时启动，并将白名单传给子进程。普通启动不设置上述变量时，重置功能保持关闭。

验证：17项单元及回归测试通过，小程序开发构建与本次前端文件ESLint通过。临时账号完整执行两轮“打卡、重复提交、重置”，确认重置后能重新打卡、重复提交仍幂等、固定动物不变、昨日记录与其他用户记录保留、非白名单拒绝。临时账号及记录已清理。当前5501服务已为本地微信测试账号开启能力；无需新增或变更数据库表。

## 文件清单

以下路径均相对项目根目录。

新增后端：

- `ruoyi-modules/ruoyi-business/src/main/java/plus/ruoyi/business/api/app/CheckInController.java`
- 同目录 `CheckInRegionVo.java`、`CheckInStatusVo.java`、`UserAnimalVo.java`
- `ruoyi-modules/ruoyi-business/src/main/java/plus/ruoyi/business/base/domain/CheckIn.java`、`UserAnimal.java`
- 同模块 `domain/bo/CheckInBo.java`
- 同模块 `mapper/CheckInMapper.java`、`UserAnimalMapper.java`
- 同模块 `dao/ICheckInDao.java`、`IUserAnimalDao.java`
- 同模块 `dao/impl/CheckInDaoImpl.java`、`UserAnimalDaoImpl.java`
- 同模块 `service/ICheckInService.java`、`IMiniappAccountService.java`
- 同模块 `service/impl/CheckInServiceImpl.java`、`MiniappAccountServiceImpl.java`
- `ruoyi-common/ruoyi-common-web/src/main/java/plus/ruoyi/common/web/utils/SafeRequestLog.java`

修改后端：

- 同业务模块 `api/app/HomeController.java`、`NearbyAnimalVo.java`
- 同业务模块 `base/authStrategy/MiniappAuthStrategy.java`
- 同业务模块 `base/dao/IBindDao.java`、`base/dao/impl/BindDaoImpl.java`
- 同业务模块 `base/service/impl/BindServiceImpl.java`
- 同业务模块 `base/service/IAnimalService.java`、`base/service/impl/AnimalServiceImpl.java`：仅移除随机演示方法，保留管理功能。
- 同业务模块 `base/controller/PlatformController.java`
- `ruoyi-common/ruoyi-common-core/src/main/java/plus/ruoyi/common/core/domain/model/PlatformLoginBody.java`
- `ruoyi-common/ruoyi-common-web/src/main/java/plus/ruoyi/common/web/interceptor/PlusWebInvokeTimeInterceptor.java`
- `ruoyi-common/ruoyi-common-mybatis/src/main/resources/spy.properties`
- `ruoyi-modules/ruoyi-system/src/main/java/plus/ruoyi/system/monitor/service/impl/SysErrorLogServiceImpl.java`
- `ruoyi-admin/src/main/resources/application.yml`

新增移动端：

- `plus-uniapp/src/api/app/checkIn/checkInApi.ts`
- `plus-uniapp/src/api/app/checkIn/checkInTypes.ts`

修改移动端：

- `plus-uniapp/src/components/tabbar/Shome.vue`
- `plus-uniapp/src/api/app/home/homeApi.ts`、`homeTypes.ts`
- `plus-uniapp/src/api/system/core/user/userApi.ts`
- `plus-uniapp/src/stores/modules/user.ts`
- `plus-uniapp/src/composables/useAppInit.ts`、`useHttp.ts`
- `plus-uniapp/src/types/http.d.ts`
- `plus-uniapp/manifest.config.ts` 及其生成的 `src/manifest.json`
- `plus-uniapp/vite.config.ts`
- `plus-uniapp/env/.env.development`：本地开发接口统一指向5501的新后端。

新增测试和交付：

- `ruoyi-admin/src/test/java/plus/ruoyi/business/base/service/impl/CheckInServiceTest.java`
- `ruoyi-common/ruoyi-common-web/src/test/java/plus/ruoyi/common/web/utils/SafeRequestLogTest.java`
- `script/sql/update/mysql_daily_check_in.sql`
- 本文档。

## 已执行验收

- 后端编译和打包通过。
- 9项单元测试通过：重复打卡、更换区域保持原记录、固定动物、唯一键冲突回滚恢复、停用档案、非法区域、上海午夜边界、公开字段及日志脱敏。
- 微信小程序生产构建通过。
- 新增业务文件的 ESLint 检查通过。
- 真实微信登录、重新登录用户一致、失效缓存自动重新登录通过。
- 逐帧读取渲染结果确认精灵持续切帧，容器场景位置不变；扫描本次运行日志和微信产物确认未包含完整 AppSecret、openid 或登录 token。
- 真实 HTTP：匿名访问拒绝、伪造用户/日期无效、非法区域拒绝、修改租户请求头不能切换到其他租户、重复读取坐标完全一致。
- 新测试账号12路并发首次打卡全部成功，仅1次 `newlyCheckedIn=true`，库中1条打卡和1条档案；所有响应时间一致。测试账号和记录已清理。
- 微信开发者工具截图确认已打卡时间、固定动物、草原和云层展示；H5移动尺寸截图确认错误重试状态及原场景。
- 原草原8个静态资源全部已被 Git 跟踪，本次未替换图片。

运行单元测试（项目根目录，PowerShell）：

```powershell
mvn -pl ruoyi-admin -am test -DskipTests=false "-Dtest=CheckInServiceTest,SafeRequestLogTest" "-Dsurefire.failIfNoSpecifiedTests=false"
mvn -pl ruoyi-admin -am -DskipTests compile
```

本地微信开发（`plus-uniapp` 目录）：

```powershell
pnpm dev:mp-weixin
```

开发产物位于 `plus-uniapp/dist/dev/mp-weixin`。修改环境配置后必须停止并重新执行开发命令；已经运行的编译进程仍可能使用启动时缓存的旧地址。

需要一次性生成本地验收构建时（同目录）：

```powershell
pnpm build:mp-weixin --mode development
```

该产物位于 `plus-uniapp/dist/build/mp-weixin`，读取仓库内的开发配置。正式发布仍使用配置好生产域名后的 `pnpm build:mp-weixin`，不要将本地验收构建上传发布。

当前新后端运行在5501，原5500服务未替换。2026-11-27修复了小程序默认开发地址仍指向5500导致打卡接口404的问题：`env/.env.development` 的 API 地址与端口均改为5501。微信开发者工具已打开重新生成的本地验收构建，实测区域、今日状态、草原列表三个请求均访问5501并返回200，页面显示今日已打卡与本人动物。

本地新后端启动方式（项目根目录，需要已有最新JAR）：

```powershell
java -Dfile.encoding=UTF-8 -jar ruoyi-admin/target/ryplus_uni.jar --server.port=5501 --spring.profiles.active=dev --logging.file.path=./logs/checkin-runtime --spring.datasource.dynamic.p6spy=false --ruoyi.job.enabled=false
```

不要在5501已经运行时重复启动。直接在浏览器访问打卡接口不会带小程序登录令牌，此时返回401是预期认证行为；5500返回404表示连接了尚未加载新接口的旧后端。

最终小程序截图：`output/playwright/grassland-final.png`；端口修复后截图：`output/playwright/grassland-port-fixed.png`；H5移动尺寸截图：`output/playwright/grassland-h5-mobile.png`。H5已完成截图验收后停止，后台重新启动被本机自动审批策略拦截；需要预览时在 `plus-uniapp` 目录运行 `pnpm dev:h5`。

已知检查限制：全量 `pnpm type-check` 被仓库原有 `src/wd/components/wd-rich-text/components/node.vue` 解析错误阻挡；现有 `useHttp.ts` 有 `httpInstance` 先使用后定义的 ESLint 报错，`user.ts` 有旧 `no-useless-return` 报错。本次未重构这些无关模块。生产构建及新增业务文件检查成功不能替代全仓类型检查。

## 微信公众平台及上线前配置

1. 在小程序“开发管理 / 开发设置”配置真实后端 HTTPS `request` 合法域名，以及素材 HTTPS 域名。真机不能访问开发机的 `127.0.0.1`。
2. 后台平台配置继续使用当前已验证的 AppID 与对应 AppSecret，保持启用及正确租户；只在后台或受保护部署配置中管理密钥。
3. 当前本地动物素材有 `http://127.0.0.1:5500/resources/...` 地址，上线前通过原动物管理功能替换为真机可访问的 HTTPS 素材地址；无需更换素材结构。
4. 隐私保护指引按实际收集内容填写，说明用户身份用于每日去重及动物绑定；本实现无需精确定位授权。
5. 正式打包设置正确的 `VITE_APP_BASE_API`，后端使用生产配置，重新开启合法域名校验；本次未上传、发布或提交审核。
6. 至少在真机体验版复查网络域名、图片加载和微信登录。当前验收是微信开发者工具真实微信身份链路，尚未替代真机验收。

参考过的项目技能：wechat-integration、database-ops、crud-development、api-development、multi-tenant、security-guard、ui-mobile、store-mobile、bug-detective、log-audit、test-development、dev-startup、e2e-test-mobile；浏览器检查参考 playwright。
