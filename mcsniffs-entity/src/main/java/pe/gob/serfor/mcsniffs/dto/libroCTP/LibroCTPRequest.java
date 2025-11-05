package pe.gob.serfor.mcsniffs.dto.libroCTP;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class LibroCTPRequest {

    private Integer establecimientoId;
    private String fechaMenor;
    private String fechaMayor;
}
