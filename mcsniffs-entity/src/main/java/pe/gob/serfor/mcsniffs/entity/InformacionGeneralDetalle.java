package pe.gob.serfor.mcsniffs.entity;

import java.math.BigDecimal;

import lombok.Setter;
import lombok.Getter;
@Getter
@Setter
public class InformacionGeneralDetalle extends AuditoriaEntity{
    private Integer idInforGeneDetalle;
    private Integer idInforGeneral;
    private String codigo;
    private String descripcion;
    private String detalle;
    private String observacion;
    private String codigoInformacionDet;
    private String tipoInformacionDet;
    private Integer vigenciaDet;
    private Integer vigenciaFinalDet;
    private BigDecimal area;
}
