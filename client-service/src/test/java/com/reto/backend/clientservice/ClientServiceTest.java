package com.reto.backend.clientservice;

import com.reto.backend.clientservice.application.port.out.ClientRepository;
import com.reto.backend.clientservice.application.service.ClientService;
import com.reto.backend.clientservice.domain.model.aggregates.Client;
import com.reto.backend.clientservice.domain.model.valueobjects.DocumentType;
import com.reto.backend.commonstarter.util.AESUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.lang.reflect.Method;
import java.time.LocalDateTime;

import static org.mockito.Mockito.when;


@ExtendWith(MockitoExtension.class)
@ExtendWith(MockitoExtension.class)
class ClientServiceTest {

    @Mock
    private ClientRepository clientRepository;

    @InjectMocks
    private ClientService clientService;

    private String encryptedCode;
    private String plainCode;

    @BeforeEach
    void setUp() throws Exception {
        plainCode = "jesus123";
        encryptedCode = encryptWithService(plainCode); // usamos el helper
    }

    //  Helper para encriptar usando el ClientService real
    private String encryptWithService(String plainCode) throws Exception {
        Method encryptMethod = AESUtil.class.getDeclaredMethod("encrypt", String.class);
        encryptMethod.setAccessible(true);
        String encrypted = (String) encryptMethod.invoke(null, plainCode); // null porque es static
        System.out.println("🔐 Encrypted for '" + plainCode + "' = " + encrypted);
        return encrypted;
    }

    //  Helper para desencriptar usando el ClientService real
    private String decryptWithService(String encryptedCode) throws Exception {
        Method decryptMethod = AESUtil.class.getDeclaredMethod("decrypt", String.class);
        decryptMethod.setAccessible(true);
        return (String) decryptMethod.invoke(null, encryptedCode);
    }

    @Test
    void getClientByUniqueCode_success() {
        Client fakeClient = Client.builder()
                .id(1L)
                .uniqueCode(plainCode) // en BD en texto plano
                .firstName("John")
                .lastName("Doe")
                .documentType(DocumentType.CC)
                .documentNumber("12345678")
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .active(true)
                .build();

        when(clientRepository.findByUniqueCodeReactive(plainCode))
                .thenReturn(Mono.just(fakeClient));

        StepVerifier.create(clientService.getClientByUniqueCode(encryptedCode))
                .expectNextMatches(client -> client.getUniqueCode().equals(plainCode)
                        && client.getFullName().equals("John Doe"))
                .verifyComplete();
    }

    @Test
    void getClientByUniqueCode_notFound() {
        when(clientRepository.findByUniqueCodeReactive(plainCode))
                .thenReturn(Mono.empty());

        StepVerifier.create(clientService.getClientByUniqueCode(encryptedCode))
                .expectErrorMatches(error -> error.getClass().getSimpleName().equals("ClientNotFoundException"))
                .verify();
    }

    @Test
    void encrypt_and_decrypt_are_consistent() throws Exception {
        String encrypted = encryptWithService("12345678");
        String decrypted = decryptWithService(encrypted);

        StepVerifier.create(Mono.just(decrypted))
                .expectNext("12345678")
                .verifyComplete();
    }
}