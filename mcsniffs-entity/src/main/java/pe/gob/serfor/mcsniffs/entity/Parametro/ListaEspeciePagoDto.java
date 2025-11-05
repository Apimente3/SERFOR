package pe.gob.serfor.mcsniffs.entity.Parametro;

import lombok.Data;

@Data
public class ListaEspeciePagoDto {

    private Integer idCodigoEspecie;
    private String nombreComun;
    private String nombreCientifico;
    private String familia;
    private String dmc;
    private String grupoComercial;
    private String nombreNativo;
    private String categoria;
    private String volumen;
    private String valorVen;
    private String pagoDa;
    private String descuentoTotal;
    private String montoFinal;
    private String fechaComprobante;
    private String observacion;
    private Integer total;
    
 
}
