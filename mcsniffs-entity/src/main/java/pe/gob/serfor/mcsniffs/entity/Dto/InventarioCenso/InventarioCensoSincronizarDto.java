package pe.gob.serfor.mcsniffs.entity.Dto.InventarioCenso;

import lombok.Data;

@Data
public class InventarioCensoSincronizarDto {
	private Integer idPlanManejo;
	private Integer idUsuario;
    private Integer idInventarioCensoForestalDetalle;
    private Integer idInventarioCensoForestal;
	private String nombreCientifico;
	private String codigoArbol;
	private Double dap;
	private String calidadFuste;
	private Double volumen;
	private String productoTipo;
    private String tipoOperacion;
    private String nombreOperacion;
    private String nombreProducto;
}
