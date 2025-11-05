package pe.gob.serfor.mcsniffs.entity.Dto.Sincronizacion;

import java.io.Serializable;

import lombok.Data;
import pe.gob.serfor.mcsniffs.entity.PaginacionEntity;

@Data
public class TalaFiltroDto extends PaginacionEntity implements Serializable {
    private Integer idTala;
    private Integer idSincronizacion;
    private Integer numTrozado;
    private String codigoArbol;
}
