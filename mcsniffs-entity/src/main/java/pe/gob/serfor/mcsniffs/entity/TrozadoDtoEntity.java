package pe.gob.serfor.mcsniffs.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@Getter
@Setter
public class TrozadoDtoEntity extends AuditoriaEntity implements Serializable {
    private Integer idTala;
    private String codigoArbol;
    private String parcelaCorta;
    private String nombreCientifico;
    private String nombreComun;
    private String este;
    private String norte;
    private BigDecimal dap;
    private BigDecimal volumen;
    private String tipo;
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", timezone = "America/Lima")
    private Date fechaTala;
    private BigDecimal volumenTala;
    
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", timezone = "America/Lima")
    private Date fechaTrozado;
    private BigDecimal volumenTrozado;
    private String estadoTala;
    private Integer idPlanManejo;
    private String tipoPlan;
    private String nombrePlan;
    private Integer idSincronizacion;
    private String tipoConsulta;
    private BigDecimal altura;
}
