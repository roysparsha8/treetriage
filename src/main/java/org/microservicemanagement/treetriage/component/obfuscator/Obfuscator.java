package org.microservicemanagement.treetriage.component.obfuscator;

import org.microservicemanagement.treetriage.exception.serviceexception.InvalidIdException;
import org.microservicemanagement.treetriage.exception.serviceexception.InvalidIdHashException;

public interface Obfuscator<I, O> {
    O encode(I input) throws InvalidIdException;
    I decode(O input) throws InvalidIdHashException;
}
