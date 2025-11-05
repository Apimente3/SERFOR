package pe.gob.serfor.mcsniffs.entity.Dto.Aprovechamiento;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.util.Date;

@Data
public class ReingresoBandejaDto {
    private String numeroDocumento;
    private String razonSocial;
    private Integer idTituloHabilitante;
    private String descripcionTituloHabilitante;
    private Integer numeroCorrelativo;
    private Integer idPlanManejo;
    private String descripcionPlanManejo;
    private Integer idPlanManejoPadre;
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", timezone = "America/Lima")
    private Date fechaRegistro;

    private String descripcionEstado;
    private String codigoEstado;
    private String parcela;



}
