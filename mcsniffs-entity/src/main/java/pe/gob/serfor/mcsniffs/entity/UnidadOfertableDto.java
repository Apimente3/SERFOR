package pe.gob.serfor.mcsniffs.entity;

import java.io.Serializable;
import java.util.List;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class UnidadOfertableDto extends AuditoriaEntity implements Serializable {
    private Integer idUnidadOfertable;
    private Integer idProcesoOferta;
    private Integer idUnidadAprovechamiento;
    private Integer idUsuarioRegistro;
    private String estadoUnidadOfertable;
    private String numeroProceso;    
    List<UnidadAprovechamientoDto> listaUnidadAprovechamiento;



    
 
}
