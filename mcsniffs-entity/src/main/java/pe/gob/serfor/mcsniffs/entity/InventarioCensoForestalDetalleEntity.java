package pe.gob.serfor.mcsniffs.entity;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

import lombok.Data;

@Data
public class InventarioCensoForestalDetalleEntity extends AuditoriaEntity implements Serializable {
    private Integer idInventarioCensoForestalDetalle;
    private Integer idInventarioCensoForestal;
	private Integer idParcela;
	private String parcela;
	private Integer idBloque;
	private String bloque;
	private String unidadTrabajo;
	private Integer baja;
	private Integer idTipoBosque;
	private String idTipoRecurso;
	private Integer idNombreComun;
	private Integer idNombreCientifico;
	private String nombreComun;
	private String nombreCientifico;
	private String nombreNativo;
	private String nombreComercial;
	private String nombreAlterno;
	private String familia;
	private String descripcion;
	private String numeroArbol;
	private String codigoArbol;
	private String codigoArbolMc;
	private Double dmc;
	private Double dmcPropuesto;
	private Double dap;
	private Double alturaComercial;
	private Double alturaTotal;
	private Integer idCalidadFuste;
	private String codigoCalidadFuste;
	private String calidadFuste;
	private Double volumen;
	private Double factorForma;
	private Double categoriaDiametrica;
	private Integer idCategoriaVegetacion;
	private String categoriaVegetacion;
	private Integer idCondicionArbol;
	private String condicionArbol;
	private Boolean mortandad;
	private String codigoEstadoFitoSanitario;
	private String estadoFitoSanitario;
	private String zona;
	private BigDecimal coordenadaEste;
	private BigDecimal coordenaddNorte;
	private String categoria;
	private String codigoEstadoArbol;
	private Double cantidad;
	private String codigoUnidadMedida;
	private String productoTipo;
	private Date fechaTala;
	private Double volumenTala;
	private Date fechaTrozado;
	private Double volumenTrozado;
	private String nota;
	private String geometria;
	private String imagen;
	private String audio;
	private Double areaBasal;
	private Double arbolesHa;
	private Double areaBasalHa;
	private Double volumenHa;
	private Integer idUsuarioRegistro;
	private String tipoBosque;
	private String faja;
	private Integer idEstadoFitoSanitario;
	private Integer srid;
	private String unidadMedida;
	
	private Integer correlativo;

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
    public Integer getSrid() {
    	if(this.zona!=null && this.zona.equals("17"))
    		return 32717;
    	else if(this.zona!=null && this.zona.equals("18"))
    		return 32717;
    	else if(this.zona!=null && this.zona.equals("19"))
    		return 32719;
    	else return 0;
    }
}
