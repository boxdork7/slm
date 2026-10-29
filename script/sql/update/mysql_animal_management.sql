-- 动物精灵图管理增量脚本（MySQL）
create table if not exists b_animal
(
    id             bigint(20)   not null comment '主键id',
    tenant_id      varchar(20)  default '000000' comment '租户id',
    animal_name    varchar(100) not null comment '动物名称',
    sprite_img     varchar(500) not null comment '动物精灵图',
    frame_columns  int(4)       default 3 comment '精灵图列数',
    frame_rows     int(4)       default 2 comment '精灵图行数',
    frame_interval int(6)       default 280 comment '切帧间隔（毫秒）',
    sort_order     int(4)       default 999 comment '排序值',
    status         char(1)      default '1' comment '状态（0停用 1正常）',
    create_dept    bigint(20)   default null comment '创建部门',
    create_by      bigint(20)   default null comment '创建人',
    create_time    datetime     default current_timestamp comment '创建时间',
    update_by      bigint(20)   default null comment '更新人',
    update_time    datetime     default current_timestamp on update current_timestamp comment '更新时间',
    remark         varchar(255) default null comment '备注',
    is_deleted     char(1)      default '0' comment '是否删除（0正常 1已删除）',
    primary key (id),
    key idx_status_sort_order (status, sort_order)
) engine = innodb comment = '动物精灵图表';

insert into sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query_param,
                      is_external_link, is_cache, menu_type, visible, status, perms, icon,
                      create_dept, create_by, create_time, update_by, update_time, remark)
select 2050, '动物管理', 2000, 40, 'animal', 'business/base/animal/animal', null,
       '0', '1', 'C', '1', '1', 'base:animal:view', 'pet',
       103, 1, sysdate(), null, null, '动物精灵图管理菜单'
where not exists (select 1 from sys_menu where menu_id = 2050);

insert into sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query_param,
                      is_external_link, is_cache, menu_type, visible, status, perms, icon,
                      create_dept, create_by, create_time, update_by, update_time, remark)
select 2051, '动物查询', 2050, 1, '#', '', null,
       '0', '1', 'F', '1', '1', 'base:animal:query', '#',
       103, 1, sysdate(), null, null, ''
where not exists (select 1 from sys_menu where menu_id = 2051);

insert into sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query_param,
                      is_external_link, is_cache, menu_type, visible, status, perms, icon,
                      create_dept, create_by, create_time, update_by, update_time, remark)
select 2052, '动物新增', 2050, 2, '#', '', null,
       '0', '1', 'F', '1', '1', 'base:animal:add', '#',
       103, 1, sysdate(), null, null, ''
where not exists (select 1 from sys_menu where menu_id = 2052);

insert into sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query_param,
                      is_external_link, is_cache, menu_type, visible, status, perms, icon,
                      create_dept, create_by, create_time, update_by, update_time, remark)
select 2053, '动物修改', 2050, 3, '#', '', null,
       '0', '1', 'F', '1', '1', 'base:animal:update', '#',
       103, 1, sysdate(), null, null, ''
where not exists (select 1 from sys_menu where menu_id = 2053);

insert into sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query_param,
                      is_external_link, is_cache, menu_type, visible, status, perms, icon,
                      create_dept, create_by, create_time, update_by, update_time, remark)
select 2054, '动物删除', 2050, 4, '#', '', null,
       '0', '1', 'F', '1', '1', 'base:animal:delete', '#',
       103, 1, sysdate(), null, null, ''
where not exists (select 1 from sys_menu where menu_id = 2054);

insert into sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query_param,
                      is_external_link, is_cache, menu_type, visible, status, perms, icon,
                      create_dept, create_by, create_time, update_by, update_time, remark)
select 2055, '动物导出', 2050, 5, '#', '', null,
       '0', '1', 'F', '1', '1', 'base:animal:export', '#',
       103, 1, sysdate(), null, null, ''
where not exists (select 1 from sys_menu where menu_id = 2055);
