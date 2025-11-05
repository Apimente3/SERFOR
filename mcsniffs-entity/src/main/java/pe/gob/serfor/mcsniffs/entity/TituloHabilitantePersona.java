package pe.gob.serfor.mcsniffs.entity;

import java.io.Serializable;
import java.math.BigDecimal;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class TituloHabilitantePersona extends AuditoriaEntity implements Serializable {
   

    private Integer idPlanManejo;
    private String tipoPersona;
    private String descTipoPersona;
    private String tipoDocumento;
    private String descTipoDocumento;
    private String numeroDocumento;
    private String razonSocial;
    private String domicilioLegal;
    private String email;
    private String departamento;
    private String provincia;
    private String distrito;
    private String codigo;
    private String nombres;
    private String apellidoPaterno;
    private String apellidoMaterno;
    private String tituloHabilitante;
    private BigDecimal superficie;
    private Integer IdDepartamento;
    private String tituloPropiedad;
    private String codigoUbigeo;
 
}
