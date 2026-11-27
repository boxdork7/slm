-- 用户动物档案菜单；先执行 mysql_daily_check_in.sql，可重复执行。
-- 继承动物管理的父菜单和已有角色授权，不扩展原角色的查询或修改权限。
set names utf8mb4;
start transaction;
set @animal_menu = (select menu_id from sys_menu where perms = 'base:animal:view' limit 1);
set @profile_parent = coalesce((select parent_id from sys_menu where menu_id = @animal_menu), 2000);
set @profile_order = (select coalesce(max(order_num), 0) + 10 from sys_menu where parent_id = @profile_parent);
set @profile_menu = coalesce(
    (select menu_id from sys_menu where perms = 'base:userAnimal:view' limit 1),
    (select coalesce(max(menu_id), 0) + 1 from sys_menu)
);

insert into sys_menu (menu_id, menu_name, parent_id, order_num, path, component, is_external_link,
                      is_cache, menu_type, visible, status, perms, icon, create_dept, create_by, create_time, remark)
select @profile_menu, '用户动物档案', @profile_parent, @profile_order, 'userAnimal',
       'business/base/userAnimal/userAnimal', '0', '1', 'C', '1', '1',
       'base:userAnimal:view', 'user', 103, 1, now(), '用户固定动物档案管理'
where not exists (select 1 from sys_menu where perms = 'base:userAnimal:view');

set @profile_query = coalesce(
    (select menu_id from sys_menu where perms = 'base:userAnimal:query' limit 1),
    (select coalesce(max(menu_id), 0) + 1 from sys_menu)
);
insert into sys_menu (menu_id, menu_name, parent_id, order_num, path, component, is_external_link,
                      is_cache, menu_type, visible, status, perms, icon, create_dept, create_by, create_time)
select @profile_query, '用户动物档案查询', @profile_menu, 1, '#', '', '0', '1', 'F', '1', '1',
       'base:userAnimal:query', '#', 103, 1, now()
where not exists (select 1 from sys_menu where perms = 'base:userAnimal:query');

set @profile_update = coalesce(
    (select menu_id from sys_menu where perms = 'base:userAnimal:update' limit 1),
    (select coalesce(max(menu_id), 0) + 1 from sys_menu)
);
insert into sys_menu (menu_id, menu_name, parent_id, order_num, path, component, is_external_link,
                      is_cache, menu_type, visible, status, perms, icon, create_dept, create_by, create_time)
select @profile_update, '用户动物档案修改', @profile_menu, 2, '#', '', '0', '1', 'F', '1', '1',
       'base:userAnimal:update', '#', 103, 1, now()
where not exists (select 1 from sys_menu where perms = 'base:userAnimal:update');

insert into sys_role_menu (role_id, menu_id)
select distinct source.role_id, @profile_menu from sys_role_menu source
where source.menu_id = @animal_menu
  and not exists (select 1 from sys_role_menu target where target.role_id = source.role_id and target.menu_id = @profile_menu);
insert into sys_role_menu (role_id, menu_id)
select distinct source.role_id, @profile_query from sys_role_menu source
join sys_menu menu on menu.menu_id = source.menu_id and menu.perms = 'base:animal:query'
where not exists (select 1 from sys_role_menu target where target.role_id = source.role_id and target.menu_id = @profile_query);
insert into sys_role_menu (role_id, menu_id)
select distinct source.role_id, @profile_update from sys_role_menu source
join sys_menu menu on menu.menu_id = source.menu_id and menu.perms = 'base:animal:update'
where not exists (select 1 from sys_role_menu target where target.role_id = source.role_id and target.menu_id = @profile_update);
commit;
