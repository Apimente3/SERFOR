package pe.gob.serfor.mcsniffs.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

@Getter
@Setter
public class TransformacionDtoEntity extends AuditoriaEntity implements Serializable {

    private Integer idOrdenProduc;
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", timezone = "America/Lima")
    private Date fechaConsumo;
    private String parcela;
    private Integer resolucion;
    private Integer nroTrozas;
    private BigDecimal volumen;
    private BigDecimal cantidad;
    private BigDecimal volumenTrans;
    private Integer idPlanManejo;
    private String tipoPlan;
    private String nombrePlan;
    private Integer idSincronizacion;
    private BigDecimal rendimiento;
    private String observacion;
}
