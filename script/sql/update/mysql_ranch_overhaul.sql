-- 牛马打卡全面升级增量脚本（MySQL 8.x）
-- 先执行 mysql_animal_management.sql 与 mysql_daily_check_in.sql，本脚本可重复安全执行。
set names utf8mb4;

drop procedure if exists migrate_ranch_overhaul_20261208;
delimiter //
create procedure migrate_ranch_overhaul_20261208()
begin
    if not exists (
        select 1 from information_schema.columns
        where table_schema = database() and table_name = 'b_check_in' and column_name = 'scene_id'
    ) then
        alter table b_check_in add column scene_id varchar(32) default null comment '匿名场景标识' after region_id;
    end if;

    if not exists (
        select 1 from information_schema.columns
        where table_schema = database() and table_name = 'b_check_in' and column_name = 'animal_name'
    ) then
        alter table b_check_in add column animal_name varchar(100) default null comment '当日动物名称快照' after animal_id;
    end if;

    if not exists (
        select 1 from information_schema.columns
        where table_schema = database() and table_name = 'b_check_in' and column_name = 'mood_code'
    ) then
        alter table b_check_in add column mood_code varchar(32) not null default 'work' comment '今日工位状态码' after animation_delay;
    end if;

    if not exists (
        select 1 from information_schema.columns
        where table_schema = database() and table_name = 'b_check_in' and column_name = 'mood_note'
    ) then
        alter table b_check_in add column mood_note varchar(60) default null comment '今日工位小纸条' after mood_code;
    end if;

    if not exists (
        select 1 from information_schema.columns
        where table_schema = database() and table_name = 'b_check_in' and column_name = 'pat_count'
    ) then
        alter table b_check_in add column pat_count int not null default 0 comment '当日收获摸摸头次数' after mood_note;
    end if;

    if not exists (
        select 1 from information_schema.statistics
        where table_schema = database() and table_name = 'b_check_in' and index_name = 'idx_check_in_scene'
    ) then
        alter table b_check_in add key idx_check_in_scene (tenant_id, check_in_date, scene_id);
    end if;
end //
delimiter ;

call migrate_ranch_overhaul_20261208();
drop procedure if exists migrate_ranch_overhaul_20261208;

-- 回填历史打卡记录的匿名场景标识与动物名称快照，保证新旧数据体验一致。
update b_check_in
set scene_id = left(sha2(concat(tenant_id, ':', id), 256), 24)
where scene_id is null or scene_id = '';

update b_check_in c
join b_animal a on a.id = c.animal_id and a.tenant_id collate utf8mb4_general_ci = c.tenant_id collate utf8mb4_general_ci
set c.animal_name = a.animal_name
where c.animal_name is null or c.animal_name = '';

-- 草原「摸摸头」暖心互动表；唯一键保障每人每天对同一打卡动物最多摸摸头一次。
create table if not exists b_check_in_pat
(
    id             bigint      not null comment '摸摸头记录ID',
    tenant_id      varchar(20) not null default '000000' comment '租户ID',
    check_in_id    bigint      not null comment '目标打卡记录ID',
    check_in_date  date        not null comment '上海时区打卡日期',
    from_user_id   bigint      not null comment '发起摸摸头用户ID',
    target_user_id bigint      not null comment '被摸摸头用户ID',
    create_dept    bigint      default null comment '创建部门',
    create_by      bigint      default null comment '创建人',
    create_time    datetime    not null default current_timestamp comment '创建时间',
    update_by      bigint      default null comment '更新人',
    update_time    datetime    not null default current_timestamp on update current_timestamp comment '更新时间',
    remark         varchar(255) default null comment '备注',
    is_deleted     char(1)     not null default '0' comment '是否删除（0正常 1已删除）',
    primary key (id),
    unique key uk_check_in_pat_unique (tenant_id, check_in_id, from_user_id),
    key idx_check_in_pat_target (tenant_id, target_user_id, check_in_date),
    key idx_check_in_pat_from (tenant_id, from_user_id, check_in_date)
) engine = InnoDB default charset = utf8mb4 collate = utf8mb4_general_ci comment = '草原打卡摸摸头记录';

-- 后台管理新增「打卡记录」菜单，沿用动物管理父目录及角色授权。
start transaction;
set @animal_menu = (select menu_id from sys_menu where perms = 'base:animal:view' limit 1);
set @checkin_parent = coalesce((select parent_id from sys_menu where menu_id = @animal_menu), 2000);
set @checkin_order = (select coalesce(max(order_num), 0) + 10 from sys_menu where parent_id = @checkin_parent);
set @checkin_menu = coalesce(
    (select menu_id from sys_menu where perms = 'base:checkIn:view' limit 1),
    (select coalesce(max(menu_id), 0) + 1 from sys_menu)
);

insert into sys_menu (menu_id, menu_name, parent_id, order_num, path, component, is_external_link,
                      is_cache, menu_type, visible, status, perms, icon, create_dept, create_by, create_time, remark)
select @checkin_menu, '打卡记录', @checkin_parent, @checkin_order, 'checkIn',
       'business/base/checkIn/checkIn', '0', '1', 'C', '1', '1',
       'base:checkIn:view', 'calendar', 103, 1, now(), '草原每日打卡记录与统计看板'
where not exists (select 1 from sys_menu where perms = 'base:checkIn:view');

set @checkin_query = coalesce(
    (select menu_id from sys_menu where perms = 'base:checkIn:query' limit 1),
    (select coalesce(max(menu_id), 0) + 1 from sys_menu)
);
insert into sys_menu (menu_id, menu_name, parent_id, order_num, path, component, is_external_link,
                      is_cache, menu_type, visible, status, perms, icon, create_dept, create_by, create_time)
select @checkin_query, '打卡记录查询', @checkin_menu, 1, '#', '', '0', '1', 'F', '1', '1',
       'base:checkIn:query', '#', 103, 1, now()
where not exists (select 1 from sys_menu where perms = 'base:checkIn:query');

set @checkin_export = coalesce(
    (select menu_id from sys_menu where perms = 'base:checkIn:export' limit 1),
    (select coalesce(max(menu_id), 0) + 1 from sys_menu)
);
insert into sys_menu (menu_id, menu_name, parent_id, order_num, path, component, is_external_link,
                      is_cache, menu_type, visible, status, perms, icon, create_dept, create_by, create_time)
select @checkin_export, '打卡记录导出', @checkin_menu, 2, '#', '', '0', '1', 'F', '1', '1',
       'base:checkIn:export', '#', 103, 1, now()
where not exists (select 1 from sys_menu where perms = 'base:checkIn:export');

insert into sys_role_menu (role_id, menu_id)
select distinct source.role_id, @checkin_menu from sys_role_menu source
where source.menu_id = @animal_menu
  and not exists (select 1 from sys_role_menu target where target.role_id = source.role_id and target.menu_id = @checkin_menu);

insert into sys_role_menu (role_id, menu_id)
select distinct source.role_id, @checkin_query from sys_role_menu source
join sys_menu menu on menu.menu_id = source.menu_id and menu.perms = 'base:animal:query'
where not exists (select 1 from sys_role_menu target where target.role_id = source.role_id and target.menu_id = @checkin_query);

insert into sys_role_menu (role_id, menu_id)
select distinct source.role_id, @checkin_export from sys_role_menu source
join sys_menu menu on menu.menu_id = source.menu_id and menu.perms = 'base:animal:export'
where not exists (select 1 from sys_role_menu target where target.role_id = source.role_id and target.menu_id = @checkin_export);
commit;
