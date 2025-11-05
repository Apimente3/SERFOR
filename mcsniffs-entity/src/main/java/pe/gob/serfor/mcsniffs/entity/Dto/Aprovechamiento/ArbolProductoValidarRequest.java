package pe.gob.serfor.mcsniffs.entity.Dto.Aprovechamiento;

import java.util.List;
import lombok.Data;
import pe.gob.serfor.mcsniffs.dto.BaseDTO;

@Data
public class ArbolProductoValidarRequest extends BaseDTO {
    Boolean resultadoFinal;
	Boolean alertResultadoFinal;
	List<String> resultados;
	List<String> resultadosInterseccionUMF;
	List<String> resultadosInterseccionOrdenamiento;
	List<String> dapMayores;
	List<String> dapMayoresAlerta;
	List<String> alturaComercialmayores;
	List<String> alturaComercialmayoresAlerta;
	List<String> menoresDeDmc;
	List<String> codigosRepetidos;
	List<String> calidadFustes;
	List<String> idCalidadFustes;
	List<String> coordenadasRepetidos;
	List<String> nullFactorForma;
	List<String> nullDap;
	List<String> nullAlturacomercial;

}
