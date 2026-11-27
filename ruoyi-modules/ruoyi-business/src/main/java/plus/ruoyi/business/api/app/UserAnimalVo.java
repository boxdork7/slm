package plus.ruoyi.business.api.app;

/** 仅供本人查看的动物档案。 */
public record UserAnimalVo(Long id, String animalName, String spriteImg, Integer frameColumns,
                           Integer frameRows, Integer frameInterval) {
}
