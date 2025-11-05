package pe.gob.serfor.mcsniffs.entity.planmanejo;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.locationtech.jts.geom.Geometry;

import lombok.Data;
import pe.gob.serfor.mcsniffs.entity.BaseEntity;
import pe.gob.serfor.mcsniffs.entity.espacial.GeometriaEntity;
import pe.gob.serfor.mcsniffs.entity.tipo.PropertyMap;

@Data
public class InventarioForestalEntity extends BaseEntity {
	Integer id;
	PlanManejoEntity planManejo;
	String correlativo;
	String tipoRegistro;
	Boolean vigente;
	LocalDate fechaInicio;
	LocalDate fechaFin;
	LocalDate fechaRealizacion;
	String estado;
	Double intensidad;
	Double porSemillero;
	Double porAprovechamiento;
	Double dcmPromedio;
	Double ticIncremento;
	Character metodologiaCarga;
	Integer idArchivo;
	InventarioForestalDetalleEntity detalle;
	List<InventarioForestalDetalleEntity> detalles;
	
	public InventarioForestalEntity() {
		this.planManejo = new PlanManejoEntity();
		this.detalle = new InventarioForestalDetalleEntity();
		this.detalles = new ArrayList<>();
		
	}
	@Data
	public static class  InventarioForestalDetalleEntity extends BaseEntity	{
		Integer correlativo;
		Integer id;
		InventarioForestalEntity cabecera;
		Integer idParcela;
		String especie;
		String parcela;
		Integer idBloque;
		String bloque;
		String unidadTrabajo;
		String faja;
		Integer idTipoBosque;
		String tipoBosque;
		String tipoRecurso;
		Integer idNombreComun;
		Integer idNombreCientifico;
		String nombreComun;
		String nombreCientifico;
		String nombreComercial;
		String nombreNativo;
		String nombreAlterno;
		String familia;
		String descripcion;
		String numeroArbol;
		String codigoArbol;
		String codigoArbolMc;
		Double dmc;
		Double dmcPropuesto;
		Double dap;
		Double alturaComercial;
		Double alturalTotal;
		String codigoCalidadFuste;
		String calidadFuste;
		Double volumen;
		Double factorForma;
		Double categoriaDiametrica;
		Integer idCategoriaVegetacion;
		String categoriaVegetacion;
		Integer idCondicionArbol;
		String condicionArbol;
		Boolean mortandad;
		String codigoEstadoFitoSanitario;
		String estadoFitoSanitario;
		String zona;
		Double x;
		Double y;
		String categoria;
		String codigoEstadoArbol;
		Double cantidad;
		String unidadMedida;
		String tipoProducto;
		LocalDate fechaTala;
		Double volumenTala;
		LocalDate fechaTrozado;
		Double volumenTrozado;
		String nota;
		String imagen;
		String audio;
		Double areaBasal;
		Double areaBasal2;
		Double areaArboles;
		Double areaArboles2;
		Double volumen2;
		
		String observacion;
		Double diametro;
		private String productoTipo;
		private Integer idInventarioCensoForestal;
		
		private GeometriaEntity geometria;
		public InventarioForestalDetalleEntity() {
			this.geometria = new GeometriaEntity();
		}
		public String cadenaRetificadaEnteros(String cadenaExcel) {
	        String cadenaEntero = "" + (int) Double.parseDouble(cadenaExcel);
	        return cadenaEntero;
	    }

		public String corrigeEntero(String cadenaExcel) {
			String cadenaEntero;
			try{
				cadenaEntero = "" + (int) Double.parseDouble(cadenaExcel);
			}catch (Exception e){
				cadenaEntero = cadenaExcel;
			}
			return cadenaEntero;
		}
	    public Integer getSridOriginal() {
	    	if(this.zona.equals("17"))
	    		return 32717;
	    	else if(this.zona.equals("18"))
	    		return 32718;
	    	else if(this.zona.equals("19"))
	    		return 32719;
	    	else return 0;
	    }
		Integer contadorCodigo;
	}
}
