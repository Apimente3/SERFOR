package pe.gob.serfor.mcsniffs.entity;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class GuiaTransporteForestalPersonaEntity  extends AuditoriaEntity implements Serializable {
private Integer idTransporteForestal;
private Integer idtransporteForestalPerDesktop;
private String nombre;
private String repLegal;
private String ubigeo;
private String tipoDocumento;
private String numDocumento;
private String direccion;
private String numeroLic;
private String tipoPersona;
private String estado;
private Integer idSincronizacion;
   
}
