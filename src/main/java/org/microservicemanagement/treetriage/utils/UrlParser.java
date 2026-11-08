package org.microservicemanagement.treetriage.utils;

import org.microservicemanagement.treetriage.exception.runtimeexception.InvalidS3UrlException;
import reactor.util.function.Tuple2;
import reactor.util.function.Tuples;

public class UrlParser {
    private UrlParser() {}

    public static Tuple2<String, String> parseS3Url(String path) throws InvalidS3UrlException {
        if(path.startsWith("s3://")) {
            String bucketPath = path.substring(5);
            if(bucketPath.contains("/")) {
                String[] parts = bucketPath.split("/", 2);
                return Tuples.of(parts[0], parts[1]);
            } else {
                throw new InvalidS3UrlException("No valid key found");
            }
        } else {
            throw new InvalidS3UrlException("Invalid S3 url");
        }
    }

    public static String createS3Url(String bucket, String key) {
        return String.format("s3://%s/%s", bucket, key);
    }
}
