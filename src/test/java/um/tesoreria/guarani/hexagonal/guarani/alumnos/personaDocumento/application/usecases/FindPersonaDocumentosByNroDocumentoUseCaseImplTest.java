package um.tesoreria.guarani.hexagonal.guarani.alumnos.personaDocumento.application.usecases;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.personaDocumento.domain.model.PersonaDocumentoGuarani;
import um.tesoreria.guarani.hexagonal.guarani.alumnos.personaDocumento.domain.ports.out.PersonaDocumentoGuaraniRepository;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FindPersonaDocumentosByNroDocumentoUseCaseImplTest {

    private static final String DOCUMENTO_CON_LETRAS = "AA1234567";
    private static final String DIGITOS = "1234567";

    @Mock
    private PersonaDocumentoGuaraniRepository repository;

    @InjectMocks
    private FindPersonaDocumentosByNroDocumentoUseCaseImpl useCase;

    @Test
    void usesTheExactMatchWhenTheDocumentIsStoredAsProvided() {
        var documento = PersonaDocumentoGuarani.builder().documento(10).persona(4500).nroDocumento(DOCUMENTO_CON_LETRAS).build();
        when(repository.findAllByNroDocumento(DOCUMENTO_CON_LETRAS)).thenReturn(List.of(documento));

        assertThat(useCase.findByNroDocumento(DOCUMENTO_CON_LETRAS)).containsExactly(documento);
        verify(repository, never()).findAllByDigitosNroDocumento(any());
    }

    @Test
    void fallsBackToTheNumericPartWhenTheExactMatchFails() {
        var documento = PersonaDocumentoGuarani.builder().documento(10).persona(4500).nroDocumento(DOCUMENTO_CON_LETRAS).build();
        when(repository.findAllByNroDocumento(DIGITOS)).thenReturn(List.of());
        when(repository.findAllByDigitosNroDocumento(DIGITOS)).thenReturn(List.of(documento));

        assertThat(useCase.findByNroDocumento(DIGITOS)).containsExactly(documento);
        verify(repository).findAllByDigitosNroDocumento(DIGITOS);
    }

    @Test
    void skipsTheNumericSearchWhenTheProvidedValueHasNoDigits() {
        when(repository.findAllByNroDocumento("ABC")).thenReturn(List.of());

        assertThat(useCase.findByNroDocumento("ABC")).isEmpty();

        verify(repository, never()).findAllByDigitosNroDocumento(any());
    }
}
