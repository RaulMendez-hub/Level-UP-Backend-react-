package cl.levelup.backend.dto;

import cl.levelup.backend.domain.DatosEntrega;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Datos de despacho del pedido (mismos campos y reglas que el formulario de checkout). */
public record DatosEntregaDto(
        @NotBlank(message = "Ingresa el nombre de quien recibe.")
        @Size(max = 100, message = "El nombre es demasiado largo.")
        String nombre,

        @NotBlank(message = "Ingresa un correo electrónico válido.")
        @Pattern(regexp = Validaciones.EMAIL, message = "Ingresa un correo electrónico válido.")
        @Size(max = 150, message = "El correo es demasiado largo.")
        String email,

        @Schema(example = "+56 9 1234 5678")
        @NotBlank(message = "Ingresa un teléfono válido, por ejemplo +56 9 1234 5678.")
        @Pattern(regexp = Validaciones.TELEFONO, message = "Ingresa un teléfono válido, por ejemplo +56 9 1234 5678.")
        String telefono,

        @NotBlank(message = "Selecciona la región.") String region,
        @NotBlank(message = "Ingresa la comuna.") @Size(max = 100, message = "La comuna es demasiado larga.") String comuna,
        @NotBlank(message = "Ingresa la calle.") @Size(max = 150, message = "La calle es demasiado larga.") String calle,
        @NotBlank(message = "Ingresa el número.") @Size(max = 20, message = "El número es demasiado largo.") String numero,
        @Size(max = 50, message = "El departamento es demasiado largo.") String departamento,
        @Size(max = 500, message = "Las referencias son demasiado largas.") String referencias) {

    public static DatosEntregaDto desde(DatosEntrega e) {
        return new DatosEntregaDto(e.getNombre(), e.getEmail(), e.getTelefono(), e.getRegion(), e.getComuna(),
                e.getCalle(), e.getNumero(), e.getDepartamento(), e.getReferencias());
    }

    public DatosEntrega aEntidad() {
        DatosEntrega entrega = new DatosEntrega();
        entrega.setNombre(nombre.trim());
        entrega.setEmail(email.trim());
        entrega.setTelefono(telefono.trim());
        entrega.setRegion(region.trim());
        entrega.setComuna(comuna.trim());
        entrega.setCalle(calle.trim());
        entrega.setNumero(numero.trim());
        entrega.setDepartamento(departamento == null || departamento.isBlank() ? null : departamento.trim());
        entrega.setReferencias(referencias == null || referencias.isBlank() ? null : referencias.trim());
        return entrega;
    }
}
