package pe.gob.serfor.mcsniffs.dto.integracion;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;
import java.util.List;

@Getter
@Setter
public class LopLoteResponse {

    private Integer loteId;
    private String loteNumero;
    private Integer establecimientoId;
    private String loteDescripcion;
    private String loteObservaciones;
    private String especieCodigo;
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date procesoFechaInicio;
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date procesoFechaFin;
    private String estado;
    private Integer inactive;
    private Integer createdBy;
    private Integer modifyBy;
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date createdDate;
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date modifyDate;
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date produccionFechaInicio;
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date produccionFechaFin;
    private Integer tipoLoteId;
    private Integer isFinalizado;
    private String ordenProduccion;
    private String sustentoAmpliacion;
    private List<LopLoteEspecieResponse> listEspeciesLotes;
    private List<LopLoteRecuperacionResponse> listRecupetacionLotes;

}
