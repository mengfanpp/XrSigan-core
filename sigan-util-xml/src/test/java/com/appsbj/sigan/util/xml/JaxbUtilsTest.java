package com.appsbj.sigan.util.xml;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JaxbUtilsTest {

    @Test
    void marshalAndUnmarshalRoundTrip() throws Exception {
        String xml = JaxbUtils.marshal(new SampleXml("XrSigan"));
        assertTrue(xml.contains("XrSigan"));
        SampleXml restored = JaxbUtils.unmarshal(xml, SampleXml.class);
        assertEquals("XrSigan", restored.name);
    }
}
