// 动物精灵图管理 API
import type { AnimalBo, AnimalQuery, AnimalVo } from './animalTypes'

/** 查询动物精灵图分页列表 */
export const pageAnimals = (query?: AnimalQuery): Result<PageResult<AnimalVo>> => http.get<PageResult<AnimalVo>>('/base/animal/pageAnimals', query)

/** 查询动物精灵图详情 */
export const getAnimal = (id: string | number): Result<AnimalVo> => http.get<AnimalVo>(`/base/animal/getAnimal/${id}`)

/** 新增动物精灵图 */
export const addAnimal = (data: AnimalBo): Result<string | number> => http.post<string | number>('/base/animal/addAnimal', data)

/** 修改动物精灵图 */
export const updateAnimal = (data: AnimalBo): Result<void> => http.put<void>('/base/animal/updateAnimal', data)

/** 删除动物精灵图 */
export const deleteAnimals = (ids: string | number | Array<string | number>): Result<void> => http.del<void>(`/base/animal/deleteAnimals/${ids}`)
