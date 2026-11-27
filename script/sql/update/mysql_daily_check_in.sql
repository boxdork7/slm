-- 每日打卡草原增量脚本；先执行 mysql_animal_management.sql，再执行本文件。
-- 不保存经纬度，区域仅为用户主动选择的省级区域或公共草原。
create table if not exists b_user_animal
(
    id bigint not null comment '用户动物档案ID',
    tenant_id varchar(20) not null default '000000' comment '租户ID',
    user_id bigint not null comment '用户ID',
    animal_id bigint not null comment '公共动物素材ID',
    status char(1) not null default '1' comment '状态（1正常 0停用）',
    create_dept bigint default null comment '创建部门',
    create_by bigint default null comment '创建人',
    create_time datetime not null default current_timestamp comment '创建时间',
    update_by bigint default null comment '更新人',
    update_time datetime not null default current_timestamp on update current_timestamp comment '更新时间',
    remark varchar(255) default null comment '备注',
    is_deleted char(1) not null default '0' comment '是否删除（0正常 1已删除）',
    primary key (id),
    unique key uk_user_animal_tenant_user (tenant_id, user_id),
    key idx_user_animal_material (tenant_id, animal_id)
) engine = InnoDB default charset = utf8mb4 comment = '用户固定动物档案';

create table if not exists b_check_in
(
    id bigint not null comment '打卡记录ID',
    tenant_id varchar(20) not null default '000000' comment '租户ID',
    user_id bigint not null comment '用户ID',
    check_in_date date not null comment '上海时区打卡日期',
    check_in_time datetime not null comment '上海时区打卡时间',
    user_animal_id bigint not null comment '用户动物档案ID',
    animal_id bigint not null comment '公共动物素材ID',
    region_id varchar(16) not null comment '省级区域或公共草原标识',
    public_nickname varchar(32) not null comment '模糊昵称',
    sprite_img varchar(500) not null comment '当日动物精灵图快照',
    frame_columns int not null comment '精灵列数快照',
    frame_rows int not null comment '精灵行数快照',
    frame_interval int not null comment '切帧间隔快照',
    direction varchar(5) not null comment '场景朝向',
    position_x int not null comment '场景横坐标百分比',
    position_y int not null comment '场景纵坐标百分比',
    frame_offset int not null comment '起始动画帧',
    animation_delay int not null comment '动画延迟毫秒',
    status char(1) not null default '1' comment '状态（1正常 0停用）',
    create_dept bigint default null comment '创建部门',
    create_by bigint default null comment '创建人',
    create_time datetime not null default current_timestamp comment '创建时间',
    update_by bigint default null comment '更新人',
    update_time datetime not null default current_timestamp on update current_timestamp comment '更新时间',
    remark varchar(255) default null comment '备注',
    is_deleted char(1) not null default '0' comment '是否删除（0正常 1已删除）',
    primary key (id),
    -- 不把状态、区域或删除标记纳入唯一键，换区域或停用也不能再次打卡。
    unique key uk_check_in_tenant_user_date (tenant_id, user_id, check_in_date),
    key idx_check_in_region_date (tenant_id, region_id, check_in_date, status, is_deleted, id)
) engine = InnoDB default charset = utf8mb4 comment = '每日打卡记录';
