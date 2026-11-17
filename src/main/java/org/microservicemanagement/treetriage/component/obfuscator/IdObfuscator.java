package org.microservicemanagement.treetriage.component.obfuscator;

import org.hashids.Hashids;
import org.microservicemanagement.treetriage.exception.serviceexception.InvalidIdException;
import org.microservicemanagement.treetriage.exception.serviceexception.InvalidIdHashException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class IdObfuscator implements Obfuscator<Long,String> {
    private final Hashids hashids;

    public IdObfuscator(@Value(value = "${hashids.salt}") String salt, @Value(value = "${hashids.min-length}") Integer minLength) {
        hashids = new Hashids(salt, minLength);
    }

    public String encode(Long id) throws InvalidIdException {
        if(id == null) {
            throw new InvalidIdException("Id is not valid");
        }
        return hashids.encode(id);
    }

    public Long decode(String hash) throws InvalidIdHashException {
        if(hash == null) {
            throw new InvalidIdHashException("Id hash is not valid");
        }
        long[] idList = hashids.decode(hash);
        if(idList.length != 1) {
            throw new InvalidIdHashException("Input id is not valid");
        }
        return idList[0];
    }
}
