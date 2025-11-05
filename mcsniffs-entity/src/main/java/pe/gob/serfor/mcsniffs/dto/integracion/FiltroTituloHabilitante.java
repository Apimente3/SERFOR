package pe.gob.serfor.mcsniffs.dto.integracion;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class FiltroTituloHabilitante {
    private String tipoDocumento;
    private String numeroDocumento;
    private String numeroTitulohabilitante;
    private Integer idTitulohabilitante;
}
