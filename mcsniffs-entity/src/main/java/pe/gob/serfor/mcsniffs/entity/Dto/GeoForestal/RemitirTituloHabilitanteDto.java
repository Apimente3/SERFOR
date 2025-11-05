package pe.gob.serfor.mcsniffs.entity.Dto.GeoForestal;

import java.util.List;

import lombok.Data;

@Data
public class RemitirTituloHabilitanteDto {
    private Integer accion;
    private Integer tipoProcesoTH;
    private String motivoEnvio;
    private List<TituloHabilitanteDto> titulohabilitante;
}
