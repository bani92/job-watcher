package com.financejobwatcher.collector;

import java.net.URI;

@FunctionalInterface
public interface SaraminHttpTransport {
    String get(URI uri);
}

