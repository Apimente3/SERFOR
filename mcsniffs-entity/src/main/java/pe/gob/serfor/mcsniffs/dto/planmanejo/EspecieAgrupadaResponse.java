package pe.gob.serfor.mcsniffs.dto.planmanejo;

import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class EspecieAgrupadaResponse {

    private String especie;
    private List<DetalleEspecieResponse> detalles = new ArrayList<>();

}
