package pe.gob.serfor.mcsniffs.entity.Dto.Aprovechamiento;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.util.Date;

@Data
public class ReformulacionBandejaDto {
    private Integer idTituloHabilitante;
    private String descripcionTituloHabilitante;
    private Integer idPlanManejo;
    private Integer idPlanManejoPadre;
    private String parcela;
    private Integer nroSolicitud;
    private String estado;
    private String nombreCompletoElaborador;
    private String codigoUnico;


    private String codigoEstado;


    private Integer idContrato;
    private Integer idTipoPlan;
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", timezone = "America/Lima")
    private Date fechaPresentacion;
    private String codigoTramite;
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", timezone = "America/Lima")
    private Date fechaRegistro;
    private String razonSocial;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", timezone = "America/Lima")
    private Date fechaRegistroMesadepartes;
    private Integer idPlanManejoMesaPartes;
    private String codigoTipoPlan;
    private String nombreTipoPlan;
}
