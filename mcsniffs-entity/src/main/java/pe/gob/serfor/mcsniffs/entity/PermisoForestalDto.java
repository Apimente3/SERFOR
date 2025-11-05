package pe.gob.serfor.mcsniffs.entity;

import java.io.Serializable;
import java.util.Date;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Data
public class PermisoForestalDto extends AuditoriaEntity implements Serializable {
    private Integer idTituloHabilitante;
    private String codigoEstado;
    private String descCodigoEstado;
    private Date fechaInicioTramite;
    private Date fechaFinTramite;
    private String dias;
    private String tipoPersona;
    private String descTipoPersona;
    private String nombres;
    private String razonSocial;
    private String tipoPermiso;
    
}
