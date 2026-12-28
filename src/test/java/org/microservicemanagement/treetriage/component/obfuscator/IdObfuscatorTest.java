package org.microservicemanagement.treetriage.component.obfuscator;

import org.junit.jupiter.api.Test;
import org.microservicemanagement.treetriage.exception.serviceexception.InvalidIdException;
import org.microservicemanagement.treetriage.exception.serviceexception.InvalidIdHashException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class IdObfuscatorTest {

    private final IdObfuscator obfuscator = new IdObfuscator("23Ma#_ps$,xH", 12);

    @Test
    void encodesAndDecodesValidId() throws Exception {
        String encoded = obfuscator.encode(42L);
        assertThat(encoded).isNotBlank();
        assertThat(encoded.length()).isGreaterThanOrEqualTo(12);
        assertThat(obfuscator.decode(encoded)).isEqualTo(42L);
    }

    @Test
    void encodeThrowsOnNullId() {
        assertThatThrownBy(() -> obfuscator.encode(null))
                .isInstanceOf(InvalidIdException.class)
                .hasMessage("Id is not valid");
    }

    @Test
    void decodeThrowsOnNullOrInvalidHash() {
        assertThatThrownBy(() -> obfuscator.decode(null))
                .isInstanceOf(InvalidIdHashException.class)
                .hasMessage("Id hash is not valid");

        assertThatThrownBy(() -> obfuscator.decode("not-a-valid-hash!"))
                .isInstanceOf(InvalidIdHashException.class)
                .hasMessage("Input id is not valid");
    }
}
