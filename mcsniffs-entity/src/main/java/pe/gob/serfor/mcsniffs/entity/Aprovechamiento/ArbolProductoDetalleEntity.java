package pe.gob.serfor.mcsniffs.entity.Aprovechamiento;

import java.time.LocalDate;

import lombok.Data;
import pe.gob.serfor.mcsniffs.entity.BaseEntity;
import pe.gob.serfor.mcsniffs.entity.espacial.GeometriaEntity;

@Data
public class ArbolProductoDetalleEntity extends BaseEntity	 {
    Integer nroRegistroExcel;
    Integer id;
    Integer idArbolProducto;
    ArbolProductoEntity cabecera;
    Integer idParcela;
    String parcela;
    String unidadTrabajo;
    String faja;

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
    Double dap;
    Double alturaComercial;
    Double alturalTotal;
    String codigoCalidadFuste;
    String calidadFuste;
    Double volumen;
    Double factorForma;
    Integer idCondicionArbol;
    String condicionArbol;
    String codigoEstadoFitoSanitario;
    String estadoFitoSanitario;
    String zona;
    Double x;
    Double y;
    String codigoEstadoArbol;
    Double cantidad;
    String subProductoTipo;
    String lugarUbica;
    Double densidad;
    String codigoUnidadMedida;
    String unidadMedida;
    String productoTipo;
    LocalDate fechaTala;
    Double volumenTala;
    LocalDate fechaTrozado;
    Double volumenTrozado;
    String nota;
    String imagen;
    String audio;
    String observacion;
    private GeometriaEntity geometria;

    public ArbolProductoDetalleEntity() {
			this.geometria = new GeometriaEntity();
		}

    public String cadenaRetificadaEnteros(String cadenaExcel) {
        String cadenaEntero = "" + (int) Double.parseDouble(cadenaExcel);
        return cadenaEntero;
    }

    public String corrigeEntero(String cadenaExcel) {
        String cadenaEntero;
        try {
            cadenaEntero = "" + (int) Double.parseDouble(cadenaExcel);
        } catch (Exception e) {
            cadenaEntero = cadenaExcel;
        }
        return cadenaEntero;
    }

    public Integer getSridOriginal() {
        if (this.zona.equals("17"))
            return 32717;
        else if (this.zona.equals("18"))
            return 32718;
        else if (this.zona.equals("19"))
            return 32719;
        else
            return 0;
    }

    Integer contadorCodigo;
}
