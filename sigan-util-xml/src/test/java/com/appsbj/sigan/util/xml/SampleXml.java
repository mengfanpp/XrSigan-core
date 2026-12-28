package com.appsbj.sigan.util.xml;

import jakarta.xml.bind.annotation.XmlRootElement;

@XmlRootElement(name = "sample")
public class SampleXml {
    public String name;

    public SampleXml() {
    }

    public SampleXml(String name) {
        this.name = name;
    }
}
