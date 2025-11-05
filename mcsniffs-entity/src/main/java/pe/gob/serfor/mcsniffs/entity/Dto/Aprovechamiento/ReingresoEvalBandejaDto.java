package pe.gob.serfor.mcsniffs.entity.Dto.Aprovechamiento;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.util.Date;

import lombok.Data;

@Data
public class ReingresoEvalBandejaDto {
    private String numeroDocumento;
    private String razonSocial;
    private String codigoTramite;
    private Integer idTituloHabilitante;
    private String descripcionTituloHabilitante;
    private Integer numeroCorrelativo;
    private Integer idPlanManejo;
    private String descripcionPlanManejo;
    private Integer idPlanManejoPadre;
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", timezone = "America/Lima")
    private Date fechaRegistro;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", timezone = "America/Lima")
    private Date fechaRegistroMesadepartes;

    private String descripcionEstado;
    private String codigoEstado;
}
