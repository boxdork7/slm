// 用户动物档案管理接口
import type { AnimalVo } from '@/api/business/base/animal/animalTypes'
import type { UserAnimalBo, UserAnimalQuery, UserAnimalVo } from './userAnimalTypes'

/** 分页查询当前租户的用户动物档案。 */
export const pageUserAnimals = (query: UserAnimalQuery): Result<PageResult<UserAnimalVo>> =>
  http.get<PageResult<UserAnimalVo>>('/base/userAnimal/pageUserAnimals', query)

/** 查询用户动物档案详情。 */
export const getUserAnimal = (id: string | number): Result<UserAnimalVo> => http.get<UserAnimalVo>(`/base/userAnimal/getUserAnimal/${id}`)

/** 更新动物绑定、档案状态和备注。 */
export const updateUserAnimal = (data: UserAnimalBo): Result<void> => http.put<void>('/base/userAnimal/updateUserAnimal', data)

/** 查询档案管理可见的素材选项。 */
export const listUserAnimalOptions = (): Result<AnimalVo[]> => http.get<AnimalVo[]>('/base/userAnimal/listUserAnimalOptions')
