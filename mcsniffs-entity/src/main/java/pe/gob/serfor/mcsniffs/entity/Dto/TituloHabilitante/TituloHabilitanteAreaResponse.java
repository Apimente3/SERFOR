package pe.gob.serfor.mcsniffs.entity.Dto.TituloHabilitante;

import java.math.BigDecimal;
import java.util.Map;

import lombok.Data;
import pe.gob.serfor.mcsniffs.entity.Dto.MaestraExterna.DepartamentoDto;
import pe.gob.serfor.mcsniffs.entity.Dto.MaestraExterna.DistritoDto;
import pe.gob.serfor.mcsniffs.entity.Dto.MaestraExterna.ProvinciaDto;

@Data
public class TituloHabilitanteAreaResponse {
	private Integer idTitulohabilitanteArea;
    private Integer idTitulohabilitante;
    private String tituloHabilitante;
	private Double superficie;
	private Double superficieAprobada;
	private Integer idArchivo; 
	private String tipoOrigen;
	private Integer idOrigen; 
	private Integer idUnidadAprovechamiento; 
	private String ubigeo; 
	private String estadoUa; 
	private String tipoGeometria;
    private DepartamentoDto departamento;
    private ProvinciaDto provincia;
    private DistritoDto distrito;
    private Double area;
	private Integer sridOriginal;
	private Integer sridProyectada;
	private Map<String, Object> geoJson;
	String nombreCapa;
    String colorCapa;
}
