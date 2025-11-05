package pe.gob.serfor.mcsniffs.entity.titulohabilitante;

import java.util.List;

import lombok.Data;

@Data
public class RemitirTituloHabilianteGeoforestalEntity {
    private String accion;
    private Integer tipoProcesoTH;
    private String motivoEnvio;
    private List<RemitirTituloHabilitanteEntity> titulohabilitante;
}
