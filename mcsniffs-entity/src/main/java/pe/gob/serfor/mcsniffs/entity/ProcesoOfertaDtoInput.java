package pe.gob.serfor.mcsniffs.entity;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class ProcesoOfertaDtoInput  {

    private Integer idProcesoOferta;
    private String descripcionEstadoProceso;
    private String numeroProceso;
    private Integer idUsuarioElimina;
    private Integer pageNum;
    private Integer pageSize;
    private String perfil;
    private String codautoridad;
    private Integer idAutoridadForestal;
    
}
