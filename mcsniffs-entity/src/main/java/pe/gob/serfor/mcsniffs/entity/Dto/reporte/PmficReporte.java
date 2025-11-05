package pe.gob.serfor.mcsniffs.entity.Dto.reporte;

import java.util.List;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;

@Data
@Getter
@Setter
public class PmficReporte {

    private Integer idPlanManejo;
    private List<ListaInformacion> lista;



    




    @Data
    @Getter
    @Setter
    public static class ListaInformacion{

        private String key;
        private List<ListaInformacionDetalle> value;

    }

    @Data
    @Getter
    @Setter
    public static class ListaInformacionDetalle{

        private String label;
        private String value;

    }
}
