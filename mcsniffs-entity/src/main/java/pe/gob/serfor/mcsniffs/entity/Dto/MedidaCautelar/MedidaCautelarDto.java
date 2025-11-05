package pe.gob.serfor.mcsniffs.entity.Dto.MedidaCautelar;


import java.io.Serializable;

import java.util.Date;

import com.fasterxml.jackson.annotation.JsonFormat;

import lombok.Getter;
import lombok.Setter;
import pe.gob.serfor.mcsniffs.entity.AuditoriaEntity;

@Getter
@Setter
public class MedidaCautelarDto extends AuditoriaEntity implements Serializable {
  private Integer idMedidaCautelar;
  private Integer idPlanManejo;
  private String estadoPau;
  private Double area;
  private String titular;
  private String provincia;
  private String departamento;
  private String distrito;

  @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", timezone = "America/Lima")
  private Date fechaInicioSupervision;
  @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", timezone = "America/Lima")
  private Date fechaFinSupervision;

  private String numeroInforme;
  private String caducidad;
  private String sancion;
  private String medidaCautelar;
  private String medidaProvisoria;
  private String codDocSiadoResolucion;
  private String resolucionAprobacionPoa;
  private String planManejo;
  private String modalidad;
}
