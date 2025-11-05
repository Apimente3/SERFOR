package pe.gob.serfor.mcsniffs.dto.integracion;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Getter;
import lombok.Setter;

import java.sql.Date;

@Getter
@Setter
public class LopLoteCodigoResponse {
    private Integer nuAnho;
    private Integer nuEstablecimientoId;
    private Integer nuCodigo;
    private Integer nuIdUsuarioRegistro;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date feFechaRegistro;
    private Integer nuIdUsuarioModificacion;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date feFechaModificacion;

}
