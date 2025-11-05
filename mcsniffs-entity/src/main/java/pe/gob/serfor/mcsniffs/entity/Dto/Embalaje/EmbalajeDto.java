package pe.gob.serfor.mcsniffs.entity.Dto.Embalaje;

import lombok.Getter;
import lombok.Setter;
import pe.gob.serfor.mcsniffs.entity.AuditoriaEntity;

import java.io.Serializable;


@Getter
@Setter
public class EmbalajeDto extends AuditoriaEntity implements Serializable {
    private String idEmbalaje;
    private String descripcion;

}

