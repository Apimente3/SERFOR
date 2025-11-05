package pe.gob.serfor.mcsniffs.entity;

import lombok.Data;

import java.util.Arrays;

@Data
public class PlanManejoArchivoEntity {
  private Integer idPlanManejoArchivo;
  private String codigoProceso;
  private String codigoSubTipo;
  private String codigoTipo;
  private String Descripcion;
  private String observacion;
  private Integer idPlanManejo;
  private Integer idArchivo;
  private String nombre;
  private String extension;
  private String tipoDocumento;
  private String nombreArchivo;
  private String extensionArchivo;
  private String idTipoDocumento;
  private byte[] documento;
  private Boolean conforme;
  private Boolean conformeMesadePartes;
  private String asunto;
  private String acapite;
  private String detalle;
  private String item;
  private String subCodigoProceso;


  @Override
  public String toString() {
    return "PlanManejoArchivoEntity{" +
            "idPlanManejoArchivo=" + idPlanManejoArchivo +
            ", codigoProceso='" + codigoProceso + '\'' +
            ", codigoSubTipo='" + codigoSubTipo + '\'' +
            ", codigoTipo='" + codigoTipo + '\'' +
            ", Descripcion='" + Descripcion + '\'' +
            ", observacion='" + observacion + '\'' +
            ", idPlanManejo=" + idPlanManejo +
            ", idArchivo=" + idArchivo +
            ", nombre='" + nombre + '\'' +
            ", extension='" + extension + '\'' +
            ", tipoDocumento='" + tipoDocumento + '\'' +
            ", nombreArchivo='" + nombreArchivo + '\'' +
            ", extensionArchivo='" + extensionArchivo + '\'' +
            ", idTipoDocumento='" + idTipoDocumento + '\'' +
            ", documento=" + Arrays.toString(documento) +
            ", conforme=" + conforme +
            ", asunto='" + asunto + '\'' +
            ", acapite='" + acapite + '\'' +
            ", detalle='" + detalle + '\'' +
            ", item='" + item + '\'' +
            ", subCodigoProceso='" + subCodigoProceso + '\'' +
            '}';
  }
}
