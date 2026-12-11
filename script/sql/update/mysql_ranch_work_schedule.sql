-- 牛马打卡上下班时间配置与下班打卡增量脚本（MySQL 8.x）
-- 先执行 mysql_animal_management.sql、mysql_daily_check_in.sql 与 mysql_ranch_overhaul.sql，本脚本可重复安全执行。
set names utf8mb4;

-- 用户上下班时间配置表；每租户每用户唯一，支持在进入草原前设置并随时调整。
create table if not exists b_user_work_schedule
(
    id               bigint      not null comment '作息配置ID',
    tenant_id        varchar(20) not null default '000000' comment '租户ID',
    user_id          bigint      not null comment '用户ID',
    work_start_time  varchar(5)  not null comment '上班时间（HH:mm）',
    work_end_time    varchar(5)  not null comment '下班时间（HH:mm）',
    reminder_enabled char(1)     not null default '1' comment '是否开启下班温柔提醒（1开启 0关闭）',
    create_dept      bigint      default null comment '创建部门',
    create_by        bigint      default null comment '创建人',
    create_time      datetime    not null default current_timestamp comment '创建时间',
    update_by        bigint      default null comment '更新人',
    update_time      datetime    not null default current_timestamp on update current_timestamp comment '更新时间',
    remark           varchar(255) default null comment '备注',
    is_deleted       char(1)     not null default '0' comment '是否删除（0正常 1已删除）',
    primary key (id),
    unique key uk_work_schedule_tenant_user (tenant_id, user_id)
) engine = InnoDB default charset = utf8mb4 collate = utf8mb4_general_ci comment = '用户上下班时间配置';

drop procedure if exists migrate_ranch_work_schedule_20261211;
delimiter //
create procedure migrate_ranch_work_schedule_20261211()
begin
    if not exists (
        select 1 from information_schema.columns
        where table_schema = database() and table_name = 'b_check_in' and column_name = 'work_start_time'
    ) then
        alter table b_check_in add column work_start_time varchar(5) default null comment '当日上班时间快照（HH:mm）' after check_in_time;
    end if;

    if not exists (
        select 1 from information_schema.columns
        where table_schema = database() and table_name = 'b_check_in' and column_name = 'work_end_time'
    ) then
        alter table b_check_in add column work_end_time varchar(5) default null comment '当日下班时间快照（HH:mm）' after work_start_time;
    end if;

    if not exists (
        select 1 from information_schema.columns
        where table_schema = database() and table_name = 'b_check_in' and column_name = 'check_out_time'
    ) then
        alter table b_check_in add column check_out_time datetime default null comment '上海时区下班打卡时间' after work_end_time;
    end if;
end //
delimiter ;

call migrate_ranch_work_schedule_20261211();
drop procedure if exists migrate_ranch_work_schedule_20261211;
