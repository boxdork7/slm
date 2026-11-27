package plus.ruoyi.business.base.service.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import plus.ruoyi.business.base.dao.IAnimalDao;
import plus.ruoyi.business.base.dao.IUserAnimalDao;
import plus.ruoyi.business.base.domain.Animal;
import plus.ruoyi.business.base.domain.UserAnimal;
import plus.ruoyi.business.base.domain.bo.UserAnimalBo;
import plus.ruoyi.common.core.exception.ServiceException;
import plus.ruoyi.common.test.base.BaseUnitTest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.*;

@Tag("dev")
@DisplayName("用户动物档案管理边界")
class UserAnimalServiceTest extends BaseUnitTest {
    private final IUserAnimalDao profiles = mock(IUserAnimalDao.class);
    private final IAnimalDao animals = mock(IAnimalDao.class);
    private final UserAnimalServiceImpl service = new UserAnimalServiceImpl(profiles, animals);
    private UserAnimalBo request;
    private UserAnimal profile;

    @BeforeEach
    void init() {
        profile = new UserAnimal();
        profile.setId(7L);
        profile.setUserId(42L);
        profile.setAnimalId(8L);
        profile.setTenantId("tenant-a");
        profile.setIsDeleted("0");
        profile.setStatus("1");
        when(profiles.getById(7L)).thenReturn(profile);
        when(profiles.updateById(any())).thenReturn(1);
        request = new UserAnimalBo();
        request.setId(7L);
        request.setAnimalId(8L);
        request.setStatus("1");
    }

    private Animal material(String tenantId, String status) {
        Animal animal = new Animal();
        animal.setId(8L);
        animal.setTenantId(tenantId);
        animal.setStatus(status);
        animal.setSpriteImg("/animal.png");
        return animal;
    }

    @Test
    @DisplayName("编辑仅写入白名单字段，不接受请求中的用户和审计字段")
    void updateWhitelistsFields() {
        request.setUserId(99L);
        request.setCreateBy(99L);
        when(animals.getById(8L)).thenReturn(material("tenant-a", "1"));
        assertThat(service.update(request)).isEqualTo(1);
        verify(profiles).updateById(argThat(update -> update.getUserId() == null
            && update.getTenantId() == null && update.getCreateBy() == null
            && update.getIsDeleted() == null && update.getAnimalId().equals(8L)));
        assertThat(profile.getUserId()).isEqualTo(42L);
    }

    @Test
    @DisplayName("不能重新启用或绑定停用、缺失及其他租户的素材")
    void rejectsInvalidMaterials() {
        when(animals.getById(8L)).thenReturn(material("tenant-b", "1"));
        assertThatThrownBy(() -> service.update(request)).isInstanceOf(ServiceException.class);
        when(animals.getById(8L)).thenReturn(material("tenant-a", "0"));
        assertThatThrownBy(() -> service.update(request)).isInstanceOf(ServiceException.class);
        when(animals.getById(8L)).thenReturn(null);
        assertThatThrownBy(() -> service.update(request)).isInstanceOf(ServiceException.class);
        verify(profiles, never()).updateById(any());
    }

    @Test
    @DisplayName("可以停用素材已失效的原档案，绑定关系继续保留")
    void canDisableInvalidProfile() {
        request.setStatus("0");
        assertThat(service.update(request)).isEqualTo(1);
        verifyNoInteractions(animals);
        verify(profiles).updateById(argThat(update -> "0".equals(update.getStatus()) && update.getAnimalId().equals(8L)));
    }

    @Test
    @DisplayName("不存在或已删除档案不可修改")
    void rejectsMissingAndDeletedProfile() {
        profile.setIsDeleted("1");
        assertThatThrownBy(() -> service.update(request)).isInstanceOf(ServiceException.class);
        when(profiles.getById(7L)).thenReturn(null);
        assertThatThrownBy(() -> service.update(request)).isInstanceOf(ServiceException.class);
        verify(profiles, never()).updateById(any());
    }

    @Test
    @DisplayName("缺失或非法状态明确拒绝")
    void rejectsInvalidStatus() {
        request.setStatus(null);
        assertThatThrownBy(() -> service.update(request)).isInstanceOf(ServiceException.class);
        request.setStatus("2");
        assertThatThrownBy(() -> service.update(request)).isInstanceOf(ServiceException.class);
        verify(profiles, never()).updateById(any());
    }
}
