package pe.gob.serfor.mcsniffs.entity.Dto.CategoriaEspecie;

import lombok.Getter;
import lombok.Setter;
import pe.gob.serfor.mcsniffs.entity.AuditoriaEntity;

import java.io.Serializable;


@Getter
@Setter
public class CategoriaEspecieDto extends AuditoriaEntity implements Serializable {
    private Integer idCategoria;
    private String descripcion;
    private String  codigo;

}

