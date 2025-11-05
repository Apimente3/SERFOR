package pe.gob.serfor.mcsniffs.entity;

import java.io.Serializable;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class PlanManejoArchivo extends AuditoriaEntity implements Serializable {
   
    private Integer idPlanManejoArchivo;
    private String codigoTipoPGMF;
    private String codigoSubTipoPGMF;
    private String descripcion;
    private String observacion;
    private Integer idPlanManejo;
    private Integer idArchivo;
    private String asunto;
    private String acapite;
    private Integer conforme;
    private String detalle;

    private String nombre;
    private String extension;
    private String tipoDocumento;
    private String descTipoDocumento;
 

    

    
 
}
