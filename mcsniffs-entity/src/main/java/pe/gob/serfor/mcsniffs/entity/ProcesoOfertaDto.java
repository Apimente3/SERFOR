package pe.gob.serfor.mcsniffs.entity;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonFormat;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class ProcesoOfertaDto extends AuditoriaEntity implements Serializable {
    private Integer idProcesoOferta;
    private String codigoTipoProceso;
    private String numeroProceso;
    private Date fechaPublicacion;
    private Date fechaFinalizacion;
    private String estadoProceso;
    private Integer idAutoridad;
    private String descripcionEstadoProceso;
    private String autoridad;

    List<UnidadOfertableDto> listaUnidadOfertable;
 
}
