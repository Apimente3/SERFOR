package pe.gob.serfor.mcsniffs.dto.planmanejo;

import java.math.BigDecimal;
import java.util.List;

import org.locationtech.jts.geom.Geometry;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;

import lombok.Data;
import pe.gob.serfor.mcsniffs.dto.BaseDTO;
import pe.gob.serfor.mcsniffs.entity.util.spatial.GeoJson.GeometryDeserializer;
import pe.gob.serfor.mcsniffs.entity.util.spatial.GeoJson.GeometrySerializer;

@Data
public class InventarioCensoForestalValidarRequest extends BaseDTO {
	Boolean resultadoFinal;
	Boolean alertResultadoFinal;
	List<String> resultados;
	List<String> resultadosInterseccionUMF;
	List<String> resultadosInterseccionOrdenamiento;
	List<String> dapMayores;
	List<String> dapMayoresAlerta;
	List<String> alturaComercialmayores;
	List<String> alturaComercialmayoresAlerta;
	List<String> fueraDeParcelas;
	List<String> menoresDeDmc;
	List<String> codigosRepetidos;
	List<Parcela> parcelas;
	List<Area> areaUMF;
	List<String> calidadFustes;
	List<String> idCalidadFustes;
	List<String> categoriaVegetacions;
	List<String> idCategoriaVegetacions;
	List<Registro> registros;
	String errorParcela;
	List<String> coordenadasRepetidos;
	Integer idPermisoForestal;
	String area;

	List<String> nullUnidadMuestreo;
	List<String> nullFactorForma;
	List<String> nullDap;
	List<String> nullAlturacomercial;
	List<String> fustalesPorcentajeminimo;

	List<String> calidadFustesIncorrectos;
	List<String> idCalidadFustesIncorrectos;
	List<String> categoriaVegetacionesIncorrectos;
	List<String> idCategoriaVegetacionesIncorrectos;
	List<String> factorFormasIncorrectos;
	List<String> idComunesIncorrectos;
	List<String> idCientificosIncorrectos;

	@Data
	public static class Registro{
		String especie;
		@JsonSerialize(using = GeometrySerializer.class)
		@JsonDeserialize(using = GeometryDeserializer.class)
		Geometry geometria;
		Integer srid;
		Integer dap;
		Integer dmc;
		String condicion;
		Integer alturaComercial;
		String codigoArbol;
		String parcelaHojaCalculo;
		Integer contadorCodigo;
		BigDecimal factorForma;
	}
	@Data
	public static class Parcela{
		String numero;
		@JsonSerialize(using = GeometrySerializer.class)
		@JsonDeserialize(using = GeometryDeserializer.class)
		Geometry geometria;
		Integer srid;
	}
	@Data
	public static class Area{
		String numero;
		@JsonSerialize(using = GeometrySerializer.class)
		@JsonDeserialize(using = GeometryDeserializer.class)
		Geometry geometria;
		Integer srid;
	}	
}
